package org.foi.nwtis.jpetanjek.web.slusaci;

import java.io.File;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.annotation.PostConstruct;
import javax.servlet.ServletContext;
import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import javax.servlet.annotation.WebListener;
import org.foi.nwtis.jpetanjek.konfiguracije.NeispravnaKonfiguracija;
import org.foi.nwtis.jpetanjek.konfiguracije.NemaKonfiguracije;
import org.foi.nwtis.jpetanjek.konfiguracije.bp.BP_Konfiguracija;

/**
 * Klasa za oslušivanje događaja u aplikaciji
 * @author Josip Petanjek
 */
@WebListener

public class SlusacAplikacije4 implements ServletContextListener {
    
    public static BP_Konfiguracija bpk;
    
            
    @Override
    public void contextInitialized(ServletContextEvent sce) {
        ServletContext sc = sce.getServletContext();
        String putanja = sc.getRealPath("/WEB-INF");
        String datoteka = putanja + File.separator + sc.getInitParameter("konfiguracija");
        try {
            bpk = new BP_Konfiguracija(datoteka);
            sc.setAttribute("BP_Konfig", bpk);
            
            
            
            
        } catch (NeispravnaKonfiguracija | NemaKonfiguracije ex) {
            Logger.getLogger(SlusacAplikacije4.class.getName()).log(Level.SEVERE, null, ex);
        }
        System.out.println("Aplikacija je pokrenuta!");
    }
    
    @PostConstruct
    private void pokreni(){
        System.out.println("PostConstruct u slusacu");
        //plaa.run();
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        //if(plaa != null){
        //    plaa.interrupt();
        //}
        System.out.println("Aplikacija je zaustavljena!");
    }
}