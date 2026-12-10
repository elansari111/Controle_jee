package com.example.controle2.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.io.Serializable;

/**
 * Entité JPA et JavaBean représentant un DVD de la médiathèque (exemplaire unique).
 */
@Entity
@Table(name = "dvd")
public class Dvd implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String titre;

    @Column(nullable = false, length = 80)
    private String genre;

    @Column(length = 120)
    private String realisateur;

    private Integer annee;

    @OneToOne(mappedBy = "dvd", fetch = FetchType.EAGER)
    private Pret pret;

    public Dvd() {
    }

    public Dvd(String titre, String genre, String realisateur, Integer annee) {
        this.titre = titre;
        this.genre = genre;
        this.realisateur = realisateur;
        this.annee = annee;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitre() {
        return titre;
    }

    public void setTitre(String titre) {
        this.titre = titre;
    }

    public String getGenre() {
        return genre;
    }

    public void setGenre(String genre) {
        this.genre = genre;
    }

    public String getRealisateur() {
        return realisateur;
    }

    public void setRealisateur(String realisateur) {
        this.realisateur = realisateur;
    }

    public Integer getAnnee() {
        return annee;
    }

    public void setAnnee(Integer annee) {
        this.annee = annee;
    }

    public Pret getPret() {
        return pret;
    }

    public void setPret(Pret pret) {
        this.pret = pret;
    }

    /**
     * Un DVD est disponible s'il n'a aucun prêt en cours.
     */
    public boolean isDisponible() {
        return this.pret == null;
    }
}
