/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package org.foi.nwtis.jpetanjek.web.podaci;

import java.sql.Date;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.List;
import javax.ejb.EJB;
import javax.inject.Inject;
import org.foi.nwtis.jpetanjek.ejb.eb.Airplanes;
import org.foi.nwtis.jpetanjek.ejb.eb.Airports;
import org.foi.nwtis.jpetanjek.ejb.eb.Myairportslog;
import org.foi.nwtis.jpetanjek.ejb.eb.MyairportslogPK;
import org.foi.nwtis.jpetanjek.ejb.sb.AirplanesFacadeLocal;
import org.foi.nwtis.jpetanjek.ejb.sb.AirportsFacadeLocal;
import org.foi.nwtis.jpetanjek.ejb.sb.MyairportslogFacadeLocal;
import org.foi.nwtis.rest.podaci.AvionLeti;

/**
 *
 * @author NWTiS_1
 */
public class AirportDAO2 {

    //@EJB
    //AirplanesFacadeLocal airplanesFacadeLocal;

    //@EJB
    //MyairportslogFacadeLocal myairportslogFacade;

    //@Inject
    //AirportsFacadeLocal airportsFacadeLocal;

    /**
     * Metoda koja upisuje avione u Airplanes baze.
     *
     * @param bpk Objekt konfiguracije.
     * @param listaAviona Lista aviona koju treba upisati.
     * @param trenutni_datum_timestamp
     * @throws java.lang.Exception
     */
    public void zapisiAirplanes(List<AvionLeti> listaAviona, Timestamp trenutni_datum_timestamp, AirportsFacadeLocal airportsFacadeLocal, AirplanesFacadeLocal airplanesFacadeLocal) throws Exception {

        String stored_timestamp = new SimpleDateFormat("yyyy-MM-dd hh:mm:ss").format(trenutni_datum_timestamp);

        for (AvionLeti avionLeti : listaAviona) {
            Airplanes privremeni = new Airplanes();
            privremeni.setArrivalairportcandidatescount(avionLeti.getArrivalAirportCandidatesCount());
            privremeni.setCallsign(avionLeti.getCallsign());
            privremeni.setDepartureairportcandidatescount(avionLeti.getDepartureAirportCandidatesCount());
            privremeni.setEstarrivalairport("nesto");
            privremeni.setEstarrivalairporthorizdistance(avionLeti.getEstArrivalAirportHorizDistance());
            privremeni.setEstarrivalairportvertdistance(avionLeti.getEstArrivalAirportVertDistance());

            //System.out.println("GRESKA: " + avionLeti.getEstDepartureAirport());
            //System.out.println("GRESKA3: " + airportsFacadeLocal);
            //System.out.println("GRESKA2: " + airportsFacadeLocal.find(avionLeti.getEstDepartureAirport()));

            privremeni.setEstdepartureairport(airportsFacadeLocal.find(avionLeti.getEstDepartureAirport()));
            

            privremeni.setEstdepartureairporthorizdistance(avionLeti.getEstDepartureAirportHorizDistance());
            privremeni.setEstdepartureairportvertdistance(avionLeti.getEstDepartureAirportVertDistance());
            privremeni.setFirstseen(avionLeti.getFirstSeen());
            privremeni.setIcao24(avionLeti.getIcao24());
            privremeni.setLastseen(avionLeti.getLastSeen());
            privremeni.setStored(trenutni_datum_timestamp);
            try{
                airplanesFacadeLocal.create(privremeni);
            }catch(Exception ex){
                throw new Exception(ex);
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
    public void zapisiLog(Airports ident, long odVremena, Timestamp trenutni_datum_timestamp, int brojletova,MyairportslogFacadeLocal myairportslogFacade) {
        Date datum = new Date(odVremena * 1000);
        //String datum_string = datum.toString();

        Myairportslog myairportslog = new Myairportslog();

        MyairportslogPK myairportslogPK = new MyairportslogPK();

        myairportslogPK.setFlightdate(datum);
        myairportslogPK.setIdent(ident.getIdent());

        myairportslog.setAirports(ident);
        myairportslog.setBrojletova(brojletova);
        myairportslog.setMyairportslogPK(myairportslogPK);
        myairportslog.setStored(trenutni_datum_timestamp);

        myairportslogFacade.create(myairportslog);
    }

}
