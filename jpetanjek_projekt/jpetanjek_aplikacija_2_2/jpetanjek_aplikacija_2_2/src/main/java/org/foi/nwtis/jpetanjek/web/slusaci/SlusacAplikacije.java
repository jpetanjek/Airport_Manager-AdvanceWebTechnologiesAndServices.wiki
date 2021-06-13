package org.foi.nwtis.jpetanjek.web.slusaci;

import java.io.File;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.servlet.ServletContext;
import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import javax.servlet.annotation.WebListener;
import org.foi.nwtis.jpetanjek.konfiguracije.NeispravnaKonfiguracija;
import org.foi.nwtis.jpetanjek.konfiguracije.NemaKonfiguracije;
import org.foi.nwtis.jpetanjek.konfiguracije.bp.BP_Konfiguracija;
import org.foi.nwtis.jpetanjek.web.dretve.Pomagac;
import org.foi.nwtis.jpetanjek.web.dretve.PreuzimanjeLetovaAvionaAerodroma;
import org.foi.nwtis.jpetanjek.web.dretve.ProgrammaticScheduler2;

/**
 * Klasa za oslušivanje događaja u aplikaciji
 * @author Josip Petanjek
 */
@WebListener

public class SlusacAplikacije implements ServletContextListener {
    
    PreuzimanjeLetovaAvionaAerodroma plaa;   
    
    //@Inject
    //ProgrammaticScheduler3 ps3;
    
    //@EJB
    //BackgroundTask bt;
    
    @EJB
    ProgrammaticScheduler2 bt;
    
    @EJB
    Pomagac pomagac;
    
  
    
    //@EJB
    //ProgrammaticScheduler3 bt3;
    
    
            
    @Override
    public void contextInitialized(ServletContextEvent sce) {
        ServletContext sc = sce.getServletContext();
        String putanja = sc.getRealPath("/WEB-INF");
        String datoteka = putanja + File.separator + sc.getInitParameter("konfiguracija");
        try {
            BP_Konfiguracija bpk = new BP_Konfiguracija(datoteka);
            sc.setAttribute("BP_Konfig", bpk);
            
            //bt.slusacevaMetoda();
            //plaa = new PreuzimanjeLetovaAvionaAerodroma();
            //plaa.start1(bpk);
            //plaa.run();
            
            //ps3.start();
            
            
            
            pomagac.konfiguriraj(bpk);
            
            bt.konfigurator(bpk);
            
            //bt3.konfigurator(bpk);
            
            
        } catch (NeispravnaKonfiguracija | NemaKonfiguracije ex) {
            Logger.getLogger(SlusacAplikacije.class.getName()).log(Level.SEVERE, null, ex);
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