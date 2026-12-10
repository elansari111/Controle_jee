package com.example.controle2.dao;

import com.example.controle2.entity.Dvd;
import java.util.List;

/**
 * DAO pour la gestion et la recherche des DVD via JPQL.
 */
public class DvdDao {

    public List<Dvd> findAll() {
        return JpaUtil.executeRead(em ->
                em.createQuery("SELECT d FROM Dvd d LEFT JOIN FETCH d.pret ORDER BY d.titre", Dvd.class)
                        .getResultList()
        );
    }

    public List<Dvd> findByGenre(String genre) {
        return JpaUtil.executeRead(em ->
                em.createQuery(
                                "SELECT d FROM Dvd d LEFT JOIN FETCH d.pret "
                                        + "WHERE LOWER(d.genre) = LOWER(:genre) ORDER BY d.titre",
                                Dvd.class)
                        .setParameter("genre", genre)
                        .getResultList()
        );
    }

    public List<String> findAllGenres() {
        return JpaUtil.executeRead(em ->
                em.createQuery("SELECT DISTINCT d.genre FROM Dvd d ORDER BY d.genre", String.class)
                        .getResultList()
        );
    }

    public Dvd findById(Long id) {
        return JpaUtil.executeRead(em -> em.find(Dvd.class, id));
    }

    public Dvd save(Dvd dvd) {
        return JpaUtil.executeWrite(em -> {
            em.persist(dvd);
            return dvd;
        });
    }

    public long count() {
        return JpaUtil.executeRead(em ->
                em.createQuery("SELECT COUNT(d) FROM Dvd d", Long.class).getSingleResult()
        );
    }
}
