package com.example.controle2.servlet;

import com.example.controle2.dao.PretDao;
import com.example.controle2.entity.Abonne;
import com.example.controle2.entity.Pret;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.List;

/**
 * Contrôleur gérant les prêts (POST /pret), la consultation (GET /mes-prets) et les retours (POST /retour).
 */
@WebServlet({"/pret", "/mes-prets", "/retour"})
public class PretServlet extends HttpServlet {

    private final PretDao pretDao = new PretDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        Abonne abonne = getConnectedAbonne(session);
        if (abonne == null) {
            resp.sendRedirect(req.getContextPath() + "/connexion");
            return;
        }

        transferFlashMessage(session, req, "flashSucces");
        transferFlashMessage(session, req, "flashErreur");

        List<Pret> prets = pretDao.findByAbonne(abonne.getId());
        req.setAttribute("prets", prets);
        req.getRequestDispatcher("/WEB-INF/jsp/prets.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        Abonne abonne = getConnectedAbonne(session);
        if (abonne == null) {
            resp.sendRedirect(req.getContextPath() + "/connexion");
            return;
        }

        String path = req.getServletPath();
        if ("/pret".equals(path)) {
            handleEmprunt(req, session, abonne);
        } else if ("/retour".equals(path)) {
            handleRetour(req, session, abonne);
        }
        resp.sendRedirect(req.getContextPath() + "/mes-prets");
    }

    private void handleEmprunt(HttpServletRequest req, HttpSession session, Abonne abonne) {
        try {
            Long dvdId = Long.parseLong(req.getParameter("dvdId"));
            pretDao.emprunter(abonne.getId(), dvdId);
            session.setAttribute("flashSucces", "Le DVD a bien été emprunté.");
        } catch (NumberFormatException e) {
            session.setAttribute("flashErreur", "Identifiant de DVD invalide.");
        } catch (IllegalStateException | IllegalArgumentException e) {
            session.setAttribute("flashErreur", e.getMessage());
        }
    }

    private void handleRetour(HttpServletRequest req, HttpSession session, Abonne abonne) {
        try {
            Long pretId = Long.parseLong(req.getParameter("pretId"));
            boolean ok = pretDao.retourner(pretId, abonne.getId());
            if (ok) {
                session.setAttribute("flashSucces", "Le DVD a été retourné et redevient disponible.");
            } else {
                session.setAttribute("flashErreur", "Prêt introuvable ou non autorisé.");
            }
        } catch (NumberFormatException e) {
            session.setAttribute("flashErreur", "Identifiant de prêt invalide.");
        }
    }

    private Abonne getConnectedAbonne(HttpSession session) {
        if (session == null) {
            return null;
        }
        Object obj = session.getAttribute("abonne");
        return (obj instanceof Abonne) ? (Abonne) obj : null;
    }

    private void transferFlashMessage(HttpSession session, HttpServletRequest req, String key) {
        Object value = session.getAttribute(key);
        if (value != null) {
            req.setAttribute(key, value);
            session.removeAttribute(key);
        }
    }
}
