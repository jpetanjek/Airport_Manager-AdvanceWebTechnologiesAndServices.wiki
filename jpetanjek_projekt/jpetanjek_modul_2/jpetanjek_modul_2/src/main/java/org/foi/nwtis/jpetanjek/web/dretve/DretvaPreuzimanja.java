/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package org.foi.nwtis.jpetanjek.web.dretve;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.net.Socket;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.sql.Date;
import java.sql.Timestamp;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Properties;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.foi.nwtis.jpetanjek.ejb.eb.Myairports;
import org.foi.nwtis.jpetanjek.ejb.eb.MyairportslogPK;
import org.foi.nwtis.jpetanjek.ejb.sb.AirplanesFacadeLocal;
import org.foi.nwtis.jpetanjek.ejb.sb.AirportsFacadeLocal;
import org.foi.nwtis.jpetanjek.ejb.sb.MyairportsFacadeLocal;
import org.foi.nwtis.jpetanjek.ejb.sb.MyairportslogFacadeLocal;
import org.foi.nwtis.jpetanjek.konfiguracije.Konfiguracija;
import org.foi.nwtis.jpetanjek.konfiguracije.KonfiguracijaApstraktna;
import org.foi.nwtis.jpetanjek.konfiguracije.NeispravnaKonfiguracija;
import org.foi.nwtis.jpetanjek.konfiguracije.NemaKonfiguracije;
import org.foi.nwtis.jpetanjek.konfiguracije.bp.BP_Konfiguracija;
import org.foi.nwtis.jpetanjek.web.podaci.AirportDAO2;
import org.foi.nwtis.jpetanjek.web.podaci.AirportDAO3;
import org.foi.nwtis.jpetanjek.web.podaci.MyAirport;
import org.foi.nwtis.rest.klijenti.OSKlijent;
import org.foi.nwtis.rest.podaci.AvionLeti;

/**
 *
 * @author NWTiS_1
 */
public class DretvaPreuzimanja extends Thread {

    private BP_Konfiguracija konf;
    private OSKlijent oSKlijent;

    String osnKorisnik = "jpetanjek";
    String osnLozinka = "79mV6qPJdwAB";
    String preuzimanje_pocetak = "27.04.2020";
    String preuzimanje_kraj = "30.04.2020";
    String preuzimanje_status = "true";
    int intervalCiklusa = 60 * 1000;
    int preuzimanje_pauza = 1000;

    Boolean krajPreuzimanja = false;

    String adresa = "";
    int port = 0;

    MyairportsFacadeLocal myairportsFacadeLocal;
    MyairportslogFacadeLocal myairportslogFacadeLocal;
    AirportsFacadeLocal airportsFacadeLocal;
    AirplanesFacadeLocal airplanesFacadeLocal;

    public DretvaPreuzimanja(AirportsFacadeLocal airportsFacadeLocal, MyairportsFacadeLocal myairportsFacadeLocal, MyairportslogFacadeLocal myairportslogFacadeLocal, AirplanesFacadeLocal airplanesFacadeLocal, BP_Konfiguracija konf) {
        this.myairportsFacadeLocal = myairportsFacadeLocal;
        this.myairportslogFacadeLocal = myairportslogFacadeLocal;
        this.airplanesFacadeLocal = airplanesFacadeLocal;
        this.airportsFacadeLocal = airportsFacadeLocal;
        
        this.konf = konf;
        osnKorisnik = konf.getKonfig().dajPostavku("OpenSkyNetwork.korisnik");
        osnLozinka = konf.getKonfig().dajPostavku("OpenSkyNetwork.lozinka");
        preuzimanje_pocetak = konf.getKonfig().dajPostavku("preuzimanje.pocetak");
        preuzimanje_kraj = konf.getKonfig().dajPostavku("preuzimanje.kraj");
        intervalCiklusa = Integer.parseInt(konf.getKonfig().dajPostavku("preuzimanje.ciklus")) * 1000;
        preuzimanje_pauza = Integer.parseInt(konf.getKonfig().dajPostavku("preuzimanje.pauza"));
        preuzimanje_status = konf.getKonfig().dajPostavku("preuzimanje.status");
        
        adresa = konf.getKonfig().dajPostavku("server.adresa");
        port = Integer.parseInt(konf.getKonfig().dajPostavku("server.port"));

        this.oSKlijent = new OSKlijent(osnKorisnik, osnLozinka);
    }
    
    @Override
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

                    System.out.println("Dretva preuzimanja radi!!" + adresa + " " + port);
                    
                    if (provjeriDopustenje()) {
                        System.out.println("Dopusteno preuzimanje!");
                        if (pocetak_ciklus >= doVremena * 1000) {
                            List<Myairports> aerodromi_korisnika = myairportsFacadeLocal.findAll();
                            for (Myairports aerodrom : aerodromi_korisnika) {
                                if (myairportslogFacadeLocal.find(new MyairportslogPK(aerodrom.getIdent().getIdent(), new Date(odVremena * 1000))) == null) {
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

                                        airportDAO.zapisiLog(aerodrom.getIdent(), odVremena, trenutni_datum_timestamp, listaAviona.size(), myairportslogFacadeLocal);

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
                        System.out.println("Nije dopusteno preuzimanje - spavam jedan ciklus i provjeravam opet!");
                        Thread.sleep(intervalCiklusa);
                    }

                } catch (InterruptedException ex) {
                    Logger.getLogger(PreuzimanjeLetovaAvionaAerodroma.class.getName()).log(Level.SEVERE, null, ex);
                }
            }
        }
    }

    /**
     * Dohvaćanje broja sekundi ovisno o Stringu određenog patterna iz
     * konfiguracije
     */
    private long dohvatiVrijeme(String vrijeme) {
        String pattern = "dd.MM.yyyy";
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat(pattern);
        java.util.Date datum = new java.sql.Date(2, 2, 1970);
        try {
            datum = simpleDateFormat.parse(vrijeme);
        } catch (ParseException ex) {
            Logger.getLogger(PreuzimanjeLetovaAvionaAerodroma.class.getName()).log(Level.SEVERE, null, ex);
        }
        return datum.getTime() / 1000;
    }

    private boolean provjeriDopustenje() {
        if (posaljiServeruKomandu("KORISNIK admin; LOZINKA foi; STANJE;").equals("OK 11;")) {
            return true;
        } else {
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
        try {
            Socket socket = new Socket(adresa, port);

            OutputStream outs = socket.getOutputStream();
            OutputStreamWriter osw = new OutputStreamWriter(outs, StandardCharsets.UTF_8);
            osw.write(komanda);
            System.out.println("Saljem na app1: " + komanda);
            osw.flush();
            socket.shutdownOutput();

            InputStream inputStream = socket.getInputStream();
            InputStreamReader inputStreamReader = new InputStreamReader(inputStream, StandardCharsets.UTF_8);

            int bajt;
            StringBuilder stringBuilder = new StringBuilder();
            while ((bajt = inputStreamReader.read()) != -1) {
                stringBuilder.append((char) bajt);
            }
            System.out.println("Primljena sa app1: " + stringBuilder.toString());

            socket.shutdownInput();
            socket.close();
            return stringBuilder.toString();

        } catch (IOException ex) {
            Logger.getLogger(PreuzimanjeLetovaAvionaAerodroma.class.getName()).log(Level.SEVERE, null, ex);
        }
        return "";
    }

}
