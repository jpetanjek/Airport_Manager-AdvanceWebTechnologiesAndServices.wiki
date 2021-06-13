/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package org.foi.nwtis.jpetanjek.web.dretve;

import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;
import javax.ejb.Singleton;
import javax.ejb.Startup;
import javax.inject.Inject;
import org.foi.nwtis.jpetanjek.ejb.sb.AirplanesFacadeLocal;
import org.foi.nwtis.jpetanjek.ejb.sb.AirportsFacadeLocal;
import org.foi.nwtis.jpetanjek.ejb.sb.MyairportsFacadeLocal;
import org.foi.nwtis.jpetanjek.ejb.sb.MyairportslogFacadeLocal;
import org.foi.nwtis.jpetanjek.konfiguracije.bp.BP_Konfiguracija;

/**
 *
 * @author NWTiS_1
 */
@Startup
@Singleton
public class Pomagac {
    @Inject
    MyairportsFacadeLocal myairportsFacadeLocal;
 
    @Inject
    MyairportslogFacadeLocal myairportslogFacadeLocal;
 
    @Inject
    AirplanesFacadeLocal airplanesFacadeLocal;
    
    @Inject
    AirportsFacadeLocal airportsFacadeLocal;
 
    BP_Konfiguracija konf;
    DretvaPreuzimanja stanje = null;
    
    boolean postConstruct = false;
    boolean konfigurirano = false;
   
    @PostConstruct
    private void pokreni() {
        System.out.println("Post Construct Pomagac");
        postConstruct=true;
        if(postConstruct && konfigurirano){
            stanje = new DretvaPreuzimanja(airportsFacadeLocal, myairportsFacadeLocal, myairportslogFacadeLocal, airplanesFacadeLocal, konf);
            stanje.start();
        }
    }
    
    public void konfiguriraj(BP_Konfiguracija konf){
                System.out.println("Konfigurirano Pomagac");

        this.konf=konf;
        konfigurirano=true;
        if(postConstruct && konfigurirano){
            stanje = new DretvaPreuzimanja(airportsFacadeLocal, myairportsFacadeLocal, myairportslogFacadeLocal, airplanesFacadeLocal, konf);
            stanje.start();
        }
    }
   
    @PreDestroy
    public void zaustaviDretvu() {
        if (stanje != null) {
            stanje.krajPreuzimanja=true;
            stanje.interrupt();
        }
    }
}