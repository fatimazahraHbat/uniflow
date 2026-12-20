# UniFlow - Plateforme de gestion des formations

![CI](https://github.com/fatimazahraHbat/uniflow/actions/workflows/ci.yml/badge.svg)

UniFlow est une API REST Spring Boot qui gère les **étudiants**, les **formations** et les **inscriptions**.
Projet final du module DevOps — Bachelor Génie Logiciel, EST Fès.

**Équipe :** Fatima Zahra Hbat et Fatima Zeroual — **Encadrant :** Pr. Omor

## Technologies

Java 21 · Spring Boot 4.2 · Spring Data JPA · PostgreSQL 16 · JUnit 5 · Cucumber · Selenium · springdoc-openapi (Swagger) · Docker · Docker Compose · Kubernetes (Minikube) · GitHub Actions

## Modèle de données

```mermaid
erDiagram
    ETUDIANT ||--o{ INSCRIPTION : "s'inscrit"
    FORMATION ||--o{ INSCRIPTION : "reçoit"
    ETUDIANT {
        Long id
        String nom
        String email "unique"
    }
    FORMATION {
        Long id
        String titre "unique"
        String description
        Integer dureeHeures "> 0"
    }
    INSCRIPTION {
        Long id
        LocalDate dateInscription
        StatutInscription statut "EN_COURS, VALIDEE, ANNULEE"
    }
```

Un étudiant ne peut pas être inscrit deux fois à la même formation (contrainte unique `etudiant_id, formation_id`).

## Architecture

```mermaid
flowchart LR
    Client[Client / Swagger UI] --> Web[UniFlow - Spring Boot :8080]
    Web --> DB[(PostgreSQL 16)]
    Dev[Développeur] -->|push / PR| GH[GitHub]
    GH --> CI[GitHub Actions]
    CI -->|tests| CI
    CI -->|image| GHCR[GHCR]
    GHCR --> K8S[Kubernetes / Minikube]
```

## API

| Méthode | URL | Description |
|---|---|---|
| GET | `/api/etudiants?nom=...` | Lister / rechercher les étudiants par nom |
| GET, PUT, DELETE | `/api/etudiants/{id}` | Consulter, modifier, supprimer un étudiant |
| POST | `/api/etudiants` | Créer un étudiant |
| GET | `/api/formations?titre=...` | Lister / rechercher les formations |
| GET, PUT, DELETE | `/api/formations/{id}` | Consulter, modifier, supprimer une formation |
| POST | `/api/formations` | Créer une formation |
| GET | `/api/formations/{id}/etudiants` | Étudiants inscrits à une formation |
| GET | `/api/inscriptions?etudiantId=&formationId=&statut=` | Lister / filtrer les inscriptions |
| POST | `/api/inscriptions` | Inscrire un étudiant (`{"etudiantId":1,"formationId":1}`) |
| PATCH | `/api/inscriptions/{id}/statut?statut=VALIDEE` | Changer le statut |
| DELETE | `/api/inscriptions/{id}` | Supprimer une inscription |

Documentation interactive : **http://localhost:8080/swagger-ui.html**

### Codes d'erreur

| Code | Cas |
|---|---|
| 400 | Données invalides, JSON illisible, paramètre invalide ou manquant |
| 404 | Étudiant, formation ou inscription introuvable |
| 409 | Email ou titre déjà utilisé, double inscription, suppression d'un élément lié |

Format : `{"message": "..."}`

## Lancer avec Docker Compose

```bash
cp .env.example .env        # puis modifier le mot de passe
docker compose up -d --build
docker compose ps
```

- Swagger : http://localhost:8080/swagger-ui.html
- Santé : http://localhost:8080/actuator/health/readiness

Commandes utiles :

```bash
docker compose logs web --tail 20     # logs
docker compose down                   # arrêt (les données restent dans le volume)
docker compose stop db                # simuler une panne : readiness passe à DOWN
docker compose start db               # réparation : readiness repasse à UP
```

## Lancer les tests

```bash
./mvnw test -Dtest='*RepositoryTest'   # tests des repositories (8)
./mvnw test -Dtest='UniflowApiTest'    # tests d'API MockMvc (7)
./mvnw test                            # tous les tests, dont Cucumber
```

## Déploiement Kubernetes

Voir [kubernetes/README.md](kubernetes/README.md) : déploiement Minikube, probes, PVC, diagnostic d'un pod en échec, mise à l'échelle et rolling update.

## Intégration continue

Pipeline `.github/workflows/ci.yml` :

1. Tests unitaires et d'intégration
2. Tests d'acceptation (API et interface)
3. Construction et publication de l'image sur GHCR (branche `main`)
4. Déploiement sur un Minikube éphémère et smoke tests (branche `main`)

## Organisation Git

- `main` : versions publiées (tags `vX.Y.Z`)
- `develop` : intégration
- `feature/UNIFLOW-n-...` et `docs/UNIFLOW-n-...` : une branche par tâche, fusionnée par Pull Request
- Aucun secret versionné : `.env` est ignoré, seul `.env.example` est publié

| Tâche