package org.foi.nwtis.jpetanjek.web.zrna;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import javax.inject.Named;
import javax.enterprise.context.SessionScoped;
import java.io.Serializable;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.sql.Date;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.annotation.PostConstruct;
import javax.enterprise.inject.spi.CDI;
import javax.faces.context.ExternalContext;
import javax.faces.context.FacesContext;
import javax.inject.Inject;
import lombok.Getter;
import lombok.Setter;
import org.foi.nwtis.jpetanjek.ejb.eb.Korisnici;
import org.foi.nwtis.jpetanjek.ejb.sb.KorisniciFacadeLocal;
import org.foi.nwtis.jpetanjek.konfiguracije.bp.BP_Konfiguracija;
import org.foi.nwtis.jpetanjek.web.slusaci.SlusacAplikacije3;

/**
 * Klasa za upravljanje registracijom korisnika.
 * @author Josip Petanjek
 */
@Named(value = "registracijaKorisnika")
@SessionScoped
public class RegistracijaKorisnika implements Serializable {
    
    @Inject
    PrijavaKorisnika prijavaKorisnika;
    
    @Getter
    @Setter
    private String uiKorisnik="";
    @Getter
    @Setter
    private String uiLozinka="";
    @Getter
    @Setter
    private String uiIme="";
    @Getter
    @Setter
    private String uiPrezime="";
    @Getter
    @Setter
    private String uiEmail="";
    @Getter
    @Setter
    private List<Korisnici> listaSvihKorisnika;
    

    @Inject
    private KorisniciFacadeLocal korisniciFacadeLocal;
    
    String adresa = "";
    int port = 0;
    
    @PostConstruct
    public void dohvatiKorisnike(){
        listaSvihKorisnika=korisniciFacadeLocal.findAll();
    }
    
    /**
     * Konstruktor RegistracijaKorisnika
     * @throws java.io.IOException Iznimka pri pristupanju zrna prijave
     */
    public RegistracijaKorisnika() throws IOException {
        prijavaKorisnika = CDI.current().select(PrijavaKorisnika.class).get();
        if(prijavaKorisnika.getPrijavljen()){
            ExternalContext externalContext = FacesContext.getCurrentInstance().getExternalContext();
            externalContext.redirect(externalContext.getRequestContextPath()+ "/index.xhtml");
        }
    }
    
    /**
     * Metoda koja dodaje korisnika u bazu podataka i ulogira ga.
     * @return
     * @throws IOException
     */
    public String registracija() throws IOException{
        Korisnici noviKorisnik = new Korisnici();
        noviKorisnik.setIme(uiIme);
        noviKorisnik.setKorIme(uiKorisnik);
        noviKorisnik.setLozinka(uiLozinka);
        noviKorisnik.setPrezime(uiPrezime);
        noviKorisnik.setEmailAdresa(uiEmail);
        noviKorisnik.setDatumKreiranja(new Date(System.currentTimeMillis()));
        noviKorisnik.setDatumPromjene(new Date(System.currentTimeMillis()));
        korisniciFacadeLocal.create(noviKorisnik);
            if(provjeriDopustenje(uiKorisnik, uiLozinka)){
                prijavaKorisnika = CDI.current().select(PrijavaKorisnika.class).get();
                prijavaKorisnika.odjava();
            }else{
                korisniciFacadeLocal.remove(noviKorisnik);
            }
            
            
        
        return "";
    }
    
    private boolean provjeriDopustenje(String korisnik, String lozinka) {
        if(posaljiServeruKomandu("KORISNIK "+korisnik+"; LOZINKA "+lozinka+"; DODAJ;").equals("OK 10;")){
            return true;
        }else{
            return false;
        }
        //return true;
    }

    /**
     * Metoda koja serveru salje unesenu komandu
     *
     * @param komanda Standardna komanda napravljena prema unosu korisnika
     */
    private String posaljiServeruKomandu(String komanda) {
        
        BP_Konfiguracija konf = SlusacAplikacije3.bpk;
        
        adresa = konf.getKonfig().dajPostavku("server.adresa");
        port = Integer.parseInt(konf.getKonfig().dajPostavku("server.port"));
        
        try {
            Socket socket = new Socket(adresa, port);

            OutputStream outs = socket.getOutputStream();
            OutputStreamWriter osw = new OutputStreamWriter(outs, StandardCharsets.UTF_8);
            osw.write(komanda);
            System.out.println("Saljem na app1: "+komanda);
            osw.flush();
            socket.shutdownOutput();

            InputStream inputStream = socket.getInputStream();
            InputStreamReader inputStreamReader = new InputStreamReader(inputStream, StandardCharsets.UTF_8);

            int bajt;
            StringBuilder stringBuilder = new StringBuilder();
            while ((bajt = inputStreamReader.read()) != -1) {
                stringBuilder.append((char) bajt);
            }
            System.out.println("Primljena sa app1: "+stringBuilder.toString());

            socket.shutdownInput();
            socket.close();
            return stringBuilder.toString();

        } catch (IOException ex) {
            Logger.getLogger(RegistracijaKorisnika.class.getName()).log(Level.SEVERE, null, ex);
        }
        return "";
    }
    
}
