/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package org.foi.nwtis.jpetanjek.klijenti;


import org.foi.nwtis.dkermek.ws.serveri.Avion;
import org.foi.nwtis.dkermek.ws.serveri.StatusKorisnika;

/**
 *
 * @author NWTiS_1
 */
public class AerodromiWS_Klijent {
    
    
    public static boolean aktivirajAerodromGrupe(java.lang.String korisnickoIme, java.lang.String korisnickaLozinka, java.lang.String idAerodrom) {
        org.foi.nwtis.dkermek.ws.serveri.AerodromiWS_Service service = new org.foi.nwtis.dkermek.ws.serveri.AerodromiWS_Service();
        org.foi.nwtis.dkermek.ws.serveri.AerodromiWS port = service.getAerodromiWSPort();
        return port.aktivirajAerodromGrupe(korisnickoIme, korisnickaLozinka, idAerodrom);
    }

    public static Boolean autenticirajGrupu(java.lang.String korisnickoIme, java.lang.String korisnickaLozinka) {
        org.foi.nwtis.dkermek.ws.serveri.AerodromiWS_Service service = new org.foi.nwtis.dkermek.ws.serveri.AerodromiWS_Service();
        org.foi.nwtis.dkermek.ws.serveri.AerodromiWS port = service.getAerodromiWSPort();
        return port.autenticirajGrupu(korisnickoIme, korisnickaLozinka);
    }

    public static Boolean deregistrirajGrupu(java.lang.String korisnickoIme, java.lang.String korisnickaLozinka) {
        org.foi.nwtis.dkermek.ws.serveri.AerodromiWS_Service service = new org.foi.nwtis.dkermek.ws.serveri.AerodromiWS_Service();
        org.foi.nwtis.dkermek.ws.serveri.AerodromiWS port = service.getAerodromiWSPort();
        return port.deregistrirajGrupu(korisnickoIme, korisnickaLozinka);
    }

    public static Boolean registrirajGrupu(java.lang.String korisnickoIme, java.lang.String korisnickaLozinka) {
        org.foi.nwtis.dkermek.ws.serveri.AerodromiWS_Service service = new org.foi.nwtis.dkermek.ws.serveri.AerodromiWS_Service();
        org.foi.nwtis.dkermek.ws.serveri.AerodromiWS port = service.getAerodromiWSPort();
        return port.registrirajGrupu(korisnickoIme, korisnickaLozinka);
    }

    public static Boolean aktivirajGrupu(java.lang.String korisnickoIme, java.lang.String korisnickaLozinka) {
        org.foi.nwtis.dkermek.ws.serveri.AerodromiWS_Service service = new org.foi.nwtis.dkermek.ws.serveri.AerodromiWS_Service();
        org.foi.nwtis.dkermek.ws.serveri.AerodromiWS port = service.getAerodromiWSPort();
        return port.aktivirajGrupu(korisnickoIme, korisnickaLozinka);
    }

    public static StatusKorisnika dajStatusGrupe(java.lang.String korisnickoIme, java.lang.String korisnickaLozinka) {
        org.foi.nwtis.dkermek.ws.serveri.AerodromiWS_Service service = new org.foi.nwtis.dkermek.ws.serveri.AerodromiWS_Service();
        org.foi.nwtis.dkermek.ws.serveri.AerodromiWS port = service.getAerodromiWSPort();
        return port.dajStatusGrupe(korisnickoIme, korisnickaLozinka);
    }

    public static Boolean blokirajGrupu(java.lang.String korisnickoIme, java.lang.String korisnickaLozinka) {
        org.foi.nwtis.dkermek.ws.serveri.AerodromiWS_Service service = new org.foi.nwtis.dkermek.ws.serveri.AerodromiWS_Service();
        org.foi.nwtis.dkermek.ws.serveri.AerodromiWS port = service.getAerodromiWSPort();
        return port.blokirajGrupu(korisnickoIme, korisnickaLozinka);
    }

    public static Boolean dodajAerodromGrupi(java.lang.String korisnickoIme, java.lang.String korisnickaLozinka, org.foi.nwtis.dkermek.ws.serveri.Aerodrom aerodrom) {
        org.foi.nwtis.dkermek.ws.serveri.AerodromiWS_Service service = new org.foi.nwtis.dkermek.ws.serveri.AerodromiWS_Service();
        org.foi.nwtis.dkermek.ws.serveri.AerodromiWS port = service.getAerodromiWSPort();
        return port.dodajAerodromGrupi(korisnickoIme, korisnickaLozinka, aerodrom);
    }

    public static java.util.List<org.foi.nwtis.dkermek.ws.serveri.Aerodrom> dajSveAerodromeGrupe(java.lang.String korisnickoIme, java.lang.String korisnickaLozinka) {
        org.foi.nwtis.dkermek.ws.serveri.AerodromiWS_Service service = new org.foi.nwtis.dkermek.ws.serveri.AerodromiWS_Service();
        org.foi.nwtis.dkermek.ws.serveri.AerodromiWS port = service.getAerodromiWSPort();
        return port.dajSveAerodromeGrupe(korisnickoIme, korisnickaLozinka);
    }

    public static boolean obrisiSveAerodromeGrupe(java.lang.String korisnickoIme, java.lang.String korisnickaLozinka) {
        org.foi.nwtis.dkermek.ws.serveri.AerodromiWS_Service service = new org.foi.nwtis.dkermek.ws.serveri.AerodromiWS_Service();
        org.foi.nwtis.dkermek.ws.serveri.AerodromiWS port = service.getAerodromiWSPort();
        return port.obrisiSveAerodromeGrupe(korisnickoIme, korisnickaLozinka);
    }

    public static boolean dodajAerodromIcaoGrupi(java.lang.String korisnickoIme, java.lang.String korisnickaLozinka, java.lang.String  avionNovi) {
        org.foi.nwtis.dkermek.ws.serveri.AerodromiWS_Service service = new org.foi.nwtis.dkermek.ws.serveri.AerodromiWS_Service();
        org.foi.nwtis.dkermek.ws.serveri.AerodromiWS port = service.getAerodromiWSPort();
        return port.dodajAerodromIcaoGrupi(korisnickoIme, korisnickaLozinka, avionNovi);
    }

}
