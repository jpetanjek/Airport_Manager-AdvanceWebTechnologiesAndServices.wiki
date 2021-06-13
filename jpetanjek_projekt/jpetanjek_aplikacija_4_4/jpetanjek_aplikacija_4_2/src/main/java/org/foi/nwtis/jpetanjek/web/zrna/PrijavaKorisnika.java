package org.foi.nwtis.jpetanjek.web.zrna;

import java.io.IOException;
import javax.inject.Named;
import javax.enterprise.context.SessionScoped;
import java.io.Serializable;
import java.util.List;
import javax.enterprise.inject.spi.CDI;
import javax.faces.context.ExternalContext;
import javax.faces.context.FacesContext;
import javax.inject.Inject;
import javax.servlet.http.HttpServletRequest;
import lombok.Getter;
import lombok.Setter;
import org.foi.nwtis.jpetanjek.ejb.eb.Dnevnik;
import org.foi.nwtis.jpetanjek.ejb.eb.Korisnici;
import org.foi.nwtis.jpetanjek.ejb.sb.DnevnikFacadeLocal;
import org.foi.nwtis.jpetanjek.ejb.sb.KorisniciFacadeLocal;

/**
 * Zrno za upravljanje prijavom korisnika
 * @author Josip Petanjek
 */
@Named(value = "prijavaKorisnika")
@SessionScoped
public class PrijavaKorisnika implements Serializable {

    @Getter
    @Setter
    private Boolean prijavljen = false;
    
    @Getter
    @Setter
    private String korisnik = "";
    @Getter
    @Setter
    private String lozinka = "";

    @Getter
    @Setter
    private String uiKorisnik = "";
    @Getter
    @Setter
    private String uiLozinka = "";

    @Inject
    private KorisniciFacadeLocal korisniciFacadeLocal;

    
    @Inject
    private DnevnikFacadeLocal dnevnikFacadeLocal;
    
    Korisnici prijavljeniKorisnik;
    
    /**
     * Konsturktor klase  PrijavaKorisnika
     */
    public PrijavaKorisnika() {
    }

    /**
     * Metoda za provjeru korisničkog imena i lozinke korisnika 
     * @param korisnik Korisničko ime korisnika
     * @param lozinka Lozinka korisnika
     * @return True ako je ispravno, False ako je došlo do pogreške.
     */
    public Boolean provjera(String korisnik, String lozinka) {
        if (korisniciFacadeLocal.find(korisnik) != null) {
            prijavljeniKorisnik= korisniciFacadeLocal.find(korisnik);            
            return true;
        }
        return false;
    }

    /**
     * Metoda za prijavu korisnika ovisno o njegovim unosima
     * @throws IOException Iznimka pri obradi podataka korisnika.
     */
    public void prijava() throws IOException {
        if (provjera(uiKorisnik, uiLozinka)) {
            korisnik = uiKorisnik;
            lozinka = uiLozinka;
            uiKorisnik = "";
            uiLozinka = "";
            prijavljen = true;
            
            ExternalContext externalContext = FacesContext.getCurrentInstance().getExternalContext();
            externalContext.redirect(externalContext.getRequestContextPath() + "/Pogled1.xhtml");
        }
    }

    /**
     * Metoda koja baca korisnika na prijavu
     * @throws IOException Iznimka koja se baca ako dođe do pogreške u nekom zrnu koje poziva ovu metodu.
     */
    public void idiNaPrijava() throws IOException {
        ExternalContext externalContext = FacesContext.getCurrentInstance().getExternalContext();
        externalContext.redirect(externalContext.getRequestContextPath() + "/Pogled1.xhtml");
    }

    /**
     * Metoda koja baca korisnika na početnu stranicu i odjavljuje ga sa sustava.
     * @throws IOException Iznimka koja se baca ako dođe do pogreške u nekom zrnu koje poziva ovu metodu.
     */
    public void odjava() throws IOException {
        prijavljen = false;
        korisnik = "";
        lozinka = "";
        FacesContext.getCurrentInstance().getExternalContext().invalidateSession();
        ExternalContext externalContext = FacesContext.getCurrentInstance().getExternalContext();
        externalContext.redirect(externalContext.getRequestContextPath() + "/index.xhtml");
    }

}
