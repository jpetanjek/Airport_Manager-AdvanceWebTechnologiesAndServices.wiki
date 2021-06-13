/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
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
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.enterprise.inject.spi.CDI;
import javax.faces.context.ExternalContext;
import javax.faces.context.FacesContext;
import javax.inject.Inject;
import lombok.Getter;
import lombok.Setter;
import org.foi.nwtis.jpetanjek.konfiguracije.bp.BP_Konfiguracija;
import org.foi.nwtis.jpetanjek.web.slusaci.SlusacAplikacije3;

/**
 *
 * @author Josip Petanjek
 */
@Named(value = "statusGrupe")
@SessionScoped
public class StatusGrupe implements Serializable {

    @Inject
    PrijavaKorisnika prijavaKorisnika;

    /**
     * Creates a new instance of StatusGrupe
     * @throws java.io.IOException
     */
    public StatusGrupe() throws IOException {
        prijavaKorisnika = CDI.current().select(PrijavaKorisnika.class).get();
        if (!prijavaKorisnika.getPrijavljen()) {
            ExternalContext externalContext = FacesContext.getCurrentInstance().getExternalContext();
            externalContext.redirect(externalContext.getRequestContextPath() + "/index.xhtml");
        } else {
            trenutniKorisnik = prijavaKorisnika.getKorisnik();
            trenutnaLozinka = prijavaKorisnika.getLozinka();
            System.out.println("TESTIRANJE  AUTENTIFIKACIJE");
            System.out.println(trenutniKorisnik+" "+trenutnaLozinka);
        }
    }

    String trenutniKorisnik;
    String trenutnaLozinka;

    @Getter
    @Setter
    String uiStanje = "";
    @Getter
    @Setter
    String uiStanjeGrupe = "";
    @Getter
    @Setter
    String uiUnosAero = "";

    public void stanje() {
        uiStanje = posaljiServeruKomandu("KORISNIK " + trenutniKorisnik + "; LOZINKA " + trenutnaLozinka + "; STANJE;");
    }

    public void radi() {
        uiStanje = posaljiServeruKomandu("KORISNIK " + trenutniKorisnik + "; LOZINKA " + trenutnaLozinka + "; RADI;");
    }

    public void kraj() {
        uiStanje = posaljiServeruKomandu("KORISNIK " + trenutniKorisnik + "; LOZINKA " + trenutnaLozinka + "; KRAJ;");

    }

    public void pauziraj() {
        uiStanje = posaljiServeruKomandu("KORISNIK " + trenutniKorisnik + "; LOZINKA " + trenutnaLozinka + "; PAUZA;");
    }

    public void prijavi() {
        uiStanjeGrupe =  posaljiServeruKomandu("KORISNIK " + trenutniKorisnik + "; LOZINKA " + trenutnaLozinka + "; GRUPA PRIJAVI;");
    }

    public void odjavi() {
        uiStanjeGrupe =  posaljiServeruKomandu("KORISNIK " + trenutniKorisnik + "; LOZINKA " + trenutnaLozinka + "; GRUPA ODJAVI;");

    }

    public void aktiviraj() {
       uiStanjeGrupe =   posaljiServeruKomandu("KORISNIK " + trenutniKorisnik + "; LOZINKA " + trenutnaLozinka + "; GRUPA AKTIVIRAJ;");
    }

    public void blokiraj() {
        uiStanjeGrupe =  posaljiServeruKomandu("KORISNIK " + trenutniKorisnik + "; LOZINKA " + trenutnaLozinka + "; GRUPA BLOKIRAJ;");
    }

    public void trenutnoStanjeGrupe() {
        uiStanjeGrupe = posaljiServeruKomandu("KORISNIK " + trenutniKorisnik + "; LOZINKA " + trenutnaLozinka + "; GRUPA STANJE;");
    }

    public void aerodromi() {
        uiStanjeGrupe =  posaljiServeruKomandu("KORISNIK " + trenutniKorisnik + "; LOZINKA " + trenutnaLozinka + "; GRUPA AERODROMI " + uiUnosAero + ";");
    }

    /**
     * Metoda koja serveru salje unesenu komandu
     *
     * @param komanda Standardna komanda napravljena prema unosu korisnika
     */
    private String posaljiServeruKomandu(String komanda) {
        try {
            BP_Konfiguracija konf = SlusacAplikacije3.bpk;
            String adresa = konf.getKonfig().dajPostavku("server.adresa");
            int port = Integer.parseInt(konf.getKonfig().dajPostavku("server.port"));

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
            Logger.getLogger(StatusGrupe.class.getName()).log(Level.SEVERE, null, ex);
        }
        return "";
    }
}
