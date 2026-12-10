# Projet 6 — Médiathèque : prêt de DVD

Application web Jakarta EE (Maven, WAR, WildFly) permettant la consultation d'un catalogue de DVD, la recherche par genre, l'authentification des abonnés et la gestion des prêts et retours selon les règles métier de la médiathèque.

## Prérequis techniques

- **Java** : JDK 17+ (`maven.compiler.release = 17`)
- **Build** : Apache Maven 3.9+ (ou `./mvnw`)
- **Serveur d'applications** : WildFly (`42.0.0.Final` testé) avec la datasource par défaut `java:jboss/datasources/ExampleDS` (H2)

## Architecture du projet

- **Entités JPA / JavaBeans** (`src/main/java/com/example/controle2/entity/`) :
  - `Dvd` : `id`, `titre`, `genre`, `realisateur`, `annee`, relation `@OneToOne` vers `Pret` (`isDisponible()`).
  - `Abonne` : `id`, `nom`, `email` (unique), `motDePasse`, relation `@OneToMany` vers `Pret`.
  - `Pret` : `id`, `datePret`, `@ManyToOne` vers `Abonne`, `@OneToOne(unique = true)` vers `Dvd`.
- **Couche DAO** (`src/main/java/com/example/controle2/dao/`) :
  - `JpaUtil` : gestion de `EntityManagerFactory` (`mediathequePU`), fermeture systématique de chaque `EntityManager` dans un bloc `finally`, et transactions explicites (`begin`, `commit`, `rollback`).
  - `DvdDao`, `AbonneDao`, `PretDao` : requêtes JPQL (`setParameter()`, `getSingleResult()`), transactions d'écriture avec `rollback()` en cas de violation métier, et retour par `find()` / `remove()`.
- **Initialisation** (`src/main/java/com/example/controle2/listener/AppInitListener.java`) :
  - `@WebListener` insérant 2 abonnés et 6 DVD au démarrage si la base H2 est vide.
- **Contrôleurs Servlets** (`src/main/java/com/example/controle2/servlet/`) :
  - `AccueilServlet` (`""`) : redirection vers `/dvd`.
  - `DvdServlet` (`GET /dvd`, `GET /dvd?genre=`) : affichage du catalogue et recherche par genre (`forward()` vers `dvd.jsp`).
  - `AuthServlet` (`GET/POST /connexion`, `GET /deconnexion`) : authentification via `HttpSession` et redirection `sendRedirect()` vers `/dvd`.
  - `PretServlet` (`POST /pret`, `GET /mes-prets`, `POST /retour`) : gestion des prêts/retours selon le pattern PRG (`sendRedirect()` vers `/mes-prets`, `forward()` vers `prets.jsp`).
- **Filtres** (`src/main/java/com/example/controle2/filter/`) :
  - `JournalFiltre` (`@WebFilter("/*")`) : journalisation des requêtes HTTP dans la console du serveur.
  - `AuthFiltre` (`@WebFilter({"/pret", "/mes-prets", "/retour"})`) : redirection vers `/connexion` si aucun abonné n'est connecté en session.
- **Vues JSP** (`src/main/webapp/WEB-INF/jsp/`) :
  - `dvd.jsp`, `connexion.jsp`, `prets.jsp` — écrites exclusivement en EL et JSTL (`jakarta.tags.core`), sans aucune scriptlet.

## Règles métier implémentées

1. **Exemplaire unique** : un DVD déjà prêté ne peut pas être réservé à nouveau (vérification transactionnelle avec `rollback()` et contrainte `unique` sur `pret.dvd_id`).
2. **Maximum 3 prêts en cours** : un abonné ne peut pas emprunter plus de 3 DVD simultanément (`PretDao.emprunter()` déclenche un `rollback()` au 4e emprunt).
3. **Retour** : le retour d'un DVD supprime l'enregistrement `Pret` (`find()` puis `remove()`), rendant immédiatement le DVD disponible pour un autre abonné.

## Compilation et déploiement

1. Compiler et générer l'archive WAR :
   ```bash
   mvn clean package
   ```
   Le fichier généré se trouve dans `target/Controle2-1.0-SNAPSHOT.war`.

2. Déployer sur WildFly (via IntelliJ `JBoss/WildFly 42.0.0.Final` ou en copiant le `.war` dans `standalone/deployments/`).

3. Accéder à l'application :
   - Catalogue : `http://localhost:8080/Controle2-1.0-SNAPSHOT/dvd`
   - Connexion : `http://localhost:8080/Controle2-1.0-SNAPSHOT/connexion`
   - Mes prêts : `http://localhost:8080/Controle2-1.0-SNAPSHOT/mes-prets`

## Comptes de test

| Abonné | Email | Mot de passe |
| :--- | :--- | :--- |
| Alice Martin | `alice@mediatheque.fr` | `1234` |
| Bob Dupont | `bob@mediatheque.fr` | `1234` |
