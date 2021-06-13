/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package org.foi.nwtis.jpetanjek.ejb.eb;

import java.io.Serializable;
import java.util.Date;
import javax.persistence.Basic;
import javax.persistence.Column;
import javax.persistence.EmbeddedId;
import javax.persistence.Entity;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.NamedQueries;
import javax.persistence.NamedQuery;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import javax.xml.bind.annotation.XmlRootElement;

/**
 *
 * @author NWTiS_1
 */
@Entity
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "Dnevnik.findAll", query = "SELECT d FROM Dnevnik d")})
public class Dnevnik implements Serializable {

    private static final long serialVersionUID = 1L;
    @EmbeddedId
    protected DnevnikPK dnevnikPK;
    @Basic(optional = false)
    @NotNull
    @Size(min = 1, max = 30)
    @Column(nullable = false, length = 30)
    private String primatelj;
    @Basic(optional = false)
    @NotNull
    @Size(min = 1, max = 30)
    @Column(nullable = false, length = 30)
    private String posiljatelj;
    @Basic(optional = false)
    @NotNull
    @Size(min = 1, max = 2000)
    @Column(nullable = false, length = 2000)
    private String sadrzaj;
    @Basic(optional = false)
    @NotNull
    @Column(nullable = false)
    private double vrijemeobrade;
    @JoinColumn(name = "KOR_IME", referencedColumnName = "KOR_IME", nullable = false, insertable = false, updatable = false)
    @ManyToOne(optional = false)
    private Korisnici korisnici;

    public Dnevnik() {
    }

    public Dnevnik(DnevnikPK dnevnikPK) {
        this.dnevnikPK = dnevnikPK;
    }

    public Dnevnik(DnevnikPK dnevnikPK, String primatelj, String posiljatelj, String sadrzaj, double vrijemeobrade) {
        this.dnevnikPK = dnevnikPK;
        this.primatelj = primatelj;
        this.posiljatelj = posiljatelj;
        this.sadrzaj = sadrzaj;
        this.vrijemeobrade = vrijemeobrade;
    }

    public Dnevnik(String korIme, Date datum) {
        this.dnevnikPK = new DnevnikPK(korIme, datum);
    }

    public DnevnikPK getDnevnikPK() {
        return dnevnikPK;
    }

    public void setDnevnikPK(DnevnikPK dnevnikPK) {
        this.dnevnikPK = dnevnikPK;
    }

    public String getPrimatelj() {
        return primatelj;
    }

    public void setPrimatelj(String primatelj) {
        this.primatelj = primatelj;
    }

    public String getPosiljatelj() {
        return posiljatelj;
    }

    public void setPosiljatelj(String posiljatelj) {
        this.posiljatelj = posiljatelj;
    }

    public String getSadrzaj() {
        return sadrzaj;
    }

    public void setSadrzaj(String sadrzaj) {
        this.sadrzaj = sadrzaj;
    }

    public double getVrijemeobrade() {
        return vrijemeobrade;
    }

    public void setVrijemeobrade(double vrijemeobrade) {
        this.vrijemeobrade = vrijemeobrade;
    }

    public Korisnici getKorisnici() {
        return korisnici;
    }

    public void setKorisnici(Korisnici korisnici) {
        this.korisnici = korisnici;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (dnevnikPK != null ? dnevnikPK.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof Dnevnik)) {
            return false;
        }
        Dnevnik other = (Dnevnik) object;
        if ((this.dnevnikPK == null && other.dnevnikPK != null) || (this.dnevnikPK != null && !this.dnevnikPK.equals(other.dnevnikPK))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "org.foi.nwtis.jpetanjek.ejb.eb.Dnevnik[ dnevnikPK=" + dnevnikPK + " ]";
    }
    
}
