# Projet resa-me - Contexte Technique

## Stack
- **Backend**: Spring Boot (Java 17)
- **Frontend**: Angular + Tailwind CSS
- **Base de données**: PostgreSQL

## Vision produit
- Application à destination d'**associations** : prêt de matériel et de salles (ex: sono, vidéoprojecteur, salle des fêtes).
- Le **bénévole = ADMIN** gère tout : crée les comptes utilisateurs, gère le catalogue (Bookable/Group), valide les réservations.
- L'**utilisateur = USER** est créé par un admin (**pas d'inscription publique**). Il peut demander une réservation, qui n'est valide qu'après approbation de l'admin.
- Workflow d'une réservation : `PENDING` → `APPROVED` (admin) → `RETURNED` (admin) ; `PENDING` → `CANCELED` ; `PENDING`/`APPROVED` → `OVERDUE` (scheduler horaire).

## Règles produit décidées
1. **Une réservation = un seul Bookable** (avec une quantité). Pas de panier multi-items.
2. **Annulation** d'une résa `PENDING` : propriétaire ou ADMIN uniquement (fix à faire dans `BookService.cancelBook`).
3. **Pas de durée min/max, pas de limite de résas actives par user.** La seule contrainte est le stock : la quantité est décomptée **dès la création** (PENDING), donc une demande en attente bloque déjà le stock et apparaît indisponible. Durée choisie par l'utilisateur, validée par l'admin.
4. **Disponibilité** : endpoint `GET /api/bookables/{id}/availability?from=&to=` retournant les intervalles des résas actives (PENDING/APPROVED/OVERDUE) ; le front Angular affiche un **calendrier visuel** des dispos par bookable.
5. **Group = simple catégorie** (pas de restriction d'accès User↔Group).
6. **Pas de notifications** (mail) en V1.
7. **Pas de statut NO_SHOW** : si le matériel n'est pas retiré, l'admin passe la résa en RETURNED (libère le stock) ou laisse filer en OVERDUE.

## Modèle Logique de Données (MLD)

```
AppUser = (user_id INT, email VARCHAR(100), password VARCHAR(100), role VARCHAR(50), created_at DATETIME);
Group = (group_id INT, name VARCHAR(100), description VARCHAR(200), created_at DATETIME);
Bookable = (bookable_id INT, name VARCHAR(100), description VARCHAR(200), quantity INT, created_at DATETIME, #group_id);
book = (#user_id, #bookable_id, book_id INT, start_date DATETIME, end_date DATETIME, quantity_booked INT, status VARCHAR(50), created_at DATETIME);

```

## Entités

### AppUser
- **PK**: user_id (INT)
- Champs: email, password, role, created_at
- Rôle: Gestion des utilisateurs et authentication

### Bookable  
- **PK**: bookable_id (INT)
- Champs: name, description, quantity, created_at
- Rôle: Articles/ressources réservables (stock géré par quantity)

### Book
- **PK**: book_id (INT)
- **FK**: user_id → AppUser.user_id
- **FK**: bookable_id → Bookable.bookable_id
- Champs: start_date, end_date, quantity_booked, status, created_at
- Rôle: Réservations (relation N:M entre utilisateurs et ressources)

### Group
- **PK**: group_id (INT)
- Champs: name, description, created_at
- Rôle: Catégorisation des Bookable

## Architecture Backend

```
com/julius/resame/
├── config/          (Configuration Spring)
├── controller/      (REST API)
├── dto/             (Data Transfer Objects)
├── exception/       (Gestion des erreurs)
├── model/           (Entités JPA)
├── repository/      (Spring Data JPA)
└── service/         (Logique métier)
```

## Configuration
- `application.properties` **exclu du repo** (via `.gitignore`)
- Utiliser `application.properties.example` comme template

## Comportement attendu
- Guide uniquement : pas de code généré sans demande explicite.
- Réponses courtes. Explications sur demande.
- Bonnes pratiques Spring : layers, DTO, validation, security.

## Suivi migration DTO (en cours)

Suite à l'implémentation des DTO après les services, migration des services et tests pour utiliser les DTO au lieu des entités directement.

### DTO
- `AppUserRequest`, `AppUserResponse`, `AppUserUpdateRequest` ✅
- `BookRequest`, `BookResponse`, `BookUpdateRequest` ✅
- `BookableRequest`, `BookableResponse`, `BookableUpdateRequest` ✅
- `GroupRequest`, `GroupResponse`, `GroupUpdateRequest` ✅

### Services
| Fichier | Statut |
|---|---|
| `service/BookService.java` | ✅ migré |
| `service/AppUserService.java` | ✅ migré |
| `service/BookableService.java` | ⬜ à migrer (DTO BookableRequest/BookableResponse à créer) |
| `service/GroupService.java` | ⬜ à migrer (DTO GroupRequest/GroupResponse à créer) |

### Tests
| Fichier | Statut |
|---|---|
| `test/.../BookServiceTest.java` | ✅ migré (21 tests OK) |
| `test/.../AppUserServiceTest.java` | ✅ migré |

### Controllers
| Fichier | Statut |
|---|---|
| `controller/BookController.java` | ✅ migré |
| `controller/AppUserController.java` | ✅ |
| `controller/BookableController.java` | ⬜ à créer |
| `controller/GroupController.java` | ⬜ à créer |

## Reste à faire (roadmap)
1. `AppUserController` : `POST /api/users` (ADMIN only), `GET /api/users`, `GET /api/users/{id}`, `GET /api/users/email/{email}`, `PUT /api/users/{id}`, `DELETE /api/users/{id}`
2. Bookable : DTO (`BookableRequest`/`BookableResponse`/`BookableUpdateRequest`) → `BookableService` → `BookableController` → tests. Endpoints : CRUD + `GET /api/bookables?groupId=&name=` (recherche) + `GET /api/bookables/{id}/availability?from=&to=` (calendrier de dispo)
3. Group : DTO → `GroupService` → `GroupController` → tests
4. Sécurité : chaîne de filtres Spring Security + JWT dans `SecurityConfig` (aujourd'hui seul le bean `PasswordEncoder` existe) pour que `@AuthenticationPrincipal` fonctionne
5. `@ControllerAdvice` global pour traduire `IllegalArgumentException` en codes HTTP (400/403/404)
6. Fix sécurité : `BookService.cancelBook` ne vérifie pas que le demandeur est le propriétaire ou ADMIN (règle produit n°2)
7. Front Angular + Tailwind : calendrier de disponibilité par bookable (consomme l'endpoint availability)
8. README (règles produit + commandes)