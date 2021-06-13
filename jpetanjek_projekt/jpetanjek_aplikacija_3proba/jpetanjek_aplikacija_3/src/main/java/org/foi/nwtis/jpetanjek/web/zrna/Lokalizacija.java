package org.foi.nwtis.jpetanjek.web.zrna;

import javax.inject.Named;
import javax.enterprise.context.SessionScoped;
import java.io.Serializable;
import java.util.Locale;
import javax.faces.context.FacesContext;
import javax.inject.Inject;
import lombok.Getter;
import lombok.Setter;

/**
 * Zrno za lokalizaciju aplikacije
 * @author Josip Petanjek
 */
@Named(value = "lokalizacija")
@SessionScoped
public class Lokalizacija implements Serializable {

    @Getter
    @Setter
    private String jezik="hr";
    
    @Inject
    private FacesContext facesContext;

    /**
     * Prazni konstruktor klase
     */
    public Lokalizacija() {
    }

    /**
     * Metoda za odabir jezika
     * @return Jezik
     */
    public Object odaberiJezik() {
        facesContext.getViewRoot().setLocale(new Locale(jezik));
        return "";
    }

}

