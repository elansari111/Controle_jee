package com.example.controle2.dao;

import com.example.controle2.entity.Abonne;
import jakarta.persistence.NoResultException;

/**
 * DAO pour la gestion et l'authentification des abonnés.
 */
public class AbonneDao {

    public Abonne findByEmailAndPassword(String email, String motDePasse) {
        return JpaUtil.executeRead(em -> {
            try {
                return em.createQuery(
                                "SELECT a FROM Abonne a WHERE a.email = :email AND a.motDePasse = :mdp",
                                Abonne.class)
                        .setParameter("email", email)
                        .setParameter("mdp", motDePasse)
                        .getSingleResult();
            } catch (NoResultException e) {
                return null;
            }
        });
    }

    public Abonne findById(Long id) {
        return JpaUtil.executeRead(em -> em.find(Abonne.class, id));
    }

    public Abonne save(Abonne abonne) {
        return JpaUtil.executeWrite(em -> {
            em.persist(abonne);
            return abonne;
        });
    }

    public long count() {
        return JpaUtil.executeRead(em ->
                em.createQuery("SELECT COUNT(a) FROM Abonne a", Long.class).getSingleResult()
        );
    }
}
