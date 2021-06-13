/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package org.foi.nwtis.jpetanjek.ws.serveri;

import java.util.Date;
import java.util.ArrayList;
import java.util.List;
import javax.ejb.EJB;
import javax.inject.Inject;
import javax.jws.WebService;
import javax.jws.WebMethod;
import javax.jws.WebParam;
import org.foi.nwtis.jpetanjek.ejb.eb.Airplanes;
import org.foi.nwtis.jpetanjek.ejb.eb.Airports;
import org.foi.nwtis.jpetanjek.ejb.eb.Dnevnik;
import org.foi.nwtis.jpetanjek.ejb.eb.Myairports;
import org.foi.nwtis.jpetanjek.ejb.sb.AirplanesFacadeLocal;
import org.foi.nwtis.jpetanjek.ejb.sb.AirportsFacadeLocal;
import org.foi.nwtis.jpetanjek.ejb.sb.DnevnikFacadeLocal;
import org.foi.nwtis.jpetanjek.ejb.sb.KorisniciFacadeLocal;
import org.foi.nwtis.jpetanjek.ejb.sb.MyairportsFacadeLocal;
import org.foi.nwtis.jpetanjek.web.podaci.Koordinata;
import org.foi.nwtis.podaci.Aerodrom;
import org.foi.nwtis.rest.podaci.AvionLeti;
import org.foi.nwtis.rest.podaci.Lokacija;

/**
 *
 * @author NWTiS_1
 */
@WebService(serviceName = "DrugiZadatak")
public class DrugiZadatak {

    @Inject
    AirportsFacadeLocal airportsFacadeLocal;

    @Inject
    MyairportsFacadeLocal myairportsFacadeLocal;

    @Inject
    KorisniciFacadeLocal korisniciFacadeLocal;

    @Inject
    AirplanesFacadeLocal airplanesFacadeLocal;

    @Inject
    DnevnikFacadeLocal dnevnikFacadeLocal;

    /**
     * Operacija web servisa za dohvaćanje aerodroma sa sličnim nazivom.
     *
     * @param korisnik String korisničkog imena korisnika.
     * @param lozinka String lozinke korisnika.
     * @param naziv String naziva aerodroma.
     * @return Lista aerodroma sličnog naziva.
     */
    @WebMethod(operationName = "dohvatiAerodromeNaziv")
    public List<Aerodrom> dohvatiAerodromeNaziv(@WebParam(name = "korisnik") String korisnik, @WebParam(name = "lozinka") String lozinka, @WebParam(name = "naziv") String naziv) {
        if (autentifikacijaKorisnika(korisnik, lozinka)) {

            long startTime = System.currentTimeMillis();

            System.out.println("WS FAWN");
            //PREBACITI U AERODROM
            List<Airports> returnme = airportsFacadeLocal.findAllWithNameCAPI("%" + naziv + "%");
            System.out.println(airportsFacadeLocal.count());
            for (Airports airports : returnme) {
                System.out.println(airports.getName());
            }
            if (returnme.isEmpty()) {
                return new ArrayList();
            } else {
                long endTime = System.currentTimeMillis();
                upisiUDnevnik(korisnik, naziv, (double) (endTime - startTime));

                return aerodromPaerse(returnme);
            }
        } else {
            return new ArrayList();
        }
    }

    /**
     * Operacija web servisa za dohvaćanje aerodroma prema državi.
     *
     * @param korisnik String korisničkog imena korisnika.
     * @param lozinka String lozinke korisnika.
     * @param naziv String kratice države
     * @return Lista aerodroma iz dane države.
     */
    @WebMethod(operationName = "dohvatiAerodromeDrzava")
    public List<Aerodrom> dohvatiAerodromeDrzava(@WebParam(name = "korisnik") String korisnik, @WebParam(name = "lozinka") String lozinka, @WebParam(name = "naziv") String naziv) {
        List<Airports> returnme = airportsFacadeLocal.findAllWithState(naziv);
        if (autentifikacijaKorisnika(korisnik, lozinka)) {
            long startTime = System.currentTimeMillis();

            if (returnme.isEmpty()) {
                return new ArrayList();
            } else {
                long endTime = System.currentTimeMillis();
                upisiUDnevnik(korisnik, naziv, (double) (endTime - startTime));

                return aerodromPaerse(returnme);
            }
        } else {
            return new ArrayList();
        }
    }

    /**
     * Operacija web servisa za dohvaćanje aerodroma korisnika, odnosno
     * MYAIRPORTS.
     *
     * @param korisnik String korisničkog imena korisnika.
     * @param lozinka String lozinke korisnika.
     * @return Lista aerodroma korisnika.
     */
    @WebMethod(operationName = "mojiAerodromi")
    public List<Aerodrom> mojiAerodromi(@WebParam(name = "korisnik") String korisnik, @WebParam(name = "lozinka") String lozinka) {
        if (autentifikacijaKorisnika(korisnik, lozinka)) {
            long startTime = System.currentTimeMillis();

            List<Myairports> returnme = myairportsFacadeLocal.findAllWithName(korisniciFacadeLocal.find(korisnik));

            if (returnme.isEmpty()) {
                return new ArrayList();
            } else {
                long endTime = System.currentTimeMillis();
                upisiUDnevnik(korisnik, "mojiAerodromi", (double) (endTime - startTime));

                return myAirportsPaerse(returnme);
            }
        } else {
            return new ArrayList();
        }

    }

    /**
     * Operacija web servisa za dohvaćanje Aviona koji su poletjeli sa određenog
     * aerodroma.
     *
     * @param korisnik String korisničkog imena korisnika.
     * @param lozinka String lozinke korisnika.
     * @param icao String oznake aerodroma.
     * @param odVremena Long varijabla za određivanje od kojeg datuma
     * pretražiti, sekunde.
     * @param doVremena Long varijabla za određivanje do kojeg datuma
     * pretražiti, sekunde.
     * @return Lista aviona koji su poletjeli sa određenog aerodroma.
     */
    @WebMethod(operationName = "poletjeliAvioniAerodrom")
    public List<AvionLeti> poletjeliAvioniAerodrom(@WebParam(name = "korisnik") String korisnik, @WebParam(name = "lozinka") String lozinka, @WebParam(name = "icao") String icao, @WebParam(name = "od") long odVremena, @WebParam(name = "do") long doVremena) {
        //AvionLeti
        if (autentifikacijaKorisnika(korisnik, lozinka)) {
            long startTime = System.currentTimeMillis();

            List<Airplanes> returnme = airplanesFacadeLocal.findAllWithestDeparture(airportsFacadeLocal.find(icao), odVremena, doVremena);
            //AirportDAO.poletjeliAvioniAerodrom(korisnik, lozinka, icao, odVremena, doVremena);

            long endTime = System.currentTimeMillis();
            upisiUDnevnik(korisnik, icao + " " + odVremena + " " + doVremena, (double) (endTime - startTime));

            return avionLetiParse(returnme);
        } else {
            return new ArrayList();
        }
    }

    @WebMethod(operationName = "LetoviAviona")
    public List<AvionLeti> LetoviAviona(@WebParam(name = "korisnik") String korisnik, @WebParam(name = "lozinka") String lozinka, @WebParam(name = "icao24") String icao24, @WebParam(name = "od") long odVremena, @WebParam(name = "do") long doVremena) {
        //AvionLeti
        if (autentifikacijaKorisnika(korisnik, lozinka)) {
            long startTime = System.currentTimeMillis();

            List<Airplanes> returnme = airplanesFacadeLocal.findLetovi(icao24, odVremena, doVremena);
            //AirportDAO.poletjeliAvioniAerodrom(korisnik, lozinka, icao, odVremena, doVremena);
            long endTime = System.currentTimeMillis();
            upisiUDnevnik(korisnik, icao24 + " " + odVremena + " " + doVremena, (double) (endTime - startTime));

            return avionLetiParse(returnme);
        } else {
            return new ArrayList();
        }
    }

    @WebMethod(operationName = "UdaljenostAerodroma")
    public Integer UdaljenostAerodroma(@WebParam(name = "korisnik") String korisnik, @WebParam(name = "lozinka") String lozinka, @WebParam(name = "icao1") String icao1, @WebParam(name = "icao2") String icao2) {
        //AvionLeti
        if (autentifikacijaKorisnika(korisnik, lozinka)) {
            long startTime = System.currentTimeMillis();

            Airports a1 = airportsFacadeLocal.find(icao1);
            Airports a2 = airportsFacadeLocal.find(icao2);

            //u bazi je longitude(duzina) pa latitude(sirina) a lokacija je obrnuto
            String[] koordinate = a1.getCoordinates().split(",");

            Koordinata polaziste = new Koordinata();
            polaziste.geoDuzina = Double.parseDouble(koordinate[0]);
            polaziste.geoSirina = Double.parseDouble(koordinate[1]);

            System.out.println(polaziste.geoDuzina + " " + polaziste.geoSirina);

            koordinate = a2.getCoordinates().split(",");
            Koordinata odrediste = new Koordinata();
            odrediste.geoDuzina = Double.parseDouble(koordinate[0]);
            odrediste.geoSirina = Double.parseDouble(koordinate[1]);

            System.out.println(odrediste.geoDuzina + " " + odrediste.geoSirina);

            long endTime = System.currentTimeMillis();
            upisiUDnevnik(korisnik, icao1 + " " + icao2, (double) (endTime - startTime));

            return (int) udaljenost(polaziste.geoSirina, polaziste.geoDuzina, odrediste.geoSirina, odrediste.geoDuzina);

        } else {
            return 0;
        }
    }

    //https://stackoverflow.com/questions/27928/calculate-distance-between-two-latitude-longitude-points-haversine-formula
    private double udaljenost(double lat1, double lon1, double lat2, double lon2) {
        double R = 6371; // Radius of the earth in km
        double dLat = deg2rad(lat2 - lat1);  // deg2rad below
        double dLon = deg2rad(lon2 - lon1);
        double a
                = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(deg2rad(lat1)) * Math.cos(deg2rad(lat2))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        double d = R * c; // Distance in km
        return d;
    }

    private double deg2rad(double deg) {
        return deg * (Math.PI / 180);
    }

    @WebMethod(operationName = "AerodromiUBlizini")
    public List<Aerodrom> AerodromiUBlizini(@WebParam(name = "korisnik") String korisnik, @WebParam(name = "lozinka") String lozinka, @WebParam(name = "icao1") String icao1, @WebParam(name = "paramOd") int paramOd, @WebParam(name = "paramDo") int paramDo) {
        if (autentifikacijaKorisnika(korisnik, lozinka)) {
            long startTime = System.currentTimeMillis();

            Airports pronaden = airportsFacadeLocal.find(icao1);
            List<Myairports> myairportses = korisniciFacadeLocal.find(korisnik).getMyairportsList();

            List<Airports> returnme = new ArrayList();

            String[] koordinate = pronaden.getCoordinates().split(",");

            Koordinata polaziste = new Koordinata();
            polaziste.geoDuzina = Double.parseDouble(koordinate[0]);
            polaziste.geoSirina = Double.parseDouble(koordinate[1]);

            for (Myairports myairportse : myairportses) {

                koordinate = myairportse.getIdent().getCoordinates().split(",");
                Koordinata odrediste = new Koordinata();
                odrediste.geoDuzina = Double.parseDouble(koordinate[0]);
                odrediste.geoSirina = Double.parseDouble(koordinate[1]);

                if (udaljenost(polaziste.geoSirina, polaziste.geoDuzina, odrediste.geoSirina, odrediste.geoDuzina) > paramOd && udaljenost(polaziste.geoSirina, polaziste.geoDuzina, odrediste.geoSirina, odrediste.geoDuzina) < paramDo) {
                    returnme.add(myairportse.getIdent());
                }
            }

            long endTime = System.currentTimeMillis();
            upisiUDnevnik(korisnik, icao1 + " " + paramOd + " " + paramDo, (double) (endTime - startTime));

            return aerodromPaerse(returnme);

        } else {
            return new ArrayList();
        }
    }

    private Boolean autentifikacijaKorisnika(String korisnik, String lozinka) {
        if (korisniciFacadeLocal.find(korisnik) != null) {
            return true;
        }
        return false;
    }

    private List<Aerodrom> aerodromPaerse(List<Airports> unos) {
        List<Aerodrom> returnme = new ArrayList<>();
        for (Airports uno : unos) {
            Aerodrom novi = new Aerodrom();
            novi.setDrzava(uno.getIsoCountry());
            novi.setIcao(uno.getIdent());

            String[] koordinate = uno.getCoordinates().split(",");
            novi.setLokacija(new Lokacija(koordinate[1], koordinate[0]));

            novi.setNaziv(uno.getName());
            returnme.add(novi);
        }
        return returnme;
    }

    private List<Aerodrom> myAirportsPaerse(List<Myairports> unos) {
        List<Aerodrom> returnme = new ArrayList<>();
        for (Myairports uno : unos) {
            Aerodrom novi = new Aerodrom();
            novi.setDrzava(uno.getIdent().getIsoCountry());
            novi.setIcao(uno.getIdent().getIdent());

            String[] koordinate = uno.getIdent().getCoordinates().split(",");
            novi.setLokacija(new Lokacija(koordinate[1], koordinate[0]));

            novi.setNaziv(uno.getIdent().getName());
            returnme.add(novi);
        }
        return returnme;
    }

    private List<AvionLeti> avionLetiParse(List<Airplanes> unos) {
        List<AvionLeti> returnme = new ArrayList<>();
        for (Airplanes uno : unos) {

            String icao24 = uno.getIcao24();
            int firstSeen = uno.getFirstseen();
            String estDepartureAirport = uno.getEstdepartureairport().getIdent();
            int lastSeen = uno.getLastseen();
            String estArrivalAirport = uno.getEstarrivalairport();
            String callsign = uno.getCallsign();
            int estDepartureAirportHorizDistance = uno.getEstdepartureairporthorizdistance();
            int estDepartureAirportVertDistance = uno.getEstdepartureairportvertdistance();
            int estArrivalAirportHorizDistance = uno.getEstarrivalairporthorizdistance();
            int estArrivalAirportVertDistance = uno.getEstarrivalairportvertdistance();
            int departureAirportCandidatesCount = uno.getDepartureairportcandidatescount();
            int arrivalAirportCandidatesCount = uno.getArrivalairportcandidatescount();

            returnme.add(new AvionLeti(icao24, firstSeen, estDepartureAirport, lastSeen, estArrivalAirport, callsign, estDepartureAirportHorizDistance, estDepartureAirportVertDistance, estArrivalAirportHorizDistance, estArrivalAirportVertDistance, departureAirportCandidatesCount, arrivalAirportCandidatesCount));
        }
        return returnme;
    }

    private void upisiUDnevnik(String korisnik, String sadrzaj, double vrijemeObrade) {
        Dnevnik dnevnik = new Dnevnik(korisnik, new Date());
        dnevnik.setSadrzaj(sadrzaj);
        dnevnik.setPrimatelj("jpetanjek_aplikacija_2");
        dnevnik.setPosiljatelj(korisnik);
        dnevnik.setVrijemeobrade(vrijemeObrade);
        dnevnikFacadeLocal.create(dnevnik);
    }
}
