/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package org.foi.nwtis.jpetanjek.ejb.mdb;


import java.io.*;
import com.neovisionaries.ws.client.*;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 *
 * @author NWTiS_1
 */
public class Klijent4 {
    private static final String SERVER = "ws://localhost:8084/jpetanjek_aplikacija_2_2/endpoint";

    /**
     * The timeout value in milliseconds for socket connection.
     */
    private static final int TIMEOUT = 5000;

    public static void posalji(String tekst){
        try {
            System.out.println("Saljem poruku: " + tekst +" Na server: "+SERVER);
            WebSocket ws = connect();
            ws.sendText(tekst);
            ws.disconnect();
        } catch (Exception ex) {
            Logger.getLogger(Klijent4.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
    
        private static WebSocket connect() throws Exception
    {
        return new WebSocketFactory()
            .setConnectionTimeout(TIMEOUT)
            .createSocket(SERVER)
            .addExtension(WebSocketExtension.PERMESSAGE_DEFLATE)
            .connect();
    }

    
    
}
