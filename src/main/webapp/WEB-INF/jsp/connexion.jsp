<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>Médiathèque — Connexion</title>
    <style>
        body { font-family: Arial, sans-serif; margin: 2rem auto; max-width: 520px; color: #1f2937; background: #f9fafb; }
        h1 { color: #1e3a5f; margin-bottom: 0.5rem; }
        .card { background: #fff; border: 1px solid #e5e7eb; border-radius: 8px; padding: 1.5rem; margin-top: 1rem; box-shadow: 0 1px 3px rgba(0,0,0,0.05); }
        .field { margin-bottom: 1rem; }
        label { display: block; font-weight: bold; margin-bottom: 0.35rem; }
        input { width: 100%; padding: 0.55rem; border: 1px solid #d1d5db; border-radius: 6px; box-sizing: border-box; font-size: 0.95rem; }
        button { background: #1e3a5f; color: #fff; border: none; padding: 0.6rem 1.2rem; border-radius: 6px; font-size: 0.95rem; cursor: pointer; }
        button:hover { background: #152c49; }
        .alert-error { background: #fee2e2; color: #991b1b; padding: 0.75rem; border-radius: 6px; margin-bottom: 1rem; }
        .demo { margin-top: 1.25rem; padding: 0.85rem; background: #f3f4f6; border-radius: 6px; font-size: 0.9rem; color: #374151; }
        .nav { margin-top: 1rem; }
        a { color: #1e3a5f; }
    </style>
</head>
<body>
    <h1>Connexion abonné</h1>

    <div class="card">
        <c:if test="${not empty erreur}">
            <div class="alert-error"><c:out value="${erreur}"/></div>
        </c:if>

        <form method="post" action="${pageContext.request.contextPath}/connexion">
            <div class="field">
                <label for="email">Email</label>
                <input id="email" name="email" type="email" value="${param.email}" required placeholder="alice@mediatheque.fr"/>
            </div>
            <div class="field">
                <label for="motDePasse">Mot de passe</label>
                <input id="motDePasse" name="motDePasse" type="password" required placeholder="1234"/>
            </div>
            <button type="submit">Se connecter</button>
        </form>

        <div class="demo">
            <strong>Comptes de test :</strong><br/>
            Alice Martin : <code>alice@mediatheque.fr</code> / <code>1234</code><br/>
            Bob Dupont : <code>bob@mediatheque.fr</code> / <code>1234</code>
        </div>

        <div class="nav">
            <a href="${pageContext.request.contextPath}/dvd">Retour au catalogue</a>
        </div>
    </div>
</body>
</html>
