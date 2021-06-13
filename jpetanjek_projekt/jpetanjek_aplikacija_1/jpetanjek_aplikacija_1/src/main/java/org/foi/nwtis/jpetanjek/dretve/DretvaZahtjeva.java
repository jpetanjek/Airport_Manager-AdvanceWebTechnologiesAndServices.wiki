package org.foi.nwtis.jpetanjek.dretve;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.sql.Date;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.foi.nwtis.dkermek.ws.serveri.Aerodrom;
import org.foi.nwtis.dkermek.ws.serveri.StatusKorisnika;
import org.foi.nwtis.jpetanjek.klijenti.AerodromiWS_Klijent;
import org.foi.nwtis.jpetanjek.klijenti.Projekt3_WS;
import org.foi.nwtis.jpetanjek.konfiguracije.bp.BP_Konfiguracija;
import org.foi.nwtis.jpetanjek.podaci.KorisnikDAO;
import org.foi.nwtis.jpetanjek.web.slusaci.SlusacAplikacije;

/**
 *
 * @author NWTiS_1
 */
public class DretvaZahtjeva extends Thread {

    private final Socket socket;
    private OutputStream outputStream;
    private final BP_Konfiguracija bpk;
    private final String subIme;
    private final String subLozinka;
    private String trenutniKorisnik;
    private String trenutniLozinka;

    public DretvaZahtjeva(Socket socket) {
        this.socket = socket;
        this.bpk = SlusacAplikacije.bpk;
        subIme = bpk.getKonfig().dajPostavku("user.subversionname");
        subLozinka = bpk.getKonfig().dajPostavku("user.subversionlozinka");
    }

    @Override
    public void interrupt() {
        try {
            socket.close();
        } catch (IOException ex) {
            Logger.getLogger(DretvaZahtjeva.class.getName()).log(Level.SEVERE, null, ex);
        }
        super.interrupt();
    }

    @Override
    public synchronized void start() {
        super.start();
    }

    @Override
    public void run() {
        try {
            InputStream inputStream = socket.getInputStream();
            String komanda = null;

            InputStreamReader inputStreamReader = new InputStreamReader(inputStream, StandardCharsets.UTF_8);
            int bajt;
            StringBuilder stringBuilder = new StringBuilder();

            while ((bajt = inputStreamReader.read()) != -1) {
                stringBuilder.append((char) bajt);
            }
            komanda = stringBuilder.toString();
            System.out.println("Primljena komanda: " + komanda);
            socket.shutdownInput();

            outputStream = socket.getOutputStream();
            if (!ispravnaKomanda(komanda)) {
                odgovori("ERROR 02; Sintaksa nije ispravna!");
            } else {
                String[] obrada = komanda.split(" ");
                for (int i = 0; i < obrada.length; i++) {
                    obrada[i] = obrada[i].replace(";", "");
                    obrada[i] = obrada[i].replace(",", "");
                }

                if (obrada[4].equals("DODAJ")) {
                    obradiKomandu(obrada, komanda);
                } else {
                    if (autentifikacija(obrada[1], obrada[3])) {
                        trenutniKorisnik = obrada[1];
                        trenutniLozinka = obrada[3];
                        obradiKomandu(obrada, komanda);
                    } else {
                        odgovori("ERROR 03; Autentifikacija nije uspijela");
                    }
                }

            }
        } catch (IOException ex) {
            Logger.getLogger(DretvaZahtjeva.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    /**
     * Metoda za provjeravanje ispravnosti sintakse unesene komande.
     *
     * @param line Unos korisnika
     * @return True ako je ispravna komanda, false ako nije ispravna komanda
     */
    public boolean ispravnaKomanda(String line) {
        String regExProvjera = "^(KORISNIK [\\w]+;) (LOZINKA [\\w]+;) (((KRAJ;$)|(DODAJ;$)|(PAUZA;$)|(RADI;$)|(STANJE;$))|"
                + "(GRUPA (((PRIJAVI;)$)|((ODJAVI;)$)|((AKTIVIRAJ;)$)|((BLOKIRAJ;)$)|((STANJE;)$)|((AERODROMI (\\w+,? ?)+;)$))))";
        Pattern p = Pattern.compile(regExProvjera);
        Matcher m = p.matcher(line);
        return m.matches();
    }

    /**
     * Autentifikacija korisnika, provjerava se kolekcija korisnika za korisnika
     * s istim imenom i lozinkom
     *
     * @param kor_ime
     * @param lozinka
     * @return True ako odgovora lozinka i ime, false ako ne odgovara
     */
    public boolean autentifikacija(String kor_ime, String lozinka) {
        return KorisnikDAO.autentifikacijaKorisnika(kor_ime, lozinka, bpk);
    }

    /**
     * Metoda koja vraca dani odgovor korisniku
     *
     * @param odgovor Odgovor koji zelimo prosljediti korisniku
     */
    public void odgovori(String odgovor) {
        try {
            OutputStreamWriter osw = new OutputStreamWriter(this.outputStream, StandardCharsets.UTF_8);
            osw.write(odgovor);
            osw.flush();
            System.out.println("Odgovaram: " + odgovor);
            socket.shutdownOutput();
            socket.close();
        } catch (IOException ex) {
            Logger.getLogger(DretvaZahtjeva.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    /**
     * Metoda u kojoj se ovisno o komandi korisnika poziva metoda za obradu
     * iste.
     *
     * @param obrada
     */
    public void obradiKomandu(String[] obrada, String komanda) {

        switch (obrada[4]) {
            case "DODAJ":
                postupakDodaj(obrada[1], obrada[3], komanda);
                break;
            case "PAUZA":
                postupakPauza(komanda);
                break;
            case "RADI":
                postupakRadi(komanda);
                break;
            case "KRAJ":
                postupakKraj(komanda);
                break;
            case "STANJE":
                postupakStanje(komanda);
                break;
            case "GRUPA":

                if (AerodromiWS_Klijent.autenticirajGrupu(subIme, subLozinka)) {
                    switch (obrada[5]) {
                        case "PRIJAVI":
                            postupakPrijavi(komanda);
                            break;
                        case "ODJAVI":
                            postupakOdjavi(komanda);
                            break;
                        case "AKTIVIRAJ":
                            postupakAktiviraj(komanda);
                            break;
                        case "BLOKIRAJ":
                            postupakBlokiraj(komanda);
                            break;
                        case "STANJE":
                            postupakStanjeGrupe(komanda);
                            break;
                        case "AERODROMI":
                            postupakAeordromi(obrada, komanda);
                            break;
                    }
                } else {
                    odgovori("ERR 21");
                }

                break;
            default:
                odgovori("OK 10;");
                break;
        }
    }

    private void obradaKomandeREST(String komanda, String kor_ime, String lozinka) {
        Projekt3_WS projekt3_WS = new Projekt3_WS(kor_ime, lozinka);
        projekt3_WS.komandaVrijeme("", komanda, new Date(System.currentTimeMillis()).toString());
    }

    private void postupakDodaj(String kor_ime, String lozinka, String komanda) {
        if (KorisnikDAO.dodajKorisnika(kor_ime, lozinka, bpk)) {
            obradaKomandeREST(komanda, kor_ime, lozinka);
            odgovori("OK 10;");

        } else {
            odgovori("ERR 12;");
        }
    }

    private void postupakPauza(String komanda) {
        System.out.println(Posluzitelj.korisnikStatus);
        if (Posluzitelj.korisnikStatus) {
            odgovori("OK 10;");
            Posluzitelj.korisnikStatus = false;
            obradaKomandeREST(komanda, trenutniKorisnik, trenutniLozinka);
        } else {
            odgovori("ERR 13;");
        }
        System.out.println(Posluzitelj.korisnikStatus);
    }

    private void postupakRadi(String komanda) {
        System.out.println(Posluzitelj.korisnikStatus);

        if (!Posluzitelj.korisnikStatus) {
            Posluzitelj.korisnikStatus = true;
            odgovori("OK 10;");
            obradaKomandeREST(komanda, trenutniKorisnik, trenutniLozinka);
        } else {
            odgovori("ERR 13;");
        }

    }

    private void postupakKraj(String komanda) {
        obradaKomandeREST(komanda, trenutniKorisnik, trenutniLozinka);
        odgovori("OK 10;");
        Posluzitelj.interrupted();
        this.interrupt();
    }

    private void postupakStanje(String komanda) {
        System.out.println(Posluzitelj.korisnikStatus);

        if (Posluzitelj.korisnikStatus) {
            obradaKomandeREST(komanda, trenutniKorisnik, trenutniLozinka);
            odgovori("OK 11;");
        } else {
            odgovori("OK 12;");
        }

    }

    private void postupakPrijavi(String komanda) {
        
        if (AerodromiWS_Klijent.dajStatusGrupe(subIme, subLozinka) == StatusKorisnika.REGISTRIRAN) {
            odgovori("ERR 20;");
        } else {
            AerodromiWS_Klijent.autenticirajGrupu(subIme, subLozinka);
            obradaKomandeREST(komanda, trenutniKorisnik, trenutniLozinka);
            System.out.println(AerodromiWS_Klijent.registrirajGrupu(subIme, subLozinka));
            odgovori("OK 20;");
        }

    }

    private void postupakOdjavi(String komanda) {

        System.out.println(AerodromiWS_Klijent.dajStatusGrupe(subIme, subLozinka));

        
        if (AerodromiWS_Klijent.dajStatusGrupe(subIme, subLozinka) == StatusKorisnika.DEREGISTRIRAN) {
            odgovori("ERR 20;");
        } else {
            obradaKomandeREST(komanda, trenutniKorisnik, trenutniLozinka);
            AerodromiWS_Klijent.autenticirajGrupu(subIme, subLozinka);

            System.out.println(AerodromiWS_Klijent.deregistrirajGrupu(subIme, subLozinka));
            odgovori("OK 20;");
        }
    }

    private void postupakAktiviraj(String komanda) {

        System.out.println(AerodromiWS_Klijent.dajStatusGrupe(subIme, subLozinka));
        

        if (AerodromiWS_Klijent.dajStatusGrupe(subIme, subLozinka) == StatusKorisnika.AKTIVAN || AerodromiWS_Klijent.dajStatusGrupe(subIme, subLozinka) == StatusKorisnika.NEPOSTOJI) {
            odgovori("ERR 20;");
        } else {
            obradaKomandeREST(komanda, trenutniKorisnik, trenutniLozinka);
            AerodromiWS_Klijent.autenticirajGrupu(subIme, subLozinka);

            System.out.println(AerodromiWS_Klijent.aktivirajGrupu(subIme, subLozinka));
            odgovori("OK 20;");
        }

    }

    private void postupakBlokiraj(String komanda) {
        System.out.println(AerodromiWS_Klijent.dajStatusGrupe(subIme, subLozinka));
        
        if (AerodromiWS_Klijent.dajStatusGrupe(subIme, subLozinka) == StatusKorisnika.BLOKIRAN) {
            odgovori("ERR 20;");
        } else {
            obradaKomandeREST(komanda, trenutniKorisnik, trenutniLozinka);

            AerodromiWS_Klijent.autenticirajGrupu(subIme, subLozinka);

            System.out.println(AerodromiWS_Klijent.blokirajGrupu(subIme, subLozinka));
            odgovori("OK 20;");
        }

    }

    private void postupakStanjeGrupe(String komanda) {
        System.out.println(AerodromiWS_Klijent.dajStatusGrupe(subIme, subLozinka));
        switch (AerodromiWS_Klijent.dajStatusGrupe(subIme, subLozinka)) {
            case AKTIVAN:
                obradaKomandeREST(komanda, trenutniKorisnik, trenutniLozinka);

                odgovori("OK 21;");
                break;
            case REGISTRIRAN:
                obradaKomandeREST(komanda, trenutniKorisnik, trenutniLozinka);

                odgovori("OK 21;");
                break;
            case BLOKIRAN:
                obradaKomandeREST(komanda, trenutniKorisnik, trenutniLozinka);

                odgovori("OK 22;");
                break;
            case DEREGISTRIRAN:
                odgovori("ERR 21;");
                break;
            case PASIVAN:
                odgovori("ERR 21;");
                break;

            case NEAKTIVAN:
                odgovori("ERR 21;");
                break;
            case NEPOSTOJI:
                odgovori("ERR 21;");
                break;
        }
    }

    private void postupakAeordromi(String[] obrada, String komanda) {
        if (AerodromiWS_Klijent.dajStatusGrupe(subIme, subLozinka) == StatusKorisnika.BLOKIRAN) {
            if (AerodromiWS_Klijent.obrisiSveAerodromeGrupe(subIme, subLozinka)) {

                for (int i = 6; i < obrada.length; i++) {
                    System.out.println(AerodromiWS_Klijent.autenticirajGrupu(subIme, subLozinka));

                    System.out.println("Dodajem aerodrom grupi " + obrada[i] + " rez:" + AerodromiWS_Klijent.dodajAerodromIcaoGrupi(subIme, subLozinka, obrada[i]));
                }
                
                System.out.println("Lista aerodroma: ");
                List<Aerodrom> listAero = AerodromiWS_Klijent.dajSveAerodromeGrupe(subIme, subLozinka);
                for (Aerodrom aerodrom : listAero) {
                    System.out.println(aerodrom.getNaziv());
                }
                obradaKomandeREST(komanda, trenutniKorisnik, trenutniLozinka);

                odgovori("OK 20;");
            } else {
                odgovori("ERR 32;");//Nije se obrisalo
            }
        } else {
            odgovori("ERR 31;");//NIJE BLOKIRANO
        }
    }

}
