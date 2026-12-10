package com.example.controle2.servlet;

import com.example.controle2.dao.AbonneDao;
import com.example.controle2.entity.Abonne;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

/**
 * Contrôleur gérant la connexion et la déconnexion des abonnés via HttpSession.
 */
@WebServlet({"/connexion", "/deconnexion"})
public class AuthServlet extends HttpServlet {

    private final AbonneDao abonneDao = new AbonneDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if ("/deconnexion".equals(req.getServletPath())) {
            HttpSession session = req.getSession(false);
            if (session != null) {
                session.invalidate();
            }
            resp.sendRedirect(req.getContextPath() + "/dvd");
            return;
        }
        req.getRequestDispatcher("/WEB-INF/jsp/connexion.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String email = req.getParameter("email");
        String motDePasse = req.getParameter("motDePasse");

        Abonne abonne = null;
        if (email != null && motDePasse != null) {
            abonne = abonneDao.findByEmailAndPassword(email.trim(), motDePasse);
        }

        if (abonne != null) {
            HttpSession session = req.getSession(true);
            session.setAttribute("abonne", abonne);
            resp.sendRedirect(req.getContextPath() + "/dvd");
        } else {
            req.setAttribute("erreur", "Identifiants invalides. Vérifiez votre email et votre mot de passe.");
            req.getRequestDispatcher("/WEB-INF/jsp/connexion.jsp").forward(req, resp);
        }
    }
}
