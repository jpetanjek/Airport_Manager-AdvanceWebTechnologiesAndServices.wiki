/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package org.foi.nwtis.jpetanjek.ejb.sb;

import java.util.List;
import javax.ejb.Stateless;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.Query;
import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Expression;
import javax.persistence.criteria.Root;
import org.foi.nwtis.jpetanjek.ejb.eb.Airplanes;
import org.foi.nwtis.jpetanjek.ejb.eb.Airplanes_;
import org.foi.nwtis.jpetanjek.ejb.eb.Airports;

/**
 *
 * @author NWTiS_1
 */
@Stateless
public class AirplanesFacade extends AbstractFacade<Airplanes> implements AirplanesFacadeLocal {

    @PersistenceContext(unitName = "NWTiS_Projekt_PU")
    private EntityManager em;

    @Override
    protected EntityManager getEntityManager() {
        return em;
    }

    public AirplanesFacade() {
        super(Airplanes.class);
    }

    public List<Airplanes> findAllWithestDeparture(Airports icao, long odVremena, long doVremena) {
        System.out.println("FindAllWith");
        CriteriaBuilder cb = em.getCriteriaBuilder();
        CriteriaQuery cq = cb.createQuery(Airplanes.class);
        Root<Airplanes> airplanes = cq.from(Airplanes.class);
        Expression<String> zaIme = airplanes.get("estdepartureairport");
        
        
        cq.where(cb.and(cb.equal(zaIme, icao)),
                cb.and(cb.between(airplanes.get(Airplanes_.firstseen),(int) odVremena ,(int)  doVremena)));
        Query q = em.createQuery(cq);
        
        return q.getResultList();
    }
    
    public List<Airplanes> findLetovi(String icao, long odVremena, long doVremena) {
        System.out.println("FindAllWith");
        CriteriaBuilder cb = em.getCriteriaBuilder();
        CriteriaQuery cq = cb.createQuery(Airplanes.class);
        Root<Airplanes> airplanes = cq.from(Airplanes.class);
        Expression<String> zaIme = airplanes.get("icao24");
        
        
        cq.where(cb.and(cb.equal(zaIme, icao)),
                cb.and(cb.between(airplanes.get(Airplanes_.firstseen),(int) odVremena ,(int)  doVremena)));
        Query q = em.createQuery(cq);
        
        return q.getResultList();
    }
    
    public List<Airplanes> findWithIcao(Airports icao) {
        System.out.println("findWithIcao");
        CriteriaBuilder cb = em.getCriteriaBuilder();
        CriteriaQuery cq = cb.createQuery(Airplanes.class);
        Root<Airplanes> airplanes = cq.from(Airplanes.class);
        Expression<String> zaIme = airplanes.get("estdepartureairport");
        
        
        cq.where(cb.and(cb.equal(zaIme, icao)));
        Query q = em.createQuery(cq);
        
        return q.getResultList();
    }
            

}
