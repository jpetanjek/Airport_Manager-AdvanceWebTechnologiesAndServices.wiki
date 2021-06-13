/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package org.foi.nwtis.jpetanjek.ws.klijent;

import java.util.List;
import org.foi.nwtis.jpetanjek.ws.serveri.Aerodrom;
import org.foi.nwtis.jpetanjek.ws.serveri.AvionLeti;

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
     * Metoda za poziv web servisa - dohvaćanje aerodroma korisnika, odnosno
     * MYAIRPORTS.
     *
     * @param korisnik String korisničkog imena korisnika.
     * @param lozinka String lozinke korisnika.
     * @return Lista aerodroma korisnika.
     */
    public static List<AvionLeti> poletjeliAvioniAerodroma(String korisnik, String lozinka, String icao, long long_od, long long_do){
        List<AvionLeti> aerodromi = null;
        
        try {
            org.foi.nwtis.jpetanjek.ws.serveri.DrugiZadatak_Service service = new org.foi.nwtis.jpetanjek.ws.serveri.DrugiZadatak_Service();
            org.foi.nwtis.jpetanjek.ws.serveri.DrugiZadatak port = service.getDrugiZadatakPort();
            aerodromi = port.poletjeliAvioniAerodrom(korisnik, lozinka, icao, long_od, long_do);
        } catch (Exception ex) {
            System.out.println(ex.getMessage());
        }

        return aerodromi;
    }
    
    /**
     * Metoda za poziv web servisa - dohvaćanje aerodroma korisnika, odnosno
     * MYAIRPORTS.
     *
     * @param korisnik String korisničkog imena korisnika.
     * @param lozinka String lozinke korisnika.
     * @return Lista aerodroma korisnika.
     */
    public static List<AvionLeti> letoviAviona(String korisnik, String lozinka, String icao, long long_od, long long_do){
        List<AvionLeti> aerodromi = null;
        
        try {
            org.foi.nwtis.jpetanjek.ws.serveri.DrugiZadatak_Service service = new org.foi.nwtis.jpetanjek.ws.serveri.DrugiZadatak_Service();
            org.foi.nwtis.jpetanjek.ws.serveri.DrugiZadatak port = service.getDrugiZadatakPort();
            aerodromi = port.letoviAviona(korisnik, lozinka, icao, long_od, long_do);
        } catch (Exception ex) {
            System.out.println(ex.getMessage());
        }

        return aerodromi;
    }
    
    /**
     * Metoda za poziv web servisa - dohvaćanje aerodroma korisnika, odnosno
     * MYAIRPORTS.
     *
     * @param korisnik String korisničkog imena korisnika.
     * @param lozinka String lozinke korisnika.
     * @return Lista aerodroma korisnika.
     */
    public static int udaljenostAerodroma(String korisnik, String lozinka, String icao1, String icao2){
        int aerodromi = 0;
        
        try {
            org.foi.nwtis.jpetanjek.ws.serveri.DrugiZadatak_Service service = new org.foi.nwtis.jpetanjek.ws.serveri.DrugiZadatak_Service();
            org.foi.nwtis.jpetanjek.ws.serveri.DrugiZadatak port = service.getDrugiZadatakPort();
            aerodromi = port.udaljenostAerodroma(korisnik, lozinka, icao1, icao2);
        } catch (Exception ex) {
            System.out.println(ex.getMessage());
        }

        return aerodromi;
    }
    
    /**
     * Metoda za poziv web servisa - dohvaćanje aerodroma korisnika, odnosno
     * MYAIRPORTS.
     *
     * @param korisnik String korisničkog imena korisnika.
     * @param lozinka String lozinke korisnika.
     * @param icao
     * @param long_od
     * @param long_do
     * @return Lista aerodroma korisnika.
     */
    public static List<Aerodrom> aerodromiUBlizini(String korisnik, String lozinka, String icao, int long_od, int long_do){
        List<Aerodrom> aerodromi = null;
        
        try {
            org.foi.nwtis.jpetanjek.ws.serveri.DrugiZadatak_Service service = new org.foi.nwtis.jpetanjek.ws.serveri.DrugiZadatak_Service();
            org.foi.nwtis.jpetanjek.ws.serveri.DrugiZadatak port = service.getDrugiZadatakPort();
            aerodromi = port.aerodromiUBlizini(korisnik, lozinka, icao, long_od, long_do);
        } catch (Exception ex) {
            System.out.println(ex.getMessage());
        }

        return aerodromi;
    }
    
}
