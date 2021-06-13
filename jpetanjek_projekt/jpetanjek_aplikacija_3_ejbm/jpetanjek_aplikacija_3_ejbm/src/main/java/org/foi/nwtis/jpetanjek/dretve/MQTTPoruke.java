/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package org.foi.nwtis.jpetanjek.dretve;

import com.google.gson.Gson;
import java.io.StringReader;
import java.net.URISyntaxException;
import java.sql.Timestamp;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.ejb.EJB;
import javax.enterprise.inject.spi.CDI;
import javax.inject.Inject;
import javax.json.Json;
import javax.json.JsonObject;
import javax.json.JsonReader;
import org.foi.nwtis.jpetanjek.ejb.eb.Mqtt;
import org.foi.nwtis.jpetanjek.ejb.sb.MqttFacadeLocal;
import org.foi.nwtis.jpetanjek.konfiguracije.Konfiguracija;
import org.foi.nwtis.jpetanjek.konfiguracije.bp.BP_Konfiguracija;
import org.fusesource.hawtbuf.Buffer;
import org.fusesource.hawtbuf.UTF8Buffer;
import org.fusesource.mqtt.client.Callback;
import org.fusesource.mqtt.client.CallbackConnection;
import org.fusesource.mqtt.client.Listener;
import org.fusesource.mqtt.client.MQTT;
import org.fusesource.mqtt.client.QoS;
import org.fusesource.mqtt.client.Topic;

/**
 *
 * @author NWTiS_1
 */
public class MQTTPoruke extends Thread{
    
    private String user;
    private String password;
    private String host;
    private int port;
    private String destination;
    private BP_Konfiguracija konf;
    private MQTT mqtt;
    private CallbackConnection connection;
    private boolean kraj = false;
    private Listener glavniSlusac;
    private Callback<Void> konektor;
    private String vrijeme;
    private DateFormat dateFormat;
    private Gson gson;
    
    MqttFacadeLocal mqttFacadeLocal;
    
    public MQTTPoruke(BP_Konfiguracija bpk, MqttFacadeLocal mqttFacadeLocal ) {
        this.konf = bpk;
        this.mqttFacadeLocal=mqttFacadeLocal;
        konf.getKonfig().dajPostavku("OpenSkyNetwork.korisnik");
        
        user = konf.getKonfig().dajPostavku("user.subversionname");
        password = konf.getKonfig().dajPostavku("user.subversionlozinka");
        host = konf.getKonfig().dajPostavku("mqtt.host");
        port = Integer.parseInt(konf.getKonfig().dajPostavku("mqtt.port"));
        destination = konf.getKonfig().dajPostavku("mqtt.destination");
        
        System.out.println("port" + port);
        
        dateFormat = new SimpleDateFormat("dd.MM.yyyy HH:mm:ss.SSS");
        gson = new Gson();
    }
     
     @Override
    public void run() {
        System.out.println("MQTT dretva radim!");
        connection = mqtt.callbackConnection();
        glavniSlusac = new org.fusesource.mqtt.client.Listener() {
            long count = 0;
            ArrayList<String> poruke = new ArrayList<>();
            Timestamp pocetak = new Timestamp(System.currentTimeMillis());

            @Override
            public void onConnected() {
                System.out.println("Otvorena veza na MQTT");
            }

            @Override
            public void onDisconnected() {
                System.out.println("Prekinuta veza na MQTT");
            }

            @Override
            public void onFailure(Throwable value) {
                System.out.println("Problem u vezi na MQTT");
            }

            @Override
            public void onPublish(UTF8Buffer topic, Buffer msg, Runnable ack) {
                try {
                    String body = msg.utf8().toString();
                    
                    JsonObject jsonObject;
                    JsonReader reader = Json.createReader(new StringReader(body));
                    jsonObject = reader.readObject();
                    System.out.println("STIGLA PORUKA!!!!!!!!!!!");
                    System.out.println(body);
                    System.out.println(jsonObject.getString("poruka"));
                    
                    Mqtt objekt = new Mqtt();
                    objekt.setAerodrom(jsonObject.getString("aerodrom"));
                    objekt.setAvion(jsonObject.getString("avion"));
                    objekt.setKorisnik(jsonObject.getString("korisnik"));
                    objekt.setOznaka(jsonObject.getString("oznaka"));
                    objekt.setPoruka(jsonObject.getString("poruka"));
                    objekt.setVrijeme(jsonObject.getString("vrijeme"));
                    
                    
                    System.out.println("Zapisujem " + mqttFacadeLocal);
                    
                    mqttFacadeLocal.create(objekt);
                    
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        };
        konektor = new Callback<Void>() {
            @Override
            public void onSuccess(Void value) {
                Topic[] topics = {new Topic(destination, QoS.AT_LEAST_ONCE)};
                connection.subscribe(topics, new Callback<byte[]>() {
                    @Override
                    public void onSuccess(byte[] qoses) {
                        System.out.println("Pretplata na: " + destination);
                    }

                    @Override
                    public void onFailure(Throwable value) {
                        System.out.println("Problem kod pretplate na: " + destination);
                    }
                });
            }

            @Override
            public void onFailure(Throwable value) {
                System.out.println("Neuspjela pretplata na: " + destination);
            }
        };
        connection.listener(glavniSlusac);
        connection.connect(konektor);
        synchronized (MQTTPoruke.class) {
            while (!kraj && !this.isInterrupted()) {
                try {
                    MQTTPoruke.class.wait();
                } catch (InterruptedException ex) {
                    Logger.getLogger(MQTTPoruke.class.getName()).log(Level.SEVERE, null, ex);
                }
            }
        }
    }

    @Override
    public synchronized void start() {
        
        mqtt = new MQTT();
        try {
            mqtt.setHost(host, port);
        } catch (URISyntaxException ex) {
            Logger.getLogger(MQTTPoruke.class.getName()).log(Level.SEVERE, null, ex);
        }
        mqtt.setUserName(user);
        mqtt.setPassword(password);
        super.start(); //To change body of generated methods, choose Tools | Templates.
    }
    
}
