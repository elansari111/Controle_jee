<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>Médiathèque — Catalogue des DVD</title>
    <style>
        body { font-family: Arial, sans-serif; margin: 2rem auto; max-width: 960px; color: #1f2937; background: #f9fafb; }
        .topbar { display: flex; justify-content: space-between; align-items: center; flex-wrap: wrap; gap: 1rem; }
        h1 { color: #1e3a5f; margin: 0; }
        .nav { display: flex; gap: 0.75rem; align-items: center; }
        .card { background: #fff; border: 1px solid #e5e7eb; border-radius: 8px; padding: 1.5rem; margin-top: 1rem; box-shadow: 0 1px 3px rgba(0,0,0,0.05); }
        form.search { display: flex; gap: 0.75rem; align-items: center; flex-wrap: wrap; }
        select, button, a.btn { padding: 0.5rem 0.9rem; border-radius: 6px; font-size: 0.95rem; }
        select { border: 1px solid #d1d5db; background: #fff; }
        button { background: #1e3a5f; color: #fff; border: none; cursor: pointer; }
        button:hover { background: #152c49; }
        button.btn-borrow { background: #0f766e; }
        button.btn-borrow:hover { background: #115e59; }
        a.btn { text-decoration: none; background: #e5e7eb; color: #1f2937; }
        a.btn-primary { background: #1e3a5f; color: #fff; }
        table { width: 100%; border-collapse: collapse; margin-top: 1rem; }
        th, td { padding: 0.75rem; border-bottom: 1px solid #e5e7eb; text-align: left; }
        th { background: #f3f4f6; color: #374151; }
        .badge { display: inline-block; padding: 0.2rem 0.6rem; border-radius: 999px; font-size: 0.85rem; font-weight: bold; }
        .dispo { background: #dcfce7; color: #166534; }
        .indispo { background: #fee2e2; color: #991b1b; }
        .info { margin-top: 0.75rem; color: #4b5563; font-size: 0.95rem; }
    </style>
</head>
<body>
    <div class="topbar">
        <h1>Médiathèque — Catalogue des DVD</h1>
        <div class="nav">
            <c:choose>
                <c:when test="${not empty sessionScope.abonne}">
                    <span>Connecté : <strong><c:out value="${sessionScope.abonne.nom}"/></strong></span>
                    <a class="btn btn-primary" href="${pageContext.request.contextPath}/mes-prets">Mes prêts</a>
                    <a class="btn" href="${pageContext.request.contextPath}/deconnexion">Déconnexion</a>
                </c:when>
                <c:otherwise>
                    <a class="btn btn-primary" href="${pageContext.request.contextPath}/connexion">Connexion</a>
                </c:otherwise>
            </c:choose>
        </div>
    </div>

    <div class="card">
        <form class="search" method="get" action="${pageContext.request.contextPath}/dvd">
            <label for="genre"><strong>Filtrer par genre :</strong></label>
            <select id="genre" name="genre">
                <option value="">-- Tous les genres --</option>
                <c:forEach var="g" items="${genres}">
                    <option value="${g}" ${param.genre eq g ? 'selected' : ''}>
                        <c:out value="${g}"/>
                    </option>
                </c:forEach>
            </select>
            <button type="submit">Rechercher</button>
            <a class="btn" href="${pageContext.request.contextPath}/dvd">Tout afficher</a>
        </form>

        <c:if test="${not empty param.genre}">
            <p class="info">Résultats pour le genre : <strong><c:out value="${param.genre}"/></strong></p>
        </c:if>

        <c:choose>
            <c:when test="${empty dvds}">
                <p class="info">Aucun DVD trouvé pour ce critère.</p>
            </c:when>
            <c:otherwise>
                <table>
                    <thead>
                        <tr>
                            <th>Titre</th>
                            <th>Genre</th>
                            <th>Réalisateur</th>
                            <th>Année</th>
                            <th>Statut</th>
                            <th>Action</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="dvd" items="${dvds}">
                            <tr>
                                <td><c:out value="${dvd.titre}"/></td>
                                <td><c:out value="${dvd.genre}"/></td>
                                <td><c:out value="${dvd.realisateur}"/></td>
                                <td><c:out value="${dvd.annee}"/></td>
                                <td>
                                    <c:choose>
                                        <c:when test="${dvd.disponible}">
                                            <span class="badge dispo">Disponible</span>
                                        </c:when>
                                        <c:otherwise>
                                            <span class="badge indispo">Déjà prêté</span>
                                        </c:otherwise>
                                    </c:choose>
                                </td>
                                <td>
                                    <c:choose>
                                        <c:when test="${dvd.disponible and not empty sessionScope.abonne}">
                                            <form method="post" action="${pageContext.request.contextPath}/pret">
                                                <input type="hidden" name="dvdId" value="${dvd.id}"/>
                                                <button class="btn-borrow" type="submit">Emprunter</button>
                                            </form>
                                        </c:when>
                                        <c:when test="${dvd.disponible}">
                                            <a class="btn" href="${pageContext.request.contextPath}/connexion">Se connecter</a>
                                        </c:when>
                                        <c:otherwise>
                                            <span>Indisponible</span>
                                        </c:otherwise>
                                    </c:choose>
                                </td>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>
            </c:otherwise>
        </c:choose>
    </div>
</body>
</html>
