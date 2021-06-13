/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package org.foi.nwtis.jpetanjek.dretve;

import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;
import javax.ejb.Singleton;
import javax.ejb.Startup;
import javax.inject.Inject;
import org.foi.nwtis.jpetanjek.ejb.sb.MqttFacadeLocal;
import org.foi.nwtis.jpetanjek.konfiguracije.bp.BP_Konfiguracija;

/**
 *
 * @author NWTiS_1
 */
@Startup
@Singleton(name = "Pomagac333")
public class Pomagac3 {

    @Inject
    MqttFacadeLocal mqttFacadeLocal;

    BP_Konfiguracija konf;
    MQTTPoruke stanje = null;

    boolean postConstruct = false;
    boolean konfigurirano = false;

    @PostConstruct
    private void pokreni() {
        System.out.println("Post Construct Pomagac");
        postConstruct = true;
        if (postConstruct && konfigurirano) {
            System.out.println("Fasada: " + mqttFacadeLocal);
            stanje = new MQTTPoruke(konf, mqttFacadeLocal);
            stanje.start();
        }
    }

    public void konfiguriraj(BP_Konfiguracija konf) {
        System.out.println("Konfigurirano Pomagac");

        this.konf = konf;
        konfigurirano = true;
        if (postConstruct && konfigurirano) {
            System.out.println("Fasada: " + mqttFacadeLocal);
            stanje = new MQTTPoruke(konf, mqttFacadeLocal);
            stanje.start();
        }
    }

    @PreDestroy
    public void zaustaviDretvu() {
        if (stanje != null) {
            stanje.interrupt();
        }
    }
}
