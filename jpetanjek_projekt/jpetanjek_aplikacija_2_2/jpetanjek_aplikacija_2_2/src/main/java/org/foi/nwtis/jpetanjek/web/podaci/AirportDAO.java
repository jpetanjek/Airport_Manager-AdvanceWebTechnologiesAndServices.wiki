/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package org.foi.nwtis.jpetanjek.web.podaci;

import java.util.List;
import org.foi.nwtis.jpetanjek.ejb.eb.Airports;
import org.foi.nwtis.jpetanjek.ejb.sb.AirportsFacadeLocal;

/**
 *
 * @author NWTiS_1
 */
public class AirportDAO {
    
    AirportsFacadeLocal airportsFacadeLocal;

    public List<Airports> dohvatiAerodromeNaziv(String korisnik, String lozinka, String naziv) {
            return airportsFacadeLocal.findAllWithNameCAPI(naziv);
        }
    
}
