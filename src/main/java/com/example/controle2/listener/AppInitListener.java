package com.example.controle2.listener;

import com.example.controle2.dao.AbonneDao;
import com.example.controle2.dao.DvdDao;
import com.example.controle2.dao.JpaUtil;
import com.example.controle2.entity.Abonne;
import com.example.controle2.entity.Dvd;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

/**
 * Initialise les données de démonstration au démarrage de l'application et ferme la factory JPA à l'arrêt.
 */
@WebListener
public class AppInitListener implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        AbonneDao abonneDao = new AbonneDao();
        if (abonneDao.count() == 0) {
            abonneDao.save(new Abonne("Alice Martin", "alice@mediatheque.fr", "1234"));
            abonneDao.save(new Abonne("Bob Dupont", "bob@mediatheque.fr", "1234"));
        }

        DvdDao dvdDao = new DvdDao();
        if (dvdDao.count() == 0) {
            dvdDao.save(new Dvd("Inception", "Science-Fiction", "Christopher Nolan", 2010));
            dvdDao.save(new Dvd("Interstellar", "Science-Fiction", "Christopher Nolan", 2014));
            dvdDao.save(new Dvd("Le Voyage de Chihiro", "Animation", "Hayao Miyazaki", 2001));
            dvdDao.save(new Dvd("Toy Story", "Animation", "John Lasseter", 1995));
            dvdDao.save(new Dvd("Parasite", "Drame", "Bong Joon-ho", 2019));
            dvdDao.save(new Dvd("Mad Max: Fury Road", "Action", "George Miller", 2015));
        }
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        JpaUtil.closeFactory();
    }
}
