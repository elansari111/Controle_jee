package com.example.controle2.filter;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

/**
 * Filtre de garde protégeant les routes de prêt et de retour contre les accès non authentifiés.
 */
@WebFilter(urlPatterns = {"/pret", "/mes-prets", "/retour"})
public class AuthFiltre implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        HttpSession session = req.getSession(false);
        boolean connecte = (session != null && session.getAttribute("abonne") != null);

        if (!connecte) {
            System.out.println("[AUTH-FILTRE] Accès bloqué vers " + req.getRequestURI()
                    + " -> redirection vers /connexion");
            resp.sendRedirect(req.getContextPath() + "/connexion");
            return;
        }

        chain.doFilter(request, response);
    }
}
