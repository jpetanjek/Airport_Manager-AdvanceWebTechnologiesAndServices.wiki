/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package org.foi.nwtis.jpetanjek.ejb.mdb;


import java.io.IOException;
import java.net.URI;
import javax.websocket.ClientEndpoint;
import javax.websocket.ContainerProvider;
import javax.websocket.OnOpen;
import javax.websocket.Session;
import javax.websocket.WebSocketContainer;


/**
 *
 * @author NWTiS_1
 */
@ClientEndpoint
public class Klijent {
   private final String uri="ws://localhost:8084/jpetanjek_aplikacija_3/endpoint";
   private Session session;

   public Klijent(){
      try{
         WebSocketContainer container=ContainerProvider.getWebSocketContainer();
         container.connectToServer(this, new URI(uri));
      }catch(Exception ex){

      }
   }

   @OnOpen
   public void onOpen(Session session){
      this.session=session;
       System.out.println("Otvorena konekcija prema endpointu servera!");
   }


   public void sendMessage(String message){
       //session.getBasicRemote().sendText(message);
       //session.getAsyncRemote().sendText(message);
   }
}
