package org.foi.nwtis.jpetanjek.web.dretve;

import java.io.File;
import java.sql.Date;
import java.sql.Timestamp;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Iterator;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.annotation.PostConstruct;
import javax.ejb.Asynchronous;
import javax.ejb.EJB;
import javax.ejb.Singleton;
import javax.ejb.Startup;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.servlet.ServletContext;
import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import javax.servlet.annotation.WebListener;
import org.foi.nwtis.jpetanjek.ejb.eb.Airplanes;
import org.foi.nwtis.jpetanjek.konfiguracije.bp.BP_Konfiguracija;
import org.foi.nwtis.rest.klijenti.OSKlijent;
import org.foi.nwtis.rest.podaci.AvionLeti;
import org.foi.nwtis.jpetanjek.ejb.eb.Myairports;
import org.foi.nwtis.jpetanjek.ejb.eb.Myairportslog;
import org.foi.nwtis.jpetanjek.ejb.eb.MyairportslogPK;
import org.foi.nwtis.jpetanjek.ejb.sb.AirplanesFacadeLocal;
import org.foi.nwtis.jpetanjek.ejb.sb.AirportsFacadeLocal;
import org.foi.nwtis.jpetanjek.ejb.sb.MyairportsFacadeLocal;
import org.foi.nwtis.jpetanjek.ejb.sb.MyairportslogFacadeLocal;
import org.foi.nwtis.jpetanjek.konfiguracije.NeispravnaKonfiguracija;
import org.foi.nwtis.jpetanjek.konfiguracije.NemaKonfiguracije;
import org.foi.nwtis.jpetanjek.web.podaci.AirportDAO2;

/**
 * Dretva za upravljanje preuzimanjem podataka iz web servisa u bazu podataka.
 *
 * @author Josip Petanjek
 */

public class PreuzimanjeLetovaAvionaAerodroma2 {

    private BP_Konfiguracija konf;
    private OSKlijent oSKlijent;

    String osnKorisnik = "jpetanjek";
    String osnLozinka = "79mV6qPJdwAB";
    String preuzimanje_pocetak = "27.04.2020";
    String preuzimanje_kraj = "30.04.2020";
    String preuzimanje_status = "true";
    int intervalCiklusa = 60 * 1000;
    int preuzimanje_pauza = 1000;

    @Inject
    MyairportsFacadeLocal myairportsFacadeLocal;
    @Inject
    MyairportslogFacadeLocal myairportslogFacade;
    @Inject
    AirportsFacadeLocal airportsFacadeLocal;
    @Inject
    AirplanesFacadeLocal airplanesFacadeLocal;

    Boolean krajPreuzimanja = false;

    /**
     * Konstruktor za dretvu.
     *
     * @param konf Objekt konfiguracije za preuzimanje postavki.
     */
    public PreuzimanjeLetovaAvionaAerodroma2() {

    }

    private boolean postConstrtuctApp = false;

    @PostConstruct
    public void nesto() {
        System.out.println("Pokrenut servis");
        postConstrtuctApp = true;
        this.oSKlijent = new OSKlijent(osnKorisnik, osnLozinka);
        run();
    }

    public void start1(BP_Konfiguracija konf) {
        this.konf = konf;
        osnKorisnik = konf.getKonfig().dajPostavku("OpenSkyNetwork.korisnik");
        osnLozinka = konf.getKonfig().dajPostavku("OpenSkyNetwork.lozinka");
        preuzimanje_pocetak = konf.getKonfig().dajPostavku("preuzimanje.pocetak");
        preuzimanje_kraj = konf.getKonfig().dajPostavku("preuzimanje.kraj");
        intervalCiklusa = Integer.parseInt(konf.getKonfig().dajPostavku("preuzimanje.ciklus")) * 1000;
        preuzimanje_pauza = Integer.parseInt(konf.getKonfig().dajPostavku("preuzimanje.pauza"));
        preuzimanje_status = konf.getKonfig().dajPostavku("preuzimanje.status");

        this.oSKlijent = new OSKlijent(osnKorisnik, osnLozinka);
    }

    public void run() {
        if (preuzimanje_status.equals("true")) {
            System.out.println(osnKorisnik + " " + osnLozinka);

            long odVremena = dohvatiVrijeme(preuzimanje_pocetak);

            long doVremena = odVremena + 86400;

            long krajnjeVrijeme = dohvatiVrijeme(preuzimanje_kraj);

            while (!krajPreuzimanja) {
                try {
                    long pocetak_ciklus = System.currentTimeMillis();
                    System.out.println("Pocetak OdVremena: " + odVremena + " DoVremena: " + doVremena + " Krajnje: " + krajnjeVrijeme + " Trenutno: " + pocetak_ciklus / 1000 + " Izracun: " + (pocetak_ciklus - doVremena * 1000));
                    if (provjeriApp1()) {
                        if (pocetak_ciklus >= doVremena * 1000) {
                            List<Myairports> aerodromi_korisnika = myairportsFacadeLocal.findAll();
                            for (Myairports aerodrom : aerodromi_korisnika) {
                                if (myairportslogFacade.find(new MyairportslogPK(aerodrom.getIdent().getIdent(), new Date(odVremena * 1000))) == null) {
                                    long pocetak_pauza = System.currentTimeMillis();
                                    List<AvionLeti> listaAviona = this.oSKlijent.getDepartures(aerodrom.getIdent().getIdent(), odVremena, doVremena);
                                    Timestamp trenutni_datum_timestamp = new Timestamp(System.currentTimeMillis());
                                    if (listaAviona.size() > 0) {
                                        AirportDAO2 airportDAO = new AirportDAO2();

                                        try {
                                            airportDAO.zapisiAirplanes(listaAviona, trenutni_datum_timestamp, airportsFacadeLocal, airplanesFacadeLocal);
                                        } catch (Exception ex) {
                                            Logger.getLogger(PreuzimanjeLetovaAvionaAerodroma2.class.getName()).log(Level.SEVERE, null, ex);
                                        }

                                        airportDAO.zapisiLog(aerodrom.getIdent(), odVremena, trenutni_datum_timestamp, listaAviona.size(), myairportslogFacade);

                                    }
                                    long kraj_pauza = System.currentTimeMillis() - pocetak_pauza;
                                    if ((preuzimanje_pauza - kraj_pauza) >= 0) {
                                        System.out.println("Spavanje za preuzimanje aviona, spavam " + (preuzimanje_pauza - kraj_pauza));
                                        Thread.sleep(preuzimanje_pauza - kraj_pauza);
                                    }
                                } else {
                                    System.out.println("Vec zapisano u log pa se preskace!");
                                }
                            }
                            odVremena = doVremena;
                            doVremena = odVremena + 86400;
                            System.out.println("OdVremena: " + odVremena + " DoVremena: " + doVremena + " Krajnje: " + krajnjeVrijeme);

                            if (krajnjeVrijeme <= odVremena) {
                                System.out.println("Dretva je zavrsila obradu! Gasi se!");
                                krajPreuzimanja = true;
                            } else {
                                long kraj_ciklus = System.currentTimeMillis() - pocetak_ciklus;

                                if ((intervalCiklusa - kraj_ciklus) >= 0) {
                                    System.out.println("Kraj ciklusa, spavam " + (intervalCiklusa - kraj_ciklus));
                                    Thread.sleep(intervalCiklusa - kraj_ciklus);
                                } else {
                                    long izracun = intervalCiklusa - kraj_ciklus;
                                    while (izracun < 0) {
                                        izracun += intervalCiklusa;
                                    }
                                    System.out.println("Obrada je trajala " + kraj_ciklus + " , to je duze nego ocekivano, obnavljam ciklus spavanjem " + izracun);
                                    Thread.sleep(izracun);
                                }
                            }

                        } else {
                            System.out.println("Spavam jedan dan!");
                            Thread.sleep(86400 * 1000);
                        }
                    } else {
                        Thread.sleep(intervalCiklusa);
                    }

                } catch (InterruptedException ex) {
                    Logger.getLogger(PreuzimanjeLetovaAvionaAerodroma2.class.getName()).log(Level.SEVERE, null, ex);
                }
            }
        }
    }

    public boolean provjeriApp1() {
        String odgovor = "OK 21;";
        if (odgovor.equals("OK 21;")) {
            return true;
        } else {
            return false;
        }
    }

    /**
     * Dohvaćanje broja sekundi ovisno o Stringu određenog patterna iz
     * konfiguracije
     */
    private long dohvatiVrijeme(String vrijeme) {
        String pattern = "dd.MM.yyyy";
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat(pattern);
        java.util.Date datum = new Date(2, 2, 1970);
        try {
            datum = simpleDateFormat.parse(vrijeme);
        } catch (ParseException ex) {
            Logger.getLogger(PreuzimanjeLetovaAvionaAerodroma2.class.getName()).log(Level.SEVERE, null, ex);
        }
        return datum.getTime() / 1000;
    }

}
