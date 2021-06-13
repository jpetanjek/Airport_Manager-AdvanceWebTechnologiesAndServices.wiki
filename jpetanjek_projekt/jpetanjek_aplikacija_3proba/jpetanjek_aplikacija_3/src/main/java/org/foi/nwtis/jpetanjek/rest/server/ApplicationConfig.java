package org.foi.nwtis.jpetanjek.rest.server;

import java.util.Set;
import javax.ws.rs.core.Application;

/**
 * Generirana klasa za konfiguraciju aplikacije odnosno servisa
 * @author Josip Petanjek
 */
@javax.ws.rs.ApplicationPath("webresources")
public class ApplicationConfig extends Application {

    @Override
    public Set<Class<?>> getClasses() {
        Set<Class<?>> resources = new java.util.HashSet<>();
        addRestResourceClasses(resources);
        return resources;
    }

    /**
     * Do not modify addRestResourceClasses() method.
     * It is automatically populated with
     * all resources defined in the project.
     * If required, comment out calling this method in getClasses().
     */
    private void addRestResourceClasses(Set<Class<?>> resources) {
        resources.add(org.foi.nwtis.jpetanjek.rest.server.AerodromiResource.class);
    }
    
}
