/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package org.foi.nwtis.jpetanjek.ws.klijent;

import java.util.List;
import org.foi.nwtis.jpetanjek.ws.serveri.Aerodrom;

/**
 *
 * @author NWTiS_1
 */
public class Aplikacija2WS {
    
    /**
     * Metoda za poziv web servisa - dohvaćanje aerodroma korisnika, odnosno
     * MYAIRPORTS.
     *
     * @param korisnik String korisničkog imena korisnika.
     * @param lozinka String lozinke korisnika.
     * @return Lista aerodroma korisnika.
     */
    public static List<Aerodrom> mojiAerodromi(String korisnik, String lozinka){
        List<Aerodrom> aerodromi = null;
        
        try {
            org.foi.nwtis.jpetanjek.ws.serveri.DrugiZadatak_Service service = new org.foi.nwtis.jpetanjek.ws.serveri.DrugiZadatak_Service();
            org.foi.nwtis.jpetanjek.ws.serveri.DrugiZadatak port = service.getDrugiZadatakPort();
            aerodromi = port.mojiAerodromi(korisnik, lozinka);
        } catch (Exception ex) {
            System.out.println(ex.getMessage());
        }

        return aerodromi;
    }
    
    /**
     * Metoda za poziv web servisa - dohvaćanje aerodroma sa sličnim nazivom.
     * @param korisnik String korisničkog imena korisnika.
     * @param lozinka String lozinke korisnika.
     * @param naziv String naziva aerodroma.
     * @return Lista aerodroma sličnog naziva.
     */
    public static List<Aerodrom> dohvatiAerodromeNaziv(String korisnik, String lozinka, String naziv) {
        List<Aerodrom> aerodromi = null;

        try {
            org.foi.nwtis.jpetanjek.ws.serveri.DrugiZadatak_Service service = new org.foi.nwtis.jpetanjek.ws.serveri.DrugiZadatak_Service();
            org.foi.nwtis.jpetanjek.ws.serveri.DrugiZadatak port = service.getDrugiZadatakPort();

            aerodromi = port.dohvatiAerodromeNaziv(korisnik, lozinka, naziv);
        } catch (Exception ex) {
            System.out.println(ex.getMessage());
        }

        return aerodromi;
    }
    
    /**
     * Metoda za poziv web servisa - dohvaćanje aerodroma prema državi.
     *
     * @param korisnik String korisničkog imena korisnika.
     * @param lozinka String lozinke korisnika.
     * @param naziv String kratice države
     * @return Lista aerodroma iz dane države.
     */
    public static List<Aerodrom> dohvatiAerodromeDrzava(String korisnik, String lozinka, String naziv) {
        List<Aerodrom> aerodromi = null;

        try {
            org.foi.nwtis.jpetanjek.ws.serveri.DrugiZadatak_Service service = new org.foi.nwtis.jpetanjek.ws.serveri.DrugiZadatak_Service();
            org.foi.nwtis.jpetanjek.ws.serveri.DrugiZadatak port = service.getDrugiZadatakPort();

            aerodromi = port.dohvatiAerodromeDrzava(korisnik, lozinka, naziv);
        } catch (Exception ex) {
            System.out.println(ex.getMessage());
        }

        return aerodromi;
    }
    
}
