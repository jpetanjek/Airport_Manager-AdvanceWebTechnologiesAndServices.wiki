/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package org.foi.nwtis.jpetanjek.ejb.sb;

import javax.ejb.Stateless;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import org.foi.nwtis.jpetanjek.ejb.eb.Mqtt;

/**
 *
 * @author NWTiS_1
 */
@Stateless
public class MqttFacade extends AbstractFacade<Mqtt> implements MqttFacadeLocal {

    @PersistenceContext(unitName = "NWTiS_Projekt_PU")
    private EntityManager em;

    @Override
    protected EntityManager getEntityManager() {
        return em;
    }

    public MqttFacade() {
        super(Mqtt.class);
    }
    
}
