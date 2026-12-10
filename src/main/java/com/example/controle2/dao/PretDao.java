package com.example.controle2.dao;

import com.example.controle2.entity.Abonne;
import com.example.controle2.entity.Dvd;
import com.example.controle2.entity.Pret;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import java.time.LocalDate;
import java.util.List;

/**
 * DAO pour la gestion des prêts et retours avec contrôle des règles métier en transaction.
 */
public class PretDao {

    public static final int MAX_PRETS_PAR_ABONNE = 3;

    public List<Pret> findByAbonne(Long abonneId) {
        return JpaUtil.executeRead(em ->
                em.createQuery(
                                "SELECT p FROM Pret p JOIN FETCH p.dvd JOIN FETCH p.abonne "
                                        + "WHERE p.abonne.id = :abonneId ORDER BY p.datePret DESC, p.id DESC",
                                Pret.class)
                        .setParameter("abonneId", abonneId)
                        .getResultList()
        );
    }

    public long countByAbonne(Long abonneId) {
        return JpaUtil.executeRead(em ->
                em.createQuery("SELECT COUNT(p) FROM Pret p WHERE p.abonne.id = :abonneId", Long.class)
                        .setParameter("abonneId", abonneId)
                        .getSingleResult()
        );
    }

    /**
     * Enregistre un prêt pour un abonné et un DVD dans une transaction explicite.
     * Effectue un rollback() si le DVD est déjà prêté ou si l'abonné atteint la limite de 3 prêts.
     */
    public Pret emprunter(Long abonneId, Long dvdId) {
        EntityManager em = JpaUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();

            Abonne abonne = em.find(Abonne.class, abonneId);
            if (abonne == null) {
                tx.rollback();
                throw new IllegalArgumentException("Abonné introuvable.");
            }

            Dvd dvd = em.find(Dvd.class, dvdId);
            if (dvd == null) {
                tx.rollback();
                throw new IllegalArgumentException("DVD introuvable.");
            }

            Long pretsPourCeDvd = em.createQuery(
                            "SELECT COUNT(p) FROM Pret p WHERE p.dvd.id = :dvdId", Long.class)
                    .setParameter("dvdId", dvdId)
                    .getSingleResult();
            if (pretsPourCeDvd > 0) {
                tx.rollback();
                throw new IllegalStateException("Ce DVD est déjà prêté et ne peut pas être réservé à nouveau.");
            }

            Long pretsAbonne = em.createQuery(
                            "SELECT COUNT(p) FROM Pret p WHERE p.abonne.id = :abonneId", Long.class)
                    .setParameter("abonneId", abonneId)
                    .getSingleResult();
            if (pretsAbonne >= MAX_PRETS_PAR_ABONNE) {
                tx.rollback();
                throw new IllegalStateException("Limite atteinte : un abonné ne peut pas dépasser "
                        + MAX_PRETS_PAR_ABONNE + " prêts en cours.");
            }

            Pret pret = new Pret(abonne, dvd, LocalDate.now());
            em.persist(pret);
            tx.commit();
            return pret;
        } catch (RuntimeException e) {
            if (tx != null && tx.isActive()) {
                tx.rollback();
            }
            throw e;
        } finally {
            JpaUtil.close(em);
        }
    }

    /**
     * Supprime un prêt en cours (retour du DVD) via find() et remove() dans une transaction.
     */
    public boolean retourner(Long pretId, Long abonneId) {
        EntityManager em = JpaUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Pret pret = em.find(Pret.class, pretId);
            if (pret == null || !pret.getAbonne().getId().equals(abonneId)) {
                tx.rollback();
                return false;
            }
            Dvd dvd = pret.getDvd();
            if (dvd != null) {
                dvd.setPret(null);
            }
            em.remove(pret);
            tx.commit();
            return true;
        } catch (RuntimeException e) {
            if (tx != null && tx.isActive()) {
                tx.rollback();
            }
            throw e;
        } finally {
            JpaUtil.close(em);
        }
    }
}
