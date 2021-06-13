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
import org.foi.nwtis.jpetanjek.ejb.eb.Airports;

/**
 *
 * @author NWTiS_1
 */
@Stateless
public class AirportsFacade extends AbstractFacade<Airports> implements AirportsFacadeLocal {

    @PersistenceContext(unitName = "NWTiS_Projekt_PU")
    private EntityManager em;

    @Override
    protected EntityManager getEntityManager() {
        return em;
    }

    public AirportsFacade() {
        super(Airports.class);
    }
    
    /**
     * Metoda za dohvaćanje svih aerodroma sa sličnim imenom preko Criteria API
     * @param ime String ime aerodroma koji se traži
     * @return Lista aerodroma sa sličnim imenom
     */
    @Override
    public List<Airports> findAllWithNameCAPI(String ime) {
        System.out.println("FindAllWith");
        CriteriaBuilder cb = em.getCriteriaBuilder();
        CriteriaQuery cq = cb.createQuery(Airports.class);
        Root<Airports> polaznici = cq.from(Airports.class);
        Expression<String> zaIme = polaznici.get("name");
        cq.where(cb.and(cb.like(zaIme, ime)));
        Query q = em.createQuery(cq);
        for (Object object : q.getResultList()) {
            Airports nesto = Airports.class.cast(object);
            System.out.println(nesto.getName());
        }
        return q.getResultList();

    }
    
    
    /**
     * Metoda za dohvaćanje svih aerodroma sa sličnim imenom preko Criteria API
     * @param ime String ime aerodroma koji se traži
     * @return Lista aerodroma sa sličnim imenom
     */
    @Override
    public List<Airports> findAllWithState(String ime) {
        System.out.println("FindAllWith");
        CriteriaBuilder cb = em.getCriteriaBuilder();
        CriteriaQuery cq = cb.createQuery(Airports.class);
        Root<Airports> polaznici = cq.from(Airports.class);
        Expression<String> zaIme = polaznici.get("isoCountry");
        cq.where(cb.and(cb.equal(zaIme, ime)));
        Query q = em.createQuery(cq);
        for (Object object : q.getResultList()) {
            Airports nesto = Airports.class.cast(object);
            System.out.println(nesto.getName());
        }
        return q.getResultList();

    }
    
   
}
