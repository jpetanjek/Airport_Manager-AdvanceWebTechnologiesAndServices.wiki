/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package org.foi.nwtis.jpetanjek.ejb.sb;

import java.util.List;
import javax.ejb.Local;
import org.foi.nwtis.jpetanjek.ejb.eb.Airplanes;
import org.foi.nwtis.jpetanjek.ejb.eb.Airports;

/**
 *
 * @author NWTiS_1
 */
@Local
public interface AirplanesFacadeLocal {

    void create(Airplanes airplanes);

    void edit(Airplanes airplanes);

    void remove(Airplanes airplanes);

    Airplanes find(Object id);

    List<Airplanes> findAll();

    List<Airplanes> findAllWithestDeparture(Airports icao, long odVremena, long doVremena);

    List<Airplanes> findLetovi(String icao, long odVremena, long doVremena);

    List<Airplanes> findRange(int[] range);
    
    List<Airplanes> findWithIcao(Airports icao);

    int count();

}
