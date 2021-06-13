/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package org.foi.nwtis.jpetanjek.rest.klijent;

import javax.ws.rs.ClientErrorException;
import javax.ws.rs.client.Client;
import javax.ws.rs.client.Entity;
import javax.ws.rs.client.WebTarget;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

/**
 * Jersey REST client generated for REST resource:AerodromiResource
 * [aerodromi]<br>
 * USAGE:
 * <pre>
 *        Applikacija3RestKlijent client = new Applikacija3RestKlijent();
 *        Object response = client.XXX(...);
 *        // do whatever with response
 *        client.close();
 * </pre>
 *
 * @author NWTiS_1
 */
public class Applikacija3RestKlijent {

    private WebTarget webTarget;
    private Client client;
    private static final String BASE_URI = "http://localhost:8084/jpetanjek_aplikacija_3/webresources";

    public Applikacija3RestKlijent() {
        client = javax.ws.rs.client.ClientBuilder.newClient();
        webTarget = client.target(BASE_URI).path("aerodromi");
    }

    public <T> T dohvatiAerodromKorisnika(Class<T> responseType, String icao) throws ClientErrorException {
        WebTarget resource = webTarget;
        resource = resource.path(java.text.MessageFormat.format("{0}", new Object[]{icao}));
        return resource.request(javax.ws.rs.core.MediaType.APPLICATION_JSON).get(responseType);
    }

    public Response dodajMojAerodrom(Object requestEntity) throws ClientErrorException {
        return webTarget.request(javax.ws.rs.core.MediaType.APPLICATION_JSON).post(javax.ws.rs.client.Entity.entity(requestEntity, javax.ws.rs.core.MediaType.APPLICATION_JSON), Response.class);
    }

    public Response izbrisiPracenjeAerodroma(Object requestEntity, String icao, String korisnik, String lozinka) throws ClientErrorException {
        return webTarget
                .path(java.text.MessageFormat.format("{0}", new Object[]{icao}))
                .request(javax.ws.rs.core.MediaType.APPLICATION_JSON)
                .header("korisnik", korisnik)
                .header("lozinka", lozinka)
                .build("DELETE",Entity.entity(null, javax.ws.rs.core.MediaType.APPLICATION_JSON))
                .invoke(Response.class);
    }

    /**
     * Metoda koja poziva REST web servisa za dohvaćanje aerodroma korisnika, odnosno
     * MYAIRPORTS.
     * @param <T> Objekt odgovora
     * @param responseType Klasa odgovora
     * @return Objekt odgovora 
     * @throws ClientErrorException
     */
    public <T> T dajAerodomeKorisnika(Class<T> responseType, String korisnik, String lozinka) throws ClientErrorException {
        WebTarget resource = webTarget;
        return resource.request(javax.ws.rs.core.MediaType.APPLICATION_JSON)
                .header("korisnik", korisnik)
                .header("lozinka", lozinka).get(responseType);
    }

    public Response izbrisiLetoveOdredenogAerodroma(Object requestEntity, String icao, String korisnik, String lozinka) throws ClientErrorException {
        return webTarget
                .path(java.text.MessageFormat.format("{0}/avioni", new Object[]{icao}))
                .request(javax.ws.rs.core.MediaType.APPLICATION_JSON)
                .header("korisnik", korisnik)
                .header("lozinka", lozinka)
                .build("DELETE",Entity.entity(null, javax.ws.rs.core.MediaType.APPLICATION_JSON))
                .invoke(Response.class);
    }

    public Response komandaVrijeme(Object requestEntity) throws ClientErrorException {
        return webTarget.path("komande").request(javax.ws.rs.core.MediaType.APPLICATION_JSON).post(javax.ws.rs.client.Entity.entity(requestEntity, javax.ws.rs.core.MediaType.APPLICATION_JSON), Response.class);
    }

    public <T> T dajAerodomeNazivDrzava(Class<T> responseType, String drzava, String naziv) throws ClientErrorException {
        WebTarget resource = webTarget;
        if (drzava != null) {
            resource = resource.queryParam("drzava", drzava);
        }
        if (naziv != null) {
            resource = resource.queryParam("naziv", naziv);
        }
        resource = resource.path("svi");
        return resource.request(javax.ws.rs.core.MediaType.APPLICATION_JSON).get(responseType);
    }

    public void close() {
        client.close();
    }
    
}
