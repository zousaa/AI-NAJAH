# Najah AI Hub

Plateforme hybride marocaine de soutien scolaire : IA pédagogique, professeurs vérifiés, classes virtuelles et centres partenaires.

> Statut : squelette initial (phase 0). L'architecture de référence est décrite dans [`docs/architecture.md`](docs/architecture.md) et les décisions dans [`docs/adr/`](docs/adr/).

## Structure du dépôt

| Dossier | Contenu | Stack |
| --- | --- | --- |
| `backend/` | Monolithe modulaire : 11 modules métier | Java 21, Spring Boot 4, Spring Modulith, PostgreSQL |
| `ai-service/` | Tuteur IA, vérification des calculs, calibrage BKT, voix et OCR | Python 3.12+, FastAPI, SymPy, pyBKT |
| `web/` | Espaces élève, parent, professeur, établissement, back-office | React, TypeScript, Vite |
| `mobile/` | Application élève et parent (Android d'abord) | React Native, Expo |
| `infra/` | Environnement local, realm Keycloak, chart Helm | Docker Compose, Helm |
| `docs/` | Architecture, décisions (ADR), conventions | Markdown |

## Démarrage local

Prérequis : Docker, Java 21, Maven 3.9+, Node 20+, Python 3.12+.

```bash
# 1. Services d'infrastructure : PostgreSQL + pgvector, Keycloak, Valkey, MinIO, LiveKit
docker compose -f infra/docker-compose.yml up -d

# 2. Backend (port 8080)
cd backend && mvn spring-boot:run

# 3. Service IA (port 8000)
cd ai-service && python -m venv .venv && . .venv/bin/activate \
  && pip install -e ".[dev]" && uvicorn app.main:app --reload

# 4. Web (port 5173)
cd web && npm install && npm run dev
```

Comptes de développement Keycloak (realm `najah`) : `admin-dev` / `admin-dev`, `prof-dev` / `prof-dev`, `eleve-dev` / `eleve-dev`. Ne jamais réutiliser ces comptes hors du poste local.

## Modules du backend

`identity` · `catalog` · `learning` · `tutoring` · `classes` · `sessions` · `assessment` · `teachers` · `billing` · `reporting` · `moderation`

Les règles de dépendance entre modules sont vérifiées par `ModularityTests` (Spring Modulith). Un module ne lit jamais les tables d'un autre : il passe par son API ou par des événements.

## Briques open source utilisées

Keycloak, LiveKit, Excalidraw, Kill Bill (phase 2), java-fsrs, pyBKT, SymPy, MoulSot (voix darija, phase 3), pix2tex (plan B OCR). Règles d'adoption : [`docs/conventions.md`](docs/conventions.md).

## Conformité

Données hébergées au Maroc (loi 09-08). Seul le LLM est un service externe, et il ne reçoit que du texte pseudonymisé. Voir l'ADR-007.
