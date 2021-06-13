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
import org.foi.nwtis.jpetanjek.ejb.eb.Korisnici;
import org.foi.nwtis.jpetanjek.ejb.eb.Myairports;

/**
 *
 * @author NWTiS_1
 */
@Stateless
public class MyairportsFacade extends AbstractFacade<Myairports> implements MyairportsFacadeLocal {

    @PersistenceContext(unitName = "NWTiS_Projekt_PU")
    private EntityManager em;

    @Override
    protected EntityManager getEntityManager() {
        return em;
    }

    public MyairportsFacade() {
        super(Myairports.class);
    }
    
    /**
     * Metoda za dohvaćanje svih aerodroma sa sličnim imenom preko Criteria API
     * @param ime String ime aerodroma koji se traži
     * @return Lista aerodroma sa sličnim imenom
     */
    @Override
    public List<Myairports> findAllWithName(Korisnici ime) {
        System.out.println("FindAllWith");
        CriteriaBuilder cb = em.getCriteriaBuilder();
        CriteriaQuery cq = cb.createQuery(Myairports.class);
        Root<Myairports> polaznici = cq.from(Myairports.class);
        Expression<String> zaIme = polaznici.get("username");
        cq.where(cb.and(cb.equal(zaIme, ime)));
        Query q = em.createQuery(cq);
        
        return q.getResultList();

    }
    
    /**
     * Metoda za unos novih aerodroma u MyAirports
     * @param ident id aerodroma
     * @param username id korisnika
     * @param trenutni_datum trenutni datum timestamp
     */
    @Override
    public void insert(String username, String ident, String trenutni_datum){
        System.out.println("user "+username + " ident "+ ident + " " + trenutni_datum);
        em.createNativeQuery("INSERT INTO Myairports (ident , username , stored) VALUES (?,?,?)")
                .setParameter(1, ident).setParameter(2, username).setParameter(3, trenutni_datum).executeUpdate();
    }
    
    /**
     * Metoda za dohvaćanje broja aerodroma koji se prate u Myairports
     * @return broj aerodroma koji se prate u Myairports
     */
    @Override
    public int brojAerodroma(){
        return ((Long) em.createQuery("SELECT COUNT(DISTINCT m.ident) FROM Myairports m").getSingleResult()).intValue();
    }
    
    
}
