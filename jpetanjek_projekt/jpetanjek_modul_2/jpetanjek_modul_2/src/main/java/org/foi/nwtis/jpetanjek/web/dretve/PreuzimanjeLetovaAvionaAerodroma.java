package org.foi.nwtis.jpetanjek.web.dretve;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.sql.Date;
import java.sql.Timestamp;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.ejb.Asynchronous;
import org.foi.nwtis.jpetanjek.konfiguracije.bp.BP_Konfiguracija;
import org.foi.nwtis.rest.klijenti.OSKlijent;
import org.foi.nwtis.rest.podaci.AvionLeti;
import org.foi.nwtis.jpetanjek.web.podaci.AirportDAO3;
import org.foi.nwtis.jpetanjek.web.podaci.MyAirport;

/**
 * Dretva za upravljanje preuzimanjem podataka iz web servisa u bazu podataka.
 *
 * @author Josip Petanjek
 */
public class PreuzimanjeLetovaAvionaAerodroma {

    private BP_Konfiguracija konf;
    private OSKlijent oSKlijent;
    /**
     * String osnKorisnik = "jpetanjek"; String osnLozinka = "79mV6qPJdwAB";
     * String preuzimanje_pocetak = "27.04.2020"; String preuzimanje_kraj =
     * "30.04.2020"; String preuzimanje_status = "false"; int intervalCiklusa =
     * 60 * 1000; int preuzimanje_pauza = 1000;
     */
    String osnKorisnik = "";
    String osnLozinka = "";
    String preuzimanje_pocetak = "0.0.0";
    String preuzimanje_kraj = "0.0.0";
    String preuzimanje_status = "false";
    int intervalCiklusa = 0;
    int preuzimanje_pauza = 0;

    String adresa = "";
    int port = 0;

    /*
    @Inject
    MyairportsFacadeLocal myairportsFacadeLocal;
    @Inject
    MyairportslogFacadeLocal myairportslogFacade;
    @Inject
    AirportsFacadeLocal airportsFacadeLocal;
    @Inject
    AirplanesFacadeLocal airplanesFacadeLocal;
     */
    Boolean krajPreuzimanja = false;

    /**
     * Konstruktor za dretvu.
     *
     * @param konf Objekt konfiguracije za preuzimanje postavki.
     */
    public PreuzimanjeLetovaAvionaAerodroma() {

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

        adresa = "localhost";
        port = Integer.parseInt(konf.getKonfig().dajPostavku("server.port"));

        this.oSKlijent = new OSKlijent(osnKorisnik, osnLozinka);
    }

    @Asynchronous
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
                    if (pocetak_ciklus >= doVremena * 1000) {
                        List<MyAirport> aerodromi_korisnika = AirportDAO3.dajSveMyAirports(konf);
                        for (MyAirport aerodrom : aerodromi_korisnika) {
                            if (!AirportDAO3.logPostoji(konf, aerodrom.getIdent(), odVremena)) {
                                long pocetak_pauza = System.currentTimeMillis();
                                List<AvionLeti> listaAviona = this.oSKlijent.getDepartures(aerodrom.getIdent(), odVremena, doVremena);
                                Timestamp trenutni_datum_timestamp = new Timestamp(System.currentTimeMillis());
                                if (listaAviona.size() > 0) {
                                    AirportDAO3.zapisiAirplanes(konf, listaAviona, trenutni_datum_timestamp);
                                    AirportDAO3.zapisiLog(konf, aerodrom.getIdent(), odVremena, trenutni_datum_timestamp, listaAviona.size());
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
        java.util.Date datum = new Date(2, 2, 1970);
        try {
            datum = simpleDateFormat.parse(vrijeme);
        } catch (ParseException ex) {
            Logger.getLogger(PreuzimanjeLetovaAvionaAerodroma.class.getName()).log(Level.SEVERE, null, ex);
        }
        return datum.getTime() / 1000;
    }

    private boolean provjeriDopustenje() {
        return true;
    }

    /**
     * Metoda koja serveru salje unesenu komandu
     *
     * @param komanda Standardna komanda napravljena prema unosu korisnika
     */
    private void posaljiServeruKomandu(String komanda) {
        try {
            Socket socket = new Socket(adresa, port);

            OutputStream outs = socket.getOutputStream();
            OutputStreamWriter osw = new OutputStreamWriter(outs, StandardCharsets.UTF_8);
            osw.write(komanda);
            osw.flush();
            socket.shutdownOutput();

            InputStream inputStream = socket.getInputStream();
            InputStreamReader inputStreamReader = new InputStreamReader(inputStream, StandardCharsets.UTF_8);

            int bajt;
            StringBuilder stringBuilder = new StringBuilder();
            while ((bajt = inputStreamReader.read()) != -1) {
                stringBuilder.append((char) bajt);
            }
            System.out.println(stringBuilder.toString());

            socket.shutdownInput();
            socket.close();

        } catch (IOException ex) {
            Logger.getLogger(PreuzimanjeLetovaAvionaAerodroma.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

}
