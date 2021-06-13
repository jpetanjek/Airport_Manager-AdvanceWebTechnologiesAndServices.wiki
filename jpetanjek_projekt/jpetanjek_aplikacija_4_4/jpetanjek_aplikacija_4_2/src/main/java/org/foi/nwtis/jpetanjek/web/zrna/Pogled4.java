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
import java.sql.Timestamp;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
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
import org.foi.nwtis.jpetanjek.ws.klijent.Aplikacija2WS;
import org.foi.nwtis.jpetanjek.ws.serveri.Aerodrom;
import org.foi.nwtis.jpetanjek.ws.serveri.AvionLeti;

/**
 *
 * @author NWTiS_1
 */
@Named(value = "pogled4")
@SessionScoped
public class Pogled4 implements Serializable {


    @Inject
    PrijavaKorisnika prijavaKorisnika;

    String trenutniKorisnik;
    String trenutnaLozinka;

    @Getter
    @Setter
    List<AvionLeti> avioniAerodroma = new ArrayList<>();
    
    @Getter
    @Setter
    List<AvionLeti> letoviAviona = new ArrayList<>();

    @Getter
    @Setter
    List<Aerodrom> aerodromiKorisnika = new ArrayList<>();

    //20.04.2020 00:00
    @Getter
    @Setter
    String od_datum = "";

    //13.05.2020 00:00
    @Getter
    @Setter
    String do_datum = "";

    /**
     * Creates a new instance of Pogled3
     */
    public Pogled4() throws IOException {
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
        //aerodromiKorisnika = prijavaKorisnika.prijavljeniKorisnik.getMyairportsList();
        //aerodromiKorisnika = myairportsFacadeLocal.findAllWithName(korisniciFacadeLocal.find(prijavaKorisnika.getKorisnik()));
        aerodromiKorisnika=Aplikacija2WS.mojiAerodromi(trenutniKorisnik, trenutnaLozinka);
        for (Aerodrom myairports : aerodromiKorisnika) {
            System.out.println(myairports.getNaziv());
        }
    }

    public void prikaziAvione(String icao){
        try {
            Date date_od = new SimpleDateFormat("dd.MM.yyyy hh:mm").parse(od_datum);
            Date date_do = new SimpleDateFormat("dd.MM.yyyy hh:mm").parse(do_datum);
            long long_od = date_od.getTime() / 1000;
            long lond_do = date_do.getTime() / 1000;
            avioniAerodroma=Aplikacija2WS.poletjeliAvioniAerodroma(trenutniKorisnik, trenutnaLozinka, icao, long_od, lond_do);
        } catch (ParseException ex) {
            Logger.getLogger(Pogled4.class.getName()).log(Level.SEVERE, null, ex);
        }
    }    
    
    public void prikaziLetove(String icao){
        try {
            Date date_od = new SimpleDateFormat("dd.MM.yyyy hh:mm").parse(od_datum);
            Date date_do = new SimpleDateFormat("dd.MM.yyyy hh:mm").parse(do_datum);
            long long_od = date_od.getTime() / 1000;
            long lond_do = date_do.getTime() / 1000;
            letoviAviona=Aplikacija2WS.letoviAviona(trenutniKorisnik, trenutnaLozinka, icao, long_od, lond_do);
        } catch (ParseException ex) {
            Logger.getLogger(Pogled4.class.getName()).log(Level.SEVERE, null, ex);
        }
    }  

    /**
     * Metoda koja vraća datum u obliku standardnog hrvatskog vremena
     * @param longDatum Broj sekundi od 01.01.1970.
     * @return datum u obliku standardnog hrvatskog vremena
     */
    public String hrvDatum(long longDatum) {
        String returnme = "";
        Timestamp timestamp = new Timestamp(longDatum * 1000);
        returnme = new SimpleDateFormat("dd.MM.yyyy hh:mm:ss").format(timestamp);
        return returnme;
    }

}
