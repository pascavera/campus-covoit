# Campus Covoit' — API REST de covoiturage étudiant

API REST sécurisée (Spring Boot 3 + Spring Security + JWT + JPA/H2) développée pour le projet
de fin de module Web JEE — Master 1, EPF Africa.

## 1. Prérequis

- Java 17 ou plus (JDK)
- Maven 3.8+ (ou le wrapper `./mvnw` si présent)
- Aucun service externe requis : la base de données est H2 en mémoire, recréée à chaque démarrage.

## 2. Lancer le projet

Depuis la racine du projet :

```bash
mvn spring-boot:run
```

ou, après un `mvn clean package` :

```bash
java -jar target/covoit-1.0.0.jar
```

L'application démarre sur **http://localhost:8080**.

Au démarrage, un jeu de données est automatiquement créé (voir `DataInitializer`) :
1 compte ADMIN, 3 comptes ÉTUDIANT, et 3 trajets de test.

## 3. Comptes de test

| Rôle      | Username | Mot de passe   |
|-----------|----------|----------------|
| ADMIN     | `admin`  | `Admin123!`    |
| ÉTUDIANT  | `awa`    | `Etudiant123!` |
| ÉTUDIANT  | `cheikh` | `Etudiant123!` |
| ÉTUDIANT  | `bineta` | `Etudiant123!` |

Awa est conductrice sur 2 trajets (Dakar→Thiès et Thiès→Dakar), Cheikh est conducteur sur un
trajet Dakar→Saint-Louis.

## 4. Tester l'API

### Option A — Swagger UI (recommandé)

Une fois l'application démarrée, ouvrez :

**http://localhost:8080/swagger-ui.html**

1. Testez `POST /auth/login` avec un compte de test pour obtenir un jeton JWT.
2. Cliquez sur le bouton **Authorize** (cadenas en haut à droite), collez le jeton (sans le mot
   "Bearer", Swagger l'ajoute automatiquement).
3. Toutes les routes protégées sont alors accessibles directement depuis l'interface.

### Option B — Fichier `covoit.http`

Le fichier `covoit.http` à la racine du projet contient tous les scénarios principaux (succès et
erreurs). Il est compatible avec l'extension **REST Client** de VS Code ou peut être importé tel
quel dans **IntelliJ IDEA / Postman**.

Ouvrez-le et exécutez les requêtes dans l'ordre : register/login d'abord, puis copiez le jeton
reçu dans la variable `@token` en haut du fichier.

### Option C — Console H2 (inspection de la base)

**http://localhost:8080/h2-console**

- JDBC URL : `jdbc:h2:mem:covoitdb`
- User : `sa`
- Password : *(vide)*

## 5. Architecture du projet

```
src/main/java/com/epfafrica/covoit/
├── config/        # SecurityConfig, OpenApiConfig, DataInitializer (jeu de données)
├── controller/     # Couche REST : reçoit les requêtes, délègue au service
├── dto/            # Objets d'entrée/sortie (jamais d'entité exposée directement)
├── entity/         # Entités JPA : Utilisateur, Trajet, Reservation, Avis (bonus)
├── exception/      # Exceptions métier + gestionnaire global (@RestControllerAdvice)
├── repository/     # Interfaces Spring Data JPA (query methods + @Query JPQL)
├── security/       # JWT (génération/validation), filtre, UserDetailsService
└── service/        # Toute la logique métier et les règles d'accès (ownership)
```

L'architecture respecte strictement la séparation **controller → service → repository** :
aucune requête en base ni logique métier dans les contrôleurs, injection par constructeur
partout (Lombok `@RequiredArgsConstructor`, pas de `@Autowired` sur les champs).

## 6. Règles métier implémentées

- Un conducteur ne peut pas réserver son propre trajet (409).
- Impossible de réserver un trajet `COMPLET`, `ANNULE`, ou déjà passé (409).
- Impossible d'avoir deux réservations `CONFIRMEE` actives sur le même trajet (409).
- Le nombre de places demandé est vérifié contre les places disponibles (409 si insuffisant).
- Une réservation décrémente `placesDisponibles` ; à 0, le trajet passe `COMPLET`.
- Annuler une réservation restitue les places ; si le trajet était `COMPLET`, il repasse `OUVERT`.
- Annuler un trajet (conducteur ou ADMIN) le passe `ANNULE` et annule en cascade toutes ses
  réservations confirmées.
- Seul le conducteur d'un trajet (ou un ADMIN) peut le modifier/supprimer (403 sinon).
- Seul le passager propriétaire d'une réservation (ou un ADMIN) peut l'annuler (403 sinon).
- Distinction stricte 401 (non connecté) vs 403 (connecté sans le droit) partout dans l'API.

## 7. Sécurité

- Mots de passe hachés avec **BCrypt**, jamais stockés ni renvoyés en clair.
- Authentification **JWT** (stateless, `SessionCreationPolicy.STATELESS`), filtre
  `JwtAuthenticationFilter` appliqué avant `UsernamePasswordAuthenticationFilter`.
- Autorisation par rôle (`ROLE_ETUDIANT` / `ROLE_ADMIN`) via `SecurityFilterChain` (lambda DSL)
  **et** sécurité par méthode (`@PreAuthorize` sur `AdminController`, bonus).
- Autorisation par propriété (ownership) vérifiée dans la couche service, pas dans le contrôleur.

> **Note de sécurité (projet pédagogique)** — La clé JWT, sa durée de validité et les comptes par
> défaut sont définis en clair dans `application.properties`, ce qui est volontairement toléré
> pour ce projet. En production, il faudrait : externaliser le secret JWT (variable
> d'environnement / vault), utiliser des mots de passe forts générés aléatoirement pour les
> comptes de démonstration (ou les supprimer), et forcer HTTPS de bout en bout.

## 8. Fonctionnalités bonus implémentées

- **Avis & notation** : entité `Avis`, endpoint `POST /api/trajets/{id}/avis` (un passager note
  le conducteur après un trajet passé), `GET /api/conducteurs/{id}/note-moyenne`.
- **Pagination et tri** sur `GET /api/trajets` (`?page=&taille=&tri=`).
- **Sécurité par méthode** : `@EnableMethodSecurity` + `@PreAuthorize("hasRole('ADMIN')")` sur
  `AdminController`, en plus des règles d'URL dans `SecurityConfig`.
- **Statistiques admin** : `GET /api/admin/stats` (nombre de trajets par statut, taux de
  remplissage moyen, top conducteurs).
- **Tests automatisés** (JUnit + MockMvc) dans `CovoitApplicationTests` couvrant
  l'inscription/connexion, les codes 401/403, et une règle de validation.

## 9. Documentation

- Swagger / OpenAPI : `http://localhost:8080/swagger-ui.html` (accès public, sans authentification
  préalable nécessaire pour consulter la documentation).
- Rapport complet (modèle de données, choix techniques, difficultés rencontrées) :
  `rapport_covoit.pdf`, fourni séparément dans le livrable.

## 10. Auteur

Projet individuel — NGOMET DIAUNY PASCAVERA, Master 1 Ingénierie Numérique, EPF Africa.
