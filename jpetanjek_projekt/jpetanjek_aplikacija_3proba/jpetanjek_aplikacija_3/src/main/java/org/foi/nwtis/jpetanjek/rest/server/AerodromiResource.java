/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package org.foi.nwtis.jpetanjek.rest.server;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.IOException;
import java.text.Format;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.annotation.Resource;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.UriInfo;
import javax.ws.rs.Produces;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.enterprise.context.RequestScoped;
import javax.inject.Inject;
import javax.jms.Connection;
import javax.jms.ConnectionFactory;
import javax.jms.JMSException;
import javax.jms.Message;
import javax.jms.MessageProducer;
import javax.jms.TextMessage;
import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.ws.rs.DELETE;
import javax.ws.rs.HeaderParam;
import javax.ws.rs.POST;
import javax.ws.rs.PathParam;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import org.foi.nwtis.jpetanjek.ejb.eb.Airplanes;
import org.foi.nwtis.jpetanjek.ejb.eb.Dnevnik;
import org.foi.nwtis.jpetanjek.ejb.eb.Korisnici;
import org.foi.nwtis.jpetanjek.ejb.eb.Myairports;
import org.foi.nwtis.jpetanjek.ejb.mdb.Klijent2;
import org.foi.nwtis.jpetanjek.ejb.sb.AirplanesFacadeLocal;
import org.foi.nwtis.jpetanjek.ejb.sb.AirportsFacadeLocal;
import org.foi.nwtis.jpetanjek.ejb.sb.DnevnikFacadeLocal;
import org.foi.nwtis.jpetanjek.ejb.sb.KorisniciFacadeLocal;
import org.foi.nwtis.jpetanjek.ejb.sb.MyairportsFacadeLocal;
import org.foi.nwtis.jpetanjek.ws.klijent.Aplikacija2WS;
import org.foi.nwtis.jpetanjek.ws.serveri.Aerodrom;
import org.foi.nwtis.podaci.Odgovor;

/**
 * REST Web Service
 *
 * @author NWTiS_1
 */
@Path("aerodromi")
@RequestScoped
public class AerodromiResource {

    @Context
    private UriInfo context;

    private int brojJMSPoruka = 0;

    @Inject
    private KorisniciFacadeLocal korisniciFacadeLocal;

    @Inject
    private DnevnikFacadeLocal dnevnikFacadeLocal;

    @Inject
    private MyairportsFacadeLocal myairportsFacadeLocal;

    @Inject
    private AirportsFacadeLocal airportsFacadeLocal;

    @Inject
    private AirplanesFacadeLocal airplanesFacadeLocal;

    @Resource(mappedName = "jms/NWTiS_jpetanjek_2")
    private javax.jms.Queue NWTiS_jpetanjek_2;

    @Resource(mappedName = "jms/NWTiS_QF_jpetanjek_2")
    private ConnectionFactory NWTiS_QF_jpetanjek_2;

    /**
     * Creates a new instance of AerodromiResource
     */
    public AerodromiResource() {
    }

    /**
     * 1. Operacija REST web servisa za dohvaćanje aerodroma korisnika, odnosno
     * MYAIRPORTS.
     *
     * @param korisnik String korisničkog imena korisnika.
     * @param lozinka String lozinke korisnika.
     * @return Lista aerodroma korisnika.
     */
    @GET
    @Consumes({MediaType.APPLICATION_JSON})
    @Produces({MediaType.APPLICATION_JSON})
    public Response dajAerodomeKorisnika(
            @HeaderParam("korisnik") String korisnik,
            @HeaderParam("lozinka") String lozinka) {

        Odgovor odgovor = new Odgovor();
        long startTime = System.currentTimeMillis();

        if (autentifikacijaKorisnika(korisnik, lozinka)) {
            List<Aerodrom> aerodromi = Aplikacija2WS.mojiAerodromi(korisnik, lozinka);

            if (aerodromi == null) {
                aerodromi = new ArrayList<>();
                odgovor.setStatus("40");
                odgovor.setPoruka("Nisu pronadeni aerodromi korisnika!");
            } else {
                odgovor.setStatus("10");
                odgovor.setPoruka("OK");
            }

            odgovor.setOdgovor(aerodromi.toArray());
            
            long endTime = System.currentTimeMillis();
            upisiUDnevnik(korisnik, "GET", (double) (endTime - startTime));
        

        } else {
            odgovor.setStatus("40");
            odgovor.setPoruka("ERROR autentifikacije");
        }
        
        
        return Response
                .ok(odgovor)
                .status(200)
                .build();
    }

    /**
     * 2. Operacija REST web servisa za dodavanje aerodroma u MYAIRPORTS.
     *
     * @param korisnik String korisničkog imena korisnika.
     * @param lozinka String lozinke korisnika.
     * @param icao String oznake aerodroma.
     * @return True ako je dodan, False ako je došlo do greške.
     */
    @POST
    @Consumes({MediaType.APPLICATION_JSON})
    @Produces({MediaType.APPLICATION_JSON})
    public Response dodajMojAerodrom(
            @HeaderParam("korisnik") String korisnik,
            @HeaderParam("lozinka") String lozinka,
            @JsonProperty("icao") String icao) {

        System.out.println("POST AerodromiResource");
        System.out.println(icao);
        //{
        //"icao": "RJTT"
        //}
        long startTime = System.currentTimeMillis();

        Odgovor odgovor = new Odgovor();

        if (autentifikacijaKorisnika(korisnik, lozinka)) {

            icao = icao.split("\"")[3];

            //slanje poruke na endpoint
            Klijent2.posalji(korisnik + ";" + icao);
            

            odgovor.setStatus("10");
            odgovor.setPoruka("OK");
            
            long endTime = System.currentTimeMillis();
            upisiUDnevnik(korisnik, icao, (double) (endTime - startTime));


        } else {
            odgovor.setStatus("40");
            odgovor.setPoruka("ERROR autentifikacije");
        }
        
        
        return Response
                .ok(odgovor)
                .status(200)
                .build();

    }

    //3.
    @Path("/{icao}")
    @GET
    @Consumes({MediaType.APPLICATION_JSON})
    @Produces({MediaType.APPLICATION_JSON})
    public Response dohvatiAerodromKorisnika(
            @HeaderParam("korisnik") String korisnik,
            @HeaderParam("lozinka") String lozinka,
            @PathParam("icao") String icao) {

        Odgovor odgovor = new Odgovor();
long startTime = System.currentTimeMillis();
        
        if (autentifikacijaKorisnika(korisnik, lozinka)) {

            List<Aerodrom> aerodromi = Aplikacija2WS.mojiAerodromi(korisnik, lozinka);

            Aerodrom trazen = null;

            for (Aerodrom a : aerodromi) {
                if (a.getIcao().equals(icao)) {
                    trazen = a;
                    break;
                }
            }

            List<Aerodrom> trazenAerodrom = new ArrayList<>();
            trazenAerodrom.add(trazen);

            if (trazen != null) {
                odgovor.setStatus("10");
                odgovor.setPoruka("OK");
                odgovor.setOdgovor(trazenAerodrom.toArray());
            } else {
                odgovor.setStatus("40");
                odgovor.setPoruka("ER");
                odgovor.setOdgovor(trazenAerodrom.toArray());
            }
            
            long endTime = System.currentTimeMillis();
            upisiUDnevnik(korisnik, icao, (double) (endTime - startTime));
        

        } else {
            odgovor.setStatus("40");
            odgovor.setPoruka("ERROR autentifikacije");
        }
        
        
        return Response
                .ok(odgovor)
                .status(200)
                .build();
    }

    //4
    @Path("/{icao}")
    @DELETE
    @Consumes({MediaType.APPLICATION_JSON})
    @Produces({MediaType.APPLICATION_JSON})
    public Response izbrisiPracenjeAerodroma(
            @HeaderParam("korisnik") String korisnik,
            @HeaderParam("lozinka") String lozinka,
            @PathParam("icao") String icao) {

        Odgovor odgovor = new Odgovor();
        long startTime = System.currentTimeMillis();

        if (autentifikacijaKorisnika(korisnik, lozinka)) {

            Korisnici user = korisniciFacadeLocal.find(korisnik);
            Myairports zapis = null;
            boolean jePrazan = false;

            for (Myairports myairports : user.getMyairportsList()) {
                if (myairports.getIdent().getIdent().equals(icao)) {
                    zapis = myairports;

                    jePrazan = airplanesFacadeLocal.findWithIcao(airportsFacadeLocal.find(icao)).isEmpty();

                    break;
                }
            }

            if (zapis != null && jePrazan) {
                //icao pripada korisniku OK 10 - obrisi
                myairportsFacadeLocal.remove(zapis);

                odgovor.setStatus("10");
                odgovor.setPoruka("OK");
            } else {
                //icao ne pripada korisniku ER 40
                odgovor.setStatus("40");
                odgovor.setPoruka("ER");
            }
            long endTime = System.currentTimeMillis();
            upisiUDnevnik(korisnik, icao, (double) (endTime - startTime));

        } else {
            odgovor.setStatus("40");
            odgovor.setPoruka("ERROR autentifikacije");
        }
        
        
        return Response
                .ok(odgovor)
                .status(200)
                .build();
    }

    //5
    @Path("/{icao}/avioni")
    @DELETE
    @Consumes({MediaType.APPLICATION_JSON})
    @Produces({MediaType.APPLICATION_JSON})
    public Response izbrisiLetoveOdredenogAerodroma(
            @HeaderParam("korisnik") String korisnik,
            @HeaderParam("lozinka") String lozinka,
            @PathParam("icao") String icao) {

        Odgovor odgovor = new Odgovor();
        long startTime = System.currentTimeMillis();

        if (autentifikacijaKorisnika(korisnik, lozinka)) {

            Korisnici user = korisniciFacadeLocal.find(korisnik);
            Myairports zapis = null;
            boolean jePrazan = false;

            for (Myairports myairports : user.getMyairportsList()) {
                if (myairports.getIdent().getIdent().equals(icao)) {
                    zapis = myairports;
                    jePrazan = myairports.getIdent().getAirplanesList().isEmpty();
                    break;
                }
            }

            if (zapis != null) {
                //icao pripada korisniku OK 10 - obrisi 
                if (!jePrazan) {
                    for (Airplanes airplanes : zapis.getIdent().getAirplanesList()) {
                        airplanesFacadeLocal.remove(airplanes);
                    }
                }
                odgovor.setStatus("10");
                odgovor.setPoruka("OK");
            } else {
                //icao ne pripada korisniku ER 40
                odgovor.setStatus("40");
                odgovor.setPoruka("ER");
            }
            
            long endTime = System.currentTimeMillis();
            upisiUDnevnik(korisnik, icao, (double) (endTime - startTime));

        } else {
            odgovor.setStatus("40");
            odgovor.setPoruka("ERROR autentifikacije");
        }
        
        

        return Response
                .ok(odgovor)
                .status(200)
                .build();
    }

    /**
     * 6. Operacija REST web servisa za dohvaćanje aerodroma prema državi ili
     * nazivu.
     *
     * @param korisnik String korisničkog imena korisnika.
     * @param lozinka String lozinke korisnika.
     * @param naziv String naziva aerodroma.
     * @param drzava String kratice države
     * @return Lista aerodroma iz dane države ili naziva.
     */
    @Path("/svi")
    @GET
    @Consumes({MediaType.APPLICATION_JSON})
    @Produces({MediaType.APPLICATION_JSON})
    public Response dajAerodomeNazivDrzava(
            @HeaderParam("korisnik") String korisnik,
            @HeaderParam("lozinka") String lozinka,
            @QueryParam("naziv") String naziv,
            @QueryParam("drzava") String drzava) {

        Odgovor odgovor = new Odgovor();
        long startTime = System.currentTimeMillis();

        if (autentifikacijaKorisnika(korisnik, lozinka)) {

            List<Aerodrom> aerodromi = new ArrayList<>();
            if (naziv != null && !naziv.isEmpty()) {
                aerodromi = Aplikacija2WS.dohvatiAerodromeNaziv(korisnik, lozinka, naziv);
            } else if (drzava != null && !drzava.isEmpty()) {
                aerodromi = Aplikacija2WS.dohvatiAerodromeDrzava(korisnik, lozinka, drzava);
            } else {
                aerodromi = Aplikacija2WS.dohvatiAerodromeNaziv(korisnik, lozinka, "%");
            }

            if (aerodromi == null || aerodromi.isEmpty()) {
                System.out.println("Null");
                aerodromi = new ArrayList<>();
                odgovor.setStatus("40");
                odgovor.setPoruka("Nisu preuzeti aerodromi!");
            } else {
                odgovor.setStatus("10");
                odgovor.setPoruka("OK");
            }

            odgovor.setOdgovor(aerodromi.toArray());
            long endTime = System.currentTimeMillis();
            upisiUDnevnik(korisnik, naziv + " "+drzava, (double) (endTime - startTime));
            
        } else {
            odgovor.setStatus("40");
            odgovor.setPoruka("ERROR autentifikacije");
        }
        
        
        return Response
                .ok(odgovor)
                .status(200)
                .build();
    }

    /**
     * 7. Operacija REST web servisa za dodavanje aerodroma u MYAIRPORTS.
     *
     * @param korisnik String korisničkog imena korisnika.
     * @param lozinka String lozinke korisnika.
     * @param icao String oznake aerodroma.
     * @return True ako je dodan, False ako je došlo do greške.
     */
    @Path("/komande")
    @POST
    @Consumes({MediaType.APPLICATION_JSON})
    @Produces({MediaType.APPLICATION_JSON})
    public Response komandaVrijeme(
            @HeaderParam("korisnik") String korisnik,
            @HeaderParam("lozinka") String lozinka,
            @QueryParam("komanda") String komanda,
            @QueryParam("vrijemePrijema") String vrijemePrijema) {
        //2.1 GET svi primjer

        //Autentifikacija preko BP_2
        Odgovor odgovor = new Odgovor();
        long startTime = System.currentTimeMillis();

        if (autentifikacijaKorisnika(korisnik, lozinka)) {
            SaljiJMS1(korisnik, komanda, vrijemePrijema);
            odgovor.setStatus("10");
            odgovor.setPoruka("OK");
            
            long endTime = System.currentTimeMillis();
            upisiUDnevnik(korisnik, komanda+ " "+vrijemePrijema, (double) (endTime - startTime));
        } else {
            odgovor.setStatus("40");
            odgovor.setPoruka("ERROR autentifikacije");
        }
        
        
        
        return Response
                .ok(odgovor)
                .status(200)
                .build();
        //Ako je ispravan zahtjev
        //Poslati JMS u NWTiS..._2
        //{"id": broj, "korisnik": "id korisnika", "komanda": "komanda iz parametra",
        //"vrijemePrijema": "dd.MM.yyyy hh.mm.ss.SSSS", "vrijemeSlanja":
        //"dd.MM.yyyy hh.mm.ss.SSSS"} 

    }

    private void SaljiJMS1(String korisnik, String komanda, String vrijemePrijema) {
        try {
            Format formatter = new SimpleDateFormat("dd.MM.yyyy hh.mm.ss.SSSS");
            String poruka = "{\"id\": " + brojJMSPoruka + ", \"korisnik\":" + korisnik
                    + ", \"komanda\":" + komanda + ", \"vrijemePrijema\":" + vrijemePrijema + ", \"vrijemeSlanja\":" + formatter.format(new Date()) + "}";
            saljiJMSPoruku(poruka);
            brojJMSPoruka++;
        } catch (JMSException | NamingException ex) {
            Logger.getLogger(AerodromiResource.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    private Message kreirajJMSPoruku(javax.jms.Session session, Object messageData) throws JMSException {
        // TODO create and populate message to send
        TextMessage tm = session.createTextMessage();
        tm.setText(messageData.toString());
        return tm;
    }

    private void saljiJMSPoruku(Object messageData) throws JMSException, NamingException {
        javax.naming.Context c = new InitialContext();

        Connection conn = null;
        javax.jms.Session s = null;
        try {
            conn = NWTiS_QF_jpetanjek_2.createConnection();
            s = conn.createSession(false, s.AUTO_ACKNOWLEDGE);
            MessageProducer mp = s.createProducer(NWTiS_jpetanjek_2);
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

    private Boolean autentifikacijaKorisnika(String korisnik, String lozinka) {
        if (korisniciFacadeLocal.find(korisnik) != null) {
            return true;
        }
        return false;
    }
    
    private void upisiUDnevnik(String korisnik, String sadrzaj, double vrijemeObrade) {
        Dnevnik dnevnik = new Dnevnik(korisnik, new Date());
        dnevnik.setSadrzaj(sadrzaj);
        dnevnik.setPrimatelj("jpetanjek_aplikacija_3");
        dnevnik.setPosiljatelj(korisnik);
        dnevnik.setVrijemeobrade(vrijemeObrade);
        dnevnikFacadeLocal.create(dnevnik);
    }

}
