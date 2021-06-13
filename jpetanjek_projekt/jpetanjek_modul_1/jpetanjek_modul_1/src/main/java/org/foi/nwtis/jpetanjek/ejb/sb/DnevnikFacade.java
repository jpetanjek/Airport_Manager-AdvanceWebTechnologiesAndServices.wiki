/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package org.foi.nwtis.jpetanjek.ejb.sb;

import java.util.ArrayList;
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
import org.foi.nwtis.jpetanjek.ejb.eb.Dnevnik;
import org.foi.nwtis.jpetanjek.ejb.eb.Korisnici;

/**
 *
 * @author NWTiS_1
 */
@Stateless
public class DnevnikFacade extends AbstractFacade<Dnevnik> implements DnevnikFacadeLocal {

    @PersistenceContext(unitName = "NWTiS_Projekt_PU")
    private EntityManager em;

    @Override
    protected EntityManager getEntityManager() {
        return em;
    }

    public DnevnikFacade() {
        super(Dnevnik.class);
    }
    
    public List<Dnevnik> findAllFromKorisnici(Korisnici korisnik){
        
        System.out.println("findWithIcao");
        CriteriaBuilder cb = em.getCriteriaBuilder();
        CriteriaQuery cq = cb.createQuery(Dnevnik.class);
        Root<Dnevnik> airplanes = cq.from(Dnevnik.class);
        Expression<String> zaIme = airplanes.get("korisnici");
        
        
        cq.where(cb.and(cb.equal(zaIme, korisnik)));
        Query q = em.createQuery(cq);
        
        return q.getResultList();
        
    }
    
}
