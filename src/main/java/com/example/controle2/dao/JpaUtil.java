package com.example.controle2.dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.Persistence;
import java.util.function.Function;

/**
 * Utilitaire centralisé pour la gestion de l'EntityManagerFactory et des EntityManager JPA.
 */
public final class JpaUtil {

    private static final String PERSISTENCE_UNIT_NAME = "mediathequePU";
    private static volatile EntityManagerFactory emf;

    private JpaUtil() {
    }

    private static EntityManagerFactory getEntityManagerFactory() {
        if (emf == null || !emf.isOpen()) {
            synchronized (JpaUtil.class) {
                if (emf == null || !emf.isOpen()) {
                    emf = Persistence.createEntityManagerFactory(PERSISTENCE_UNIT_NAME);
                }
            }
        }
        return emf;
    }

    public static EntityManager getEntityManager() {
        return getEntityManagerFactory().createEntityManager();
    }

    public static void close(EntityManager em) {
        if (em != null && em.isOpen()) {
            em.close();
        }
    }

    public static void closeFactory() {
        synchronized (JpaUtil.class) {
            if (emf != null && emf.isOpen()) {
                emf.close();
                emf = null;
            }
        }
    }

    /**
     * Exécute une opération en lecture et garantit la fermeture de l'EntityManager dans finally.
     */
    public static <T> T executeRead(Function<EntityManager, T> action) {
        EntityManager em = getEntityManager();
        try {
            return action.apply(em);
        } finally {
            close(em);
        }
    }

    /**
     * Exécute une opération d'écriture dans une transaction explicite et ferme l'EntityManager dans finally.
     */
    public static <T> T executeWrite(Function<EntityManager, T> action) {
        EntityManager em = getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            T result = action.apply(em);
            tx.commit();
            return result;
        } catch (RuntimeException e) {
            if (tx != null && tx.isActive()) {
                tx.rollback();
            }
            throw e;
        } finally {
            close(em);
        }
    }
}
