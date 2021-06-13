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
import java.sql.Date;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.enterprise.inject.spi.CDI;
import javax.faces.context.ExternalContext;
import javax.faces.context.FacesContext;
import javax.inject.Inject;
import lombok.Getter;
import lombok.Setter;
import org.foi.nwtis.jpetanjek.ejb.eb.Airports;
import org.foi.nwtis.jpetanjek.ejb.eb.Myairports;
import org.foi.nwtis.jpetanjek.ejb.mdb.Klijent4;
import org.foi.nwtis.jpetanjek.ejb.sb.AirportsFacadeLocal;
import org.foi.nwtis.jpetanjek.ejb.sb.KorisniciFacadeLocal;
import org.foi.nwtis.jpetanjek.ejb.sb.MyairportsFacadeLocal;
import org.foi.nwtis.jpetanjek.konfiguracije.bp.BP_Konfiguracija;
import org.foi.nwtis.jpetanjek.web.slusaci.SlusacAplikacije4;
import org.foi.nwtis.podaci.Aerodrom;
import org.foi.nwtis.rest.klijenti.LIQKlijent;
import org.foi.nwtis.rest.klijenti.OWMKlijent;
import org.foi.nwtis.rest.podaci.Lokacija;
import org.foi.nwtis.rest.podaci.MeteoPodaci;

/**
 *
 * @author NWTiS_1
 */
@Named(value = "pogled3")
@SessionScoped
public class Pogled3 implements Serializable {

    @Inject
    AirportsFacadeLocal airportsFacadeLocal;

    @Inject
    MyairportsFacadeLocal myairportsFacadeLocal;

    @Inject
    KorisniciFacadeLocal korisniciFacadeLocal;

    @Inject
    PrijavaKorisnika prijavaKorisnika;

    String trenutniKorisnik;
    String trenutnaLozinka;

    @Getter
    @Setter
    String naziv;

    @Getter
    @Setter
    String odabraniAero;

    @Getter
    @Setter
    List<Myairports> aerodromiKorisnika = new ArrayList<>();

    @Getter
    @Setter
    List<Airports> filtriraniAerodromi = new ArrayList<>();

    /**
     * Creates a new instance of Pogled3
     */
    public Pogled3() throws IOException {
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
        aerodromiKorisnika = myairportsFacadeLocal.findAllWithName(korisniciFacadeLocal.find(prijavaKorisnika.getKorisnik()));
        for (Myairports myairports : aerodromiKorisnika) {
            System.out.println(myairports.getIdent().getName());
        }
    }

    /**
     * Metoda za pretraživanje aerodroma prema imenu korištenjem Criteria API
     */
    public void capi() {
        filtriraniAerodromi = airportsFacadeLocal.findAllWithNameCAPI("%" + naziv + "%");
        
    }

    /**
     * Metoda za prikaz meteoroloških i geografskih podataka o aerodormu.
     *
     * @param icao Oznaka aerodroma.
     * @return Meteoroloških i geografskih podaci o aerodormu
     */
    public String prikaziGeo(Airports odabrani) {

        System.out.println(odabrani);
        String[] koordinate = odabrani.getCoordinates().split(",");

        String gpsbps = "";
        String gpsbpd = "";
        String gpsnas = "";
        String gpsnad = "";
        String temp = "";
        String vlaga = "";

        try {
            BP_Konfiguracija bpk = SlusacAplikacije4.bpk;
            System.out.println("BPK: " + bpk);
            String apikljucLIQ = bpk.getKonfig().dajPostavku("LocationIQ.token");
            System.out.println("LOCATION IQ: " + apikljucLIQ);
            LIQKlijent liqk = new LIQKlijent(apikljucLIQ);
            Lokacija lokacija = liqk.getGeoLocation(odabrani.getName());

            String apikljucOWM = bpk.getKonfig().dajPostavku("OpenWeatherMap.apikey");
            OWMKlijent owmk = new OWMKlijent(apikljucOWM);
            MeteoPodaci meteoPodaci = owmk.getRealTimeWeather(lokacija.getLatitude(), lokacija.getLongitude());

            if (odabrani == null || lokacija == null || meteoPodaci == null) {
                gpsbps = "";
                gpsbpd = "";
                gpsnas = "";
                gpsnad = "";
                temp = "";
                vlaga = "";
            } else {

                gpsbps = koordinate[1];
                gpsbpd = koordinate[0];
                gpsnas = lokacija.getLatitude();
                gpsnad = lokacija.getLongitude();
                temp = meteoPodaci.getTemperatureValue() + "";
                vlaga = meteoPodaci.getHumidityValue() + "";
            }
        } catch (Exception ex) {
            System.out.println(ex);
        }

        return "BPS: " + gpsbps + " BPD: " + gpsbpd + " NAS: " + gpsnas + " NAD: " + gpsnad + " Temp: " + temp + " Vlaga: " + vlaga;
    }

    public void dodajPrekoWS() {
        System.out.println("Odabrani aero " + odabraniAero);
        Klijent4.posalji(trenutniKorisnik + ";" + odabraniAero);
        aerodromiKorisnika = myairportsFacadeLocal.findAllWithName(korisniciFacadeLocal.find(prijavaKorisnika.getKorisnik()));
        
        Myairports dodaj = new Myairports();
        dodaj.setIdent(airportsFacadeLocal.find(odabraniAero));
        dodaj.setStored(new Date(System.currentTimeMillis()));
        dodaj.setUsername(korisniciFacadeLocal.find(prijavaKorisnika.getKorisnik()));
        
        aerodromiKorisnika.add(dodaj);
        
        for (Airports airports : filtriraniAerodromi) {
            if(airports.getIdent().equals(odabraniAero)){
                filtriraniAerodromi.remove(airports);
                break;
            }
            
        }
        
    }

}
