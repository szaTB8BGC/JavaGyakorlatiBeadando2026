
package com.example.gyakbeadando26.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "eredmeny")
public class Eredmeny {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @ManyToOne
    @JoinColumn(name = "datum", referencedColumnName = "datum")
    private Gp gp;

    @ManyToOne
    @JoinColumn(name = "pilotaaz", referencedColumnName = "az")
    private Pilota pilota;

    @Column(name = "helyezes")
    private Integer helyezes;

    @Column(name = "hiba")
    private String hiba;

    @Column(name = "csapat")
    private String csapat;

    @Column(name = "tipus")
    private String tipus;

    @Column(name = "motor")
    private String motor;

    public Eredmeny() {
    }

    public Eredmeny(Gp gp, Pilota pilota,
                    Integer helyezes, String hiba,
                    String csapat, String tipus,
                    String motor) {
        this.gp = gp;
        this.pilota = pilota;
        this.helyezes = helyezes;
        this.hiba = hiba;
        this.csapat = csapat;
        this.tipus = tipus;
        this.motor = motor;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Gp getGp() {
        return gp;
    }

    public void setGp(Gp gp) {
        this.gp = gp;
    }

    public Pilota getPilota() {
        return pilota;
    }

    public void setPilota(Pilota pilota) {
        this.pilota = pilota;
    }

    public Integer getHelyezes() {
        return helyezes;
    }

    public void setHelyezes(Integer helyezes) {
        this.helyezes = helyezes;
    }

    public String getHiba() {
        return hiba;
    }

    public void setHiba(String hiba) {
        this.hiba = hiba;
    }

    public String getCsapat() {
        return csapat;
    }

    public void setCsapat(String csapat) {
        this.csapat = csapat;
    }

    public String getTipus() {
        return tipus;
    }

    public void setTipus(String tipus) {
        this.tipus = tipus;
    }

    public String getMotor() {
        return motor;
    }

    public void setMotor(String motor) {
        this.motor = motor;
    }
}
