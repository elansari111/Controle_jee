package com.example.controle2.servlet;

import com.example.controle2.dao.DvdDao;
import com.example.controle2.entity.Dvd;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/**
 * Contrôleur gérant l'affichage du catalogue de DVD et la recherche par genre.
 */
@WebServlet("/dvd")
public class DvdServlet extends HttpServlet {

    private final DvdDao dvdDao = new DvdDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String genre = req.getParameter("genre");
        List<Dvd> dvds;

        if (genre != null && !genre.trim().isEmpty()) {
            dvds = dvdDao.findByGenre(genre.trim());
        } else {
            dvds = dvdDao.findAll();
        }

        req.setAttribute("dvds", dvds);
        req.setAttribute("genres", dvdDao.findAllGenres());
        req.getRequestDispatcher("/WEB-INF/jsp/dvd.jsp").forward(req, resp);
    }
}
