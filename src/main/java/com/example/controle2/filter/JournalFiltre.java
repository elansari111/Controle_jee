package com.example.controle2.filter;

import com.example.controle2.entity.Abonne;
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
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Filtre journalisant chaque requête HTTP entrante dans la console du serveur.
 */
@WebFilter("/*")
public class JournalFiltre implements Filter {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        long debut = System.currentTimeMillis();
        try {
            chain.doFilter(request, response);
        } finally {
            long dureeMs = System.currentTimeMillis() - debut;
            String uri = req.getRequestURI();
            String query = req.getQueryString();
            String cible = (query != null && !query.isEmpty()) ? uri + "?" + query : uri;

            HttpSession session = req.getSession(false);
            String utilisateur = "anonyme";
            if (session != null && session.getAttribute("abonne") instanceof Abonne abonne) {
                utilisateur = abonne.getEmail();
            }

            System.out.println("[JOURNAL] " + LocalDateTime.now().format(FORMATTER)
                    + " | " + req.getMethod() + " " + cible
                    + " | abonne=" + utilisateur
                    + " | status=" + resp.getStatus()
                    + " (" + dureeMs + " ms)");
        }
    }
}
