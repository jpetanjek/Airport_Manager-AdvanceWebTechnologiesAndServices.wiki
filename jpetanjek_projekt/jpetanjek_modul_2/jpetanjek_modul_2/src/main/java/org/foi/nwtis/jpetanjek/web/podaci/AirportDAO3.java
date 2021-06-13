/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package org.foi.nwtis.jpetanjek.web.podaci;

import java.sql.Connection;
import java.sql.Date;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.foi.nwtis.jpetanjek.konfiguracije.bp.BP_Konfiguracija;
import org.foi.nwtis.rest.podaci.AvionLeti;

/**
 *
 * @author NWTiS_1
 */
public class AirportDAO3 {
    
    /**
     * Metoda koja upisuje avione u Airplanes baze.
     *
     * @param bpk Objekt konfiguracije.
     * @param listaAviona Lista aviona koju treba upisati.
     * @param trenutni_datum_timestamp
     */
    public static void zapisiAirplanes(BP_Konfiguracija bpk, List<AvionLeti> listaAviona, Timestamp trenutni_datum_timestamp) {
        String url = bpk.getServerDatabase() + bpk.getUserDatabase();
        String bpkorisnik = bpk.getUserUsername();
        String bplozinka = bpk.getUserPassword();

        String stored_timestamp = new SimpleDateFormat("yyyy-MM-dd hh:mm:ss").format(trenutni_datum_timestamp);

        for (AvionLeti avionLeti : listaAviona) {
            String upit = "INSERT INTO AIRPLANES "
                    + "(icao24, firstSeen, "
                    + "estDepartureAirport, lastSeen, "
                    + "estArrivalAirport, callsign, "
                    + "estDepartureAirportHorizDistance, estDepartureAirportVertDistance,"
                    + " estArrivalAirportHorizDistance, estArrivalAirportVertDistance,"
                    + " departureAirportCandidatesCount, arrivalAirportCandidatesCount, stored) "
                    + "VALUES ('" + avionLeti.getIcao24() + "', " + avionLeti.getFirstSeen() + ", '"
                    + avionLeti.getEstDepartureAirport() + "', " + avionLeti.getLastSeen() + ", '"
                    + avionLeti.getEstArrivalAirport() + "', '" + avionLeti.getCallsign() + "', "
                    + avionLeti.getEstDepartureAirportHorizDistance() + ", " + avionLeti.getEstDepartureAirportVertDistance() + ", "
                    + avionLeti.getEstArrivalAirportHorizDistance() + ", " + avionLeti.getEstArrivalAirportVertDistance() + ", "
                    + avionLeti.getDepartureAirportCandidatesCount() + ", " + avionLeti.getArrivalAirportCandidatesCount() + ", '" + stored_timestamp + "')";

            try {
                Class.forName(bpk.getDriverDatabase(url));

                Connection con;
                try {
                    //System.out.println(upit);
                    con = DriverManager.getConnection(url, bpkorisnik, bplozinka);
                    Statement s = con.createStatement();
                    int rs = s.executeUpdate(upit);
                    if (rs == 0) {
                        System.err.println("ERROR ??;Nije se moglo zapisati u Airplanes!;");
                    } else {
                        System.out.println("SUCCESS ??;Upisano u Airplanes!;");
                    }
                } catch (SQLException ex) {
                    Logger.getLogger(AirportDAO3.class.getName()).log(Level.SEVERE, null, ex);
                }

            } catch (ClassNotFoundException ex) {
                Logger.getLogger(AirportDAO3.class.getName()).log(Level.SEVERE, null, ex);
            }
        }
    }
    
     /**
     * Metoda koja zapisuje dane podatke u MyAirportsLog.
     *
     * @param bpk Objekt konfiguracije.
     * @param ident String za ICAO aerodroma.
     * @param odVremena Long varijabla za određivanje od kojeg datuma
     * pretražiti, sekunde.
     * @param trenutni_datum_timestamp
     */
    public static void zapisiLog(BP_Konfiguracija bpk, String ident, long odVremena, Timestamp trenutni_datum_timestamp,int broj_letova) {
        Date datum = new Date(odVremena * 1000);
        String datum_string = datum.toString();

        String url = bpk.getServerDatabase() + bpk.getUserDatabase();
        String bpkorisnik = bpk.getUserUsername();
        String bplozinka = bpk.getUserPassword();
        String upit = "INSERT INTO MYAIRPORTSLOG (IDENT, FLIGHTDATE, STORED, BROJLETOVA) VALUES ('" + ident + "', '" + datum_string + "', '" + trenutni_datum_timestamp.toString() + "', " + broj_letova + ")";
        //System.out.println(upit);

        try {
            Class.forName(bpk.getDriverDatabase(url));

            Connection con;
            try {
                con = DriverManager.getConnection(url, bpkorisnik, bplozinka);
                Statement s = con.createStatement();
                int rs = s.executeUpdate(upit);
                if (rs == 0) {
                    System.err.println("ERROR ??;Nije se moglo zapisati u Airplanes!;");
                } else {
                    System.out.println("SUCCESS ??;Upisano u Airplanes!;");
                }
            } catch (SQLException ex) {
                Logger.getLogger(AirportDAO3.class.getName()).log(Level.SEVERE, null, ex);
            }

        } catch (ClassNotFoundException ex) {
            Logger.getLogger(AirportDAO3.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    /**
     * Metoda koja ispituje da li dani podaci postoje u MyAirportsLog.
     *
     * @param bpk Objekt konfiguracije.
     * @param ident String za ICAO aerodroma.
     * @param odVremena Long varijabla za određivanje od kojeg datuma
     * pretražiti, sekunde.
     * @return True ako postoje False ako ne postoje.
     */
    public static Boolean logPostoji(BP_Konfiguracija bpk, String ident, long odVremena) {
        String url = bpk.getServerDatabase() + bpk.getUserDatabase();
        String bpkorisnik = bpk.getUserUsername();
        String bplozinka = bpk.getUserPassword();
        String upit = "SELECT ident, flightdate, stored FROM myairportslog";

        odVremena = odVremena * 1000;

        Date datum = new Date(odVremena);
        String datum_string = datum.toString();

        if (ident != null && !ident.trim().isEmpty()) {
            if (ident.compareTo("*") == 0) {
            } else {
                upit += " WHERE ident = '" + ident + "' AND flightdate = '" + datum_string + "'";
            }
        }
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
                Logger.getLogger(AirportDAO3.class.getName()).log(Level.SEVERE, null, ex);
            }
        } catch (ClassNotFoundException ex) {
            Logger.getLogger(AirportDAO3.class.getName()).log(Level.SEVERE, null, ex);
        }
        return false;
    }
    
    /**
     * Metoda koja vraća sadržaj MYAIRPORTS tablice.
     *
     * @param bpk Objekt konfiguracije.
     * @return Lista MyAiport svih objekata baze.
     */
    public static List<MyAirport> dajSveMyAirports(BP_Konfiguracija bpk) {
        List<MyAirport> aerodromi = new ArrayList<>();
        String url = bpk.getServerDatabase() + bpk.getUserDatabase();
        String bpkorisnik = bpk.getUserUsername();
        String bplozinka = bpk.getUserPassword();
        String upit = "SELECT id, ident, username, stored FROM myairports";

        try {
            Class.forName(bpk.getDriverDatabase(url));

            try (
                    Connection con = DriverManager.getConnection(url, bpkorisnik, bplozinka);
                    Statement s = con.createStatement();
                    ResultSet rs = s.executeQuery(upit)) {

                while (rs.next()) {
                    int id = Integer.parseInt(rs.getString("id"));
                    String ident = rs.getString("ident");
                    String username = rs.getString("username");
                    String stored = rs.getString("stored");

                    MyAirport k = new MyAirport(id, ident, username, stored);
                    aerodromi.add(k);
                }
                return aerodromi;
            } catch (SQLException ex) {
                Logger.getLogger(AirportDAO3.class.getName()).log(Level.SEVERE, null, ex);
            }
        } catch (ClassNotFoundException ex) {
            Logger.getLogger(AirportDAO3.class.getName()).log(Level.SEVERE, null, ex);
        }
        return null;
    }
}
