package org.foi.nwtis.jpetanjek.web.podaci;

import lombok.Getter;
import lombok.Setter;

/**
 * Klasa za spremanje podataka objekata iz tablice MYAIRPORTS
 *
 * @author Josip Petanjek
 */
public class MyAirport {

    @Getter
    @Setter
    private int id;
    @Getter
    @Setter
    private String ident;
    @Getter
    @Setter
    private String username;
    @Getter
    @Setter
    private String stored;

    /**
     * Prazni konstruktor
     */
    public MyAirport() {
    }

    /**
     * Konstruktor sa varijablama inicijalizacije
     *
     * @param id Integer Id objekta u bazi
     * @param ident String identifikator aerodroma
     * @param username String korisničko ime korisnika koji sprema aerodrom
     * @param stored String datuma kada je spremljen aerodrom
     */
    public MyAirport(int id, String ident, String username, String stored) {
        this.id = id;
        this.ident = ident;
        this.username = username;
        this.stored = stored;
    }

}
