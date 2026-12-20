# UniFlow - Plateforme de gestion des formations

![CI](https://github.com/fatimazahraHbat/gestion-etudiants/actions/workflows/ci.yml/badge.svg)

API REST Spring Boot de gestion des étudiants, avec PostgreSQL et Docker Compose.

## Lancer l'application
```bash
docker compose up --build -d
```
Puis ouvrir http://localhost:8080

## Lancer les tests
```bash
./mvnw test
```

## Tests automatisés
- Tests d'intégration JUnit 5 (base H2 en mémoire)
- Tests d'acceptation de l'API avec Cucumber
- Tests d'interface avec Selenium (Chrome headless)
- Pipeline CI GitHub Actions : unit → acceptance