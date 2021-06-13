/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package org.foi.nwtis.jpetanjek.web.dretve;

import java.util.Date;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import javax.ejb.*;
import javax.inject.Inject;
import org.foi.nwtis.jpetanjek.ejb.eb.Dnevnik;
import static org.foi.nwtis.jpetanjek.ejb.mdb.Endpoint.send;
import org.foi.nwtis.jpetanjek.ejb.sb.DnevnikFacadeLocal;
import org.foi.nwtis.jpetanjek.ejb.sb.MyairportsFacadeLocal;
import org.foi.nwtis.jpetanjek.konfiguracije.bp.BP_Konfiguracija;

@Startup
@Singleton
public class ProgrammaticScheduler2 {

    BP_Konfiguracija konf;

    boolean konstruirano = false;
    boolean konfigurirano = false;

    @Inject
    DnevnikFacadeLocal dnevnikFacadeLocal;
    
    @Inject
    MyairportsFacadeLocal myairportsFacadeLocal;

    @Resource
    TimerService timerService;

    int nekiBroj = 1000;

    @PostConstruct
    public void initialize() {
        konstruirano=true;
        if (konstruirano && konfigurirano) {
            timerService.createTimer(0, nekiBroj, "Every four second timer with no delay");
        }
    }

    public void konfigurator(BP_Konfiguracija konf) {
        this.konf = konf;
        konfigurirano=true;
        nekiBroj = Integer.parseInt(konf.getKonfig().dajPostavku("zadatak.tri"));

        if (konstruirano && konfigurirano) {
            timerService.createTimer(0, nekiBroj, "Every four second timer with no delay");
        }
    }

    @Timeout
    public void programmaticTimeout(Timer timer) {
        /**
        Dnevnik dnevnik = new Dnevnik("pero", new Date());
        dnevnik.setSadrzaj("TEST TIMEOUT");
        dnevnik.setPrimatelj("jpetanjek_aplikacija_2");
        dnevnik.setPosiljatelj("pero");
        dnevnik.setVrijemeobrade(180);
        dnevnikFacadeLocal.create(dnevnik);
        * */
        int brojAero = myairportsFacadeLocal.brojAerodroma();
        String returnme =  brojAero + " "+ new Date();
        send(returnme);
    }
}
