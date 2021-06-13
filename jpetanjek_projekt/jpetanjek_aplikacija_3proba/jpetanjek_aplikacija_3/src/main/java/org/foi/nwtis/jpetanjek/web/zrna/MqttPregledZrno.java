/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package org.foi.nwtis.jpetanjek.web.zrna;

import java.io.IOException;
import javax.inject.Named;
import javax.enterprise.context.SessionScoped;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.PostConstruct;
import javax.enterprise.inject.spi.CDI;
import javax.faces.context.ExternalContext;
import javax.faces.context.FacesContext;
import javax.inject.Inject;
import javax.servlet.ServletContext;
import lombok.Getter;
import lombok.Setter;
import org.foi.nwtis.jpetanjek.ejb.eb.Dnevnik;
import org.foi.nwtis.jpetanjek.ejb.eb.Mqtt;
import org.foi.nwtis.jpetanjek.ejb.sb.DnevnikFacadeLocal;
import org.foi.nwtis.jpetanjek.ejb.sb.KorisniciFacadeLocal;
import org.foi.nwtis.jpetanjek.ejb.sb.MqttFacadeLocal;
import org.foi.nwtis.jpetanjek.web.slusaci.SlusacAplikacije3;

/**
 *
 * @author NWTiS_1
 */
@Named(value = "mqttpregledzrno")
@SessionScoped
public class MqttPregledZrno implements Serializable {

    @Inject
    PrijavaKorisnika prijavaKorisnika;
    
    @Inject
    KorisniciFacadeLocal korisniciFacadeLocal;
    
    @Inject
    MqttFacadeLocal mqttFacadeLocal;
    
    @Inject
    ServletContext sc;

    /**
     * Creates a new instance of StatusGrupe
     */
    public MqttPregledZrno() throws IOException {
        prijavaKorisnika = CDI.current().select(PrijavaKorisnika.class).get();
        if (!prijavaKorisnika.getPrijavljen()) {
            ExternalContext externalContext = FacesContext.getCurrentInstance().getExternalContext();
            externalContext.redirect(externalContext.getRequestContextPath() + "/index.xhtml");
        } else {
            trenutniKorisnik = prijavaKorisnika.getKorisnik();
            trenutnaLozinka = prijavaKorisnika.getLozinka();
            System.out.println(trenutniKorisnik+" "+trenutnaLozinka);
        }
    }

    String trenutniKorisnik;
    String trenutnaLozinka;
    
    @Getter
    @Setter
    List<Mqtt> listaMqtt = new ArrayList<>();
    
    @Getter
    @Setter
    int stranicenje = 5;
    
    @PostConstruct
    public void DohvatiPodatke(){
        stranicenje = Integer.parseInt(SlusacAplikacije3.bpk.getKonfig().dajPostavku("app3.stranicenje"));
        System.out.println(stranicenje);
        listaMqtt = mqttFacadeLocal.findAll();
    }
    
    public void obrisiSve(){
        for (Mqtt mqtt : listaMqtt) {
            mqttFacadeLocal.remove(mqtt);
        }
                listaMqtt = mqttFacadeLocal.findAll();
    }
    
}
