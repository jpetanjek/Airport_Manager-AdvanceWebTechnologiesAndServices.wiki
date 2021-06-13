/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package org.foi.nwtis.jpetanjek.podaci;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.foi.nwtis.jpetanjek.konfiguracije.bp.BP_Konfiguracija;

/**
 *
 * @author NWTiS_1
 */
public class KorisnikDAO {
    
     /**
     * Metoda za autentifikaciju korisnika.
     *
     * @param korisnik String korisničkog imena korisnika.
     * @param lozinka String lozinke korisnika.
     * @param bpk Objekt konfiguracije.
     * @return True ako je autentificiran, false ako nije.
     */
    public static Boolean autentifikacijaKorisnika(String korisnik, String lozinka, BP_Konfiguracija bpk) {
        String url = bpk.getServerDatabase() + bpk.getUserDatabase();
        String bpkorisnik = bpk.getUserUsername();
        String bplozinka = bpk.getUserPassword();
        String upit = "SELECT * FROM korisnici WHERE "
                + "KOR_IME = '" + korisnik + "' and LOZINKA = '" + lozinka + "'";

        
        try {
            Class.forName(bpk.getDriverDatabase(url));
            try (
                    Connection con = DriverManager.getConnection(url, bpkorisnik, bplozinka);
                    Statement s = con.createStatement();
                    ResultSet rs = s.executeQuery(upit)) {
                if (rs.next() == false) {
                    return false;
                } else {
                    return true;
                }
            } catch (SQLException ex) {
                Logger.getLogger(KorisnikDAO.class.getName()).log(Level.SEVERE, null, ex);
            }
        } catch (ClassNotFoundException ex) {
            Logger.getLogger(KorisnikDAO.class.getName()).log(Level.SEVERE, null, ex);
        }
        return false;
    }
    
    /**
     * Metoda za dodavanje novog korisnika odnosno njegovu
     * registraciju.
     * @param k Objekt tipa Korisnik koji se želi dodati u bazu
     * podataka.
     * @param lozinka String lozinke korisnika.
     * @param bpk Objekt konfiguracije.
     * @return True ako je dodan, false ako je došlo do nekih problema.
     */
    public static Boolean dodajKorisnika(String k, String lozinka, BP_Konfiguracija bpk) {
        String url = bpk.getServerDatabase() + bpk.getUserDatabase();
        String bpkorisnik = bpk.getUserUsername();
        String bplozinka = bpk.getUserPassword();


        String upit = "INSERT INTO korisnici (KOR_IME, LOZINKA) VALUES ("
                + "'" + k + "', '" + lozinka + "')";

        try {
            Class.forName(bpk.getDriverDatabase(url));

            try (
                    Connection con = DriverManager.getConnection(url, bpkorisnik, bplozinka);
                    Statement s = con.createStatement()) {

                int brojAzuriranja = s.executeUpdate(upit);

                return brojAzuriranja == 1;

            } catch (SQLException ex) {
                Logger.getLogger(KorisnikDAO.class.getName()).log(Level.SEVERE, null, ex);
            }
        } catch (ClassNotFoundException ex) {
            Logger.getLogger(KorisnikDAO.class.getName()).log(Level.SEVERE, null, ex);
        }
        return false;
    }
    
}
