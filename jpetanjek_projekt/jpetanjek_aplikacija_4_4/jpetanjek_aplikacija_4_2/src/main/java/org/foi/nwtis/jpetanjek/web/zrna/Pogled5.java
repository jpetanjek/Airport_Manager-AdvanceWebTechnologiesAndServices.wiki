/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package org.foi.nwtis.jpetanjek.web.zrna;

import java.io.IOException;
import javax.inject.Named;
import javax.enterprise.context.SessionScoped;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import javax.annotation.PostConstruct;
import javax.enterprise.inject.spi.CDI;
import javax.faces.context.ExternalContext;
import javax.faces.context.FacesContext;
import javax.inject.Inject;
import lombok.Getter;
import lombok.Setter;
import org.foi.nwtis.jpetanjek.rest.klijent.Applikacija3RestKlijent;
import org.foi.nwtis.jpetanjek.ws.klijent.Aplikacija2WS;
import org.foi.nwtis.podaci.Aerodrom;
import org.foi.nwtis.podaci.OdgovorAerodrom;

/**
 *
 * @author Josip Petanjek
 */
@Named(value = "pogled5")
@SessionScoped
public class Pogled5 implements Serializable {


    @Inject
    PrijavaKorisnika prijavaKorisnika;

    String trenutniKorisnik;
    String trenutnaLozinka;

    @Getter
    @Setter
    String odabraniAero1 = "";
    
    @Getter
    @Setter
    String odabraniAero2 = "";

    @Getter
    @Setter
    List<Aerodrom> aerodromiKorisnika = new ArrayList<>();
    
    @Getter
    @Setter
    List<org.foi.nwtis.jpetanjek.ws.serveri.Aerodrom> udaljeniAerodromi = new ArrayList<>();

    @Getter
    @Setter
    String od_udaljenost = "";

    @Getter
    @Setter
    String do_udaljenost = "";
    
    @Getter
    @Setter
    String udaljenostRezultat = "";

    /**
     * Creates a new instance of Pogled3
     */
    public Pogled5() throws IOException {
        prijavaKorisnika = CDI.current().select(PrijavaKorisnika.class).get();
        if (!prijavaKorisnika.getPrijavljen()) {
            ExternalContext externalContext = FacesContext.getCurrentInstance().getExternalContext();
            externalContext.redirect(externalContext.getRequestContextPath() + "/index.xhtml");
        } else {
            trenutniKorisnik = prijavaKorisnika.getKorisnik();
            trenutnaLozinka = prijavaKorisnika.getLozinka();
            System.out.println(trenutniKorisnik + " " + trenutnaLozinka);
        }
    }

    @PostConstruct
    public void DohvatiPodatke() {
        prijavaKorisnika = CDI.current().select(PrijavaKorisnika.class).get();
        
        Applikacija3RestKlijent applikacija3RestKlijent = new Applikacija3RestKlijent();
        OdgovorAerodrom odgovor = applikacija3RestKlijent.dajAerodomeKorisnika(OdgovorAerodrom.class,trenutniKorisnik,trenutnaLozinka);
        aerodromiKorisnika = Arrays.asList(odgovor.getOdgovor());
        
        
        for (Aerodrom myairports : aerodromiKorisnika) {
            System.out.println(myairports.getNaziv());
        }
    }
    
    public void obrisiPracenje(){
        Applikacija3RestKlijent applikacija3RestKlijent = new Applikacija3RestKlijent();
        applikacija3RestKlijent.izbrisiPracenjeAerodroma(OdgovorAerodrom.class,odabraniAero1,trenutniKorisnik,trenutnaLozinka);
        DohvatiPodatke();
    }
    
    public void obrisiLetove(){
        Applikacija3RestKlijent applikacija3RestKlijent = new Applikacija3RestKlijent();
        applikacija3RestKlijent.izbrisiLetoveOdredenogAerodroma(OdgovorAerodrom.class,odabraniAero1,trenutniKorisnik,trenutnaLozinka);
        DohvatiPodatke();
    }
    
    public void udaljenostIzmedu(){
        udaljenostRezultat = Aplikacija2WS.udaljenostAerodroma(trenutniKorisnik, trenutnaLozinka, odabraniAero1, odabraniAero2) + "";
        System.out.println(Aplikacija2WS.udaljenostAerodroma(trenutniKorisnik, trenutnaLozinka, odabraniAero1, odabraniAero2) + "!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!" + odabraniAero1 + odabraniAero2);
    }
    
    public void udaljeniAerodromi(){
        
        
        udaljeniAerodromi = Aplikacija2WS.aerodromiUBlizini(trenutniKorisnik,trenutnaLozinka, odabraniAero2, Integer.parseInt(od_udaljenost), Integer.parseInt(do_udaljenost));
    }

}
