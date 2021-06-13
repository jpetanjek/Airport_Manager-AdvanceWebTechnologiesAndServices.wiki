package org.foi.nwtis.jpetanjek.ejb.mdb;

import java.io.IOException;
import java.sql.Timestamp;
import java.text.Format;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.annotation.Resource;
import javax.inject.Inject;
import javax.jms.Connection;
import javax.jms.ConnectionFactory;
import javax.jms.JMSException;
import javax.jms.Message;
import javax.jms.MessageProducer;
import javax.jms.TextMessage;
import javax.naming.Context;
import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.websocket.OnClose;
import javax.websocket.OnError;
import javax.websocket.OnMessage;
import javax.websocket.OnOpen;
import javax.websocket.Session;
import javax.websocket.server.ServerEndpoint;
import org.foi.nwtis.jpetanjek.ejb.eb.Dnevnik;
import org.foi.nwtis.jpetanjek.ejb.sb.DnevnikFacadeLocal;
import org.foi.nwtis.jpetanjek.ejb.sb.MyairportsFacadeLocal;

/**
 * Krajnja točka servera za komunikaciju
 *
 * @author Josip Petanjek
 */
@ServerEndpoint("/endpoint")
public class Endpoint {
    
    static Queue<Session> queue = new ConcurrentLinkedQueue<>();

    @Inject
    DnevnikFacadeLocal dnevnikFacadeLocal;
    
    @Inject
    MyairportsFacadeLocal myairportsFacade;
    
    @Resource (mappedName = "jms/NWTiS_jpetanjek_1")
    private javax.jms.Queue NWTiS_jpetanjek_1;
    
    @Resource (mappedName = "jms/NWTiS_QF_jpetanjek_1")
    private ConnectionFactory NWTiS_QF_jpetanjek_1;

    static Timestamp timestamp = new Timestamp(System.currentTimeMillis());
    
    private static int brojJMSPoruka=0;
    
    
    
    /**
     * Metoda za slanje poruka svim povezanim sesijama
     *
     * @param poruka Poruka koja se šalje
     */
    public static void send(String poruka) {
        System.out.println("Broj konekcija: " + queue.size());
        System.out.println("Salje se poruka " + poruka);
        String msg = poruka;
        try {
            for (Session session : queue) {
                System.out.println(session.getId());
                session.getBasicRemote().sendText(msg);
            }
        } catch (IOException ex) {
            System.out.println(ex.getMessage());
        }
    }

    @OnMessage
    public void primiPoruku(String poruka) {
        long startTime = System.currentTimeMillis();
        System.out.println("Primljena poruka na WS v4: " + poruka + " local:" + myairportsFacade);
        
        
        //Dodaj u bazu
        String[] splitter = poruka.split(";");
        //2020-05-15 19:39:01.471
        timestamp = new Timestamp(System.currentTimeMillis());
        
        if (splitter[0] != null && splitter[1] != null) {
            System.out.println(splitter[0] + " " + splitter[1]+ " " + timestamp.toString());
            myairportsFacade.insert(splitter[0], splitter[1], timestamp.toString());
        }
        //Dohvati broj aerodroma za koje se dohvacaju podaci - unikatnih aerodroma u myairports + trenutno vrijeme i vrati ko string
        
        SaljiJMS1(splitter[0], splitter[1]);
        
        long endTime = System.currentTimeMillis();
        Dnevnik dnevnik = new Dnevnik(splitter[0], new Date());
        dnevnik.setSadrzaj(poruka);
        dnevnik.setPrimatelj("jpetanjek_aplikacija_2");
        dnevnik.setPosiljatelj(splitter[0]);
        dnevnik.setVrijemeobrade((double) (endTime - startTime));
        dnevnikFacadeLocal.create(dnevnik);
    }

    /**
     * Metoda koja se poziva pri otvaranju sesije, te se ona dodaje u red sesija
     *
     * @param session Sesija koja se dodaje
     */
    @OnOpen
    public static void openConnection(Session session) {
        queue.add(session);
        
        
        System.out.println("Otvorena veza. Broj veza: " + queue.size());
    }

    /**
     * Metoda koja se poziva pri zatvaranju sesije, te se uklanja iz reda sesija
     *
     * @param session Sesija koja se ukljanja
     */
    @OnClose
    public static void closedConnection(Session session) {
        queue.remove(session);
        System.out.println("Zatvorena veza.");
    }

    /**
     * Metoda koja se poziva pri pogrešci
     *
     * @param session Sesija u kojoj je došlo do poruke
     * @param t Iznimka koja se bacila
     */
    @OnError
    public void error(Session session, Throwable t) {
        queue.remove(session);
        System.out.println("Zatvorena veza.");
    }

    private void SaljiJMS1(String korisnik, String icao) {
        try {
            Format formatter = new SimpleDateFormat("dd.MM.yyyy hh.mm.ss.SSSS");
            String poruka="{\"id\": "+ brojJMSPoruka +", \"korisnik\":"+ korisnik
                    + ", \"aerodrom\":"+ icao+ ", \"vrijeme\":"+ formatter.format(new Date())+"}";
            saljiJMSPoruku(poruka);
            brojJMSPoruka++;
        } catch (JMSException | NamingException ex) {
            Logger.getLogger(Endpoint.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
    
    private Message kreirajJMSPoruku(javax.jms.Session session, Object messageData) throws JMSException {
        // TODO create and populate message to send
        TextMessage tm = session.createTextMessage();
        tm.setText(messageData.toString());
        return tm;
    }

    private void saljiJMSPoruku(Object messageData) throws JMSException, NamingException {
        Context c = new InitialContext();
        
        Connection conn = null;
        javax.jms.Session s = null;
        try {
            conn = NWTiS_QF_jpetanjek_1.createConnection();
            s = conn.createSession(false, s.AUTO_ACKNOWLEDGE);
            MessageProducer mp = s.createProducer(NWTiS_jpetanjek_1);
            mp.send(kreirajJMSPoruku(s, messageData));
        } finally {
            if (s != null) {
                try {
                    s.close();
                } catch (JMSException e) {
                    Logger.getLogger(this.getClass().getName()).log(Level.WARNING, "Cannot close session", e);
                }
            }
            if (conn != null) {
                conn.close();
            }
        }
    }
}
