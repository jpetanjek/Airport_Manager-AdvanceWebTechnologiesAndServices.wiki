/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package org.foi.nwtis.jpetanjek.ejb.sb;

import java.util.List;
import javax.ejb.Local;
import org.foi.nwtis.jpetanjek.ejb.eb.Airports;
import org.foi.nwtis.jpetanjek.ejb.eb.Korisnici;
import org.foi.nwtis.jpetanjek.ejb.eb.Myairports;

/**
 *
 * @author NWTiS_1
 */
@Local
public interface MyairportsFacadeLocal {

    void create(Myairports myairports);

    void edit(Myairports myairports);

    void remove(Myairports myairports);

    Myairports find(Object id);

    List<Myairports> findAll();

    List<Myairports> findRange(int[] range);
    
    List<Myairports> findAllWithName(Korisnici korIme);
    
    void insert(String username, String ident, String trenutni_datum);
    
    int brojAerodroma();

    int count();
    
}
