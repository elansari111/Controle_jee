<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>Médiathèque — Mes prêts</title>
    <style>
        body { font-family: Arial, sans-serif; margin: 2rem auto; max-width: 960px; color: #1f2937; background: #f9fafb; }
        .topbar { display: flex; justify-content: space-between; align-items: center; flex-wrap: wrap; gap: 1rem; }
        h1 { color: #1e3a5f; margin: 0; }
        .nav { display: flex; gap: 0.75rem; align-items: center; }
        a.btn, button { padding: 0.5rem 0.9rem; border-radius: 6px; font-size: 0.95rem; text-decoration: none; border: none; cursor: pointer; }
        a.btn { background: #e5e7eb; color: #1f2937; }
        a.btn-primary { background: #1e3a5f; color: #fff; }
        button.btn-return { background: #b91c1c; color: #fff; }
        button.btn-return:hover { background: #991b1b; }
        .card { background: #fff; border: 1px solid #e5e7eb; border-radius: 8px; padding: 1.5rem; margin-top: 1rem; box-shadow: 0 1px 3px rgba(0,0,0,0.05); }
        .alert-success { background: #dcfce7; color: #166534; padding: 0.75rem; border-radius: 6px; margin-bottom: 1rem; }
        .alert-error { background: #fee2e2; color: #991b1b; padding: 0.75rem; border-radius: 6px; margin-bottom: 1rem; }
        table { width: 100%; border-collapse: collapse; margin-top: 1rem; }
        th, td { padding: 0.75rem; border-bottom: 1px solid #e5e7eb; text-align: left; }
        th { background: #f3f4f6; color: #374151; }
    </style>
</head>
<body>
    <div class="topbar">
        <h1>Mes prêts en cours</h1>
        <div class="nav">
            <c:if test="${not empty sessionScope.abonne}">
                <span>Abonné : <strong><c:out value="${sessionScope.abonne.nom}"/></strong></span>
            </c:if>
            <a class="btn btn-primary" href="${pageContext.request.contextPath}/dvd">Catalogue des DVD</a>
            <a class="btn" href="${pageContext.request.contextPath}/deconnexion">Déconnexion</a>
        </div>
    </div>

    <div class="card">
        <c:if test="${not empty flashSucces}">
            <div class="alert-success"><c:out value="${flashSucces}"/></div>
        </c:if>
        <c:if test="${not empty flashErreur}">
            <div class="alert-error"><c:out value="${flashErreur}"/></div>
        </c:if>

        <p>Nombre de prêts actifs : <strong><c:out value="${prets.size()}"/> / 3</strong></p>

        <c:if test="${empty prets}">
            <p>Vous n'avez aucun prêt en cours.</p>
        </c:if>

        <c:if test="${not empty prets}">
            <table>
                <thead>
                    <tr>
                        <th>Titre du DVD</th>
                        <th>Genre</th>
                        <th>Date du prêt</th>
                        <th>Action</th>
                    </tr>
                </thead>
                <tbody>
                    <c:forEach var="pret" items="${prets}">
                        <tr>
                            <td><c:out value="${pret.dvd.titre}"/></td>
                            <td><c:out value="${pret.dvd.genre}"/></td>
                            <td><c:out value="${pret.datePret}"/></td>
                            <td>
                                <form method="post" action="${pageContext.request.contextPath}/retour">
                                    <input type="hidden" name="pretId" value="${pret.id}"/>
                                    <button class="btn-return" type="submit">Retourner</button>
                                </form>
                            </td>
                        </tr>
                    </c:forEach>
                </tbody>
            </table>
        </c:if>
    </div>
</body>
</html>
