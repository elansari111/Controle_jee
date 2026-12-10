package com.example.controle2.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.io.Serializable;
import java.time.LocalDate;

/**
 * Entité JPA et JavaBean représentant un prêt en cours d'un DVD par un abonné.
 */
@Entity
@Table(name = "pret")
public class Pret implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "date_pret", nullable = false)
    private LocalDate datePret;

    @ManyToOne(optional = false, fetch = FetchType.EAGER)
    @JoinColumn(name = "abonne_id", nullable = false)
    private Abonne abonne;

    @OneToOne(optional = false, fetch = FetchType.EAGER)
    @JoinColumn(name = "dvd_id", nullable = false, unique = true)
    private Dvd dvd;

    public Pret() {
    }

    public Pret(Abonne abonne, Dvd dvd, LocalDate datePret) {
        this.abonne = abonne;
        this.dvd = dvd;
        this.datePret = datePret;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDate getDatePret() {
        return datePret;
    }

    public void setDatePret(LocalDate datePret) {
        this.datePret = datePret;
    }

    public Abonne getAbonne() {
        return abonne;
    }

    public void setAbonne(Abonne abonne) {
        this.abonne = abonne;
    }

    public Dvd getDvd() {
        return dvd;
    }

    public void setDvd(Dvd dvd) {
        this.dvd = dvd;
    }
}
