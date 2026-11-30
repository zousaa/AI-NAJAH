# Architecture — résumé

Document de référence complet (schémas, sécurité, infrastructure, feuille de route) : « Najah AI Hub — Document d'architecture technique », tenu à jour par l'équipe. Ce fichier en garde l'essentiel à côté du code.

## Vue d'ensemble

- **Backend** : un seul déployable Spring Boot 4 / Java 21, découpé en 11 modules Spring Modulith.
- **Service IA** : FastAPI (Python). Passerelle LLM, prompts versionnés, RAG, vérification SymPy, calibrage pyBKT, voix (MoulSot) et OCR de plan B.
- **Données** : PostgreSQL 16 + pgvector, multi-tenant par colonne `organization_id` + Row Level Security.
- **Identité** : Keycloak (OIDC). **Visio** : LiveKit + Excalidraw. **Facturation** : Kill Bill à partir de la phase 2.
- **Hébergement** : Kubernetes dans un cloud situé au Maroc. Seul le LLM est externe (texte pseudonymisé).

## Modules du backend

| Module | Responsabilité | Publie |
| --- | --- | --- |
| `identity` | Comptes, rôles, liens parent-enfant, consentements, organisations | `UserRegistered`, `ConsentGiven` |
| `catalog` | Programme marocain : niveaux, filières, compétences, items | `ItemPublished` |
| `learning` | Maîtrise (BKT), plan, révisions (FSRS), diagnostic | `MasteryChanged`, `DropoutRiskDetected` |
| `tutoring` | Conversations avec le tuteur IA, quotas, escalade | `TutorEscalated` |
| `classes` | Classes réelles et virtuelles, inscriptions, places | `StudentEnrolled`, `SeatReleased` |
| `sessions` | Séances en direct, présences, replays | `SessionCompleted`, `StudentAbsent` |
| `assessment` | Devoirs, contrôles, examens blancs, corrections | `SubmissionGraded` |
| `teachers` | Profils, vérification, paliers, notation | `TeacherScoreUpdated` |
| `billing` | Offres, abonnements, licences, commissions, versements | `PaymentConfirmed`, `SubscriptionExpired` |
| `reporting` | Rapports parents et établissements, notifications | `ReportPublished` |
| `moderation` | Avis, signalements, contournements, support | `ContentFlagged` |

Les événements sont persistés par le registre de publication de Spring Modulith (équivalent d'une outbox) dans la même transaction.

## Modèle de données cœur

Toute classe appartient à une organisation ; tout élève est inscrit dans une classe. Un élève sans école cliente est inscrit dans une classe `VIRTUAL` de l'organisation **Najah Direct**. Un professeur indépendant possède sa propre organisation de type `TEACHER`. La maîtrise est rattachée à l'élève, pas à la classe. Schéma initial : `backend/src/main/resources/db/migration/V1__core_schema.sql`.

## Règles métier codées dès le squelette

- Limite de places d'une classe virtuelle = places du palier du professeur, +20 % si sa note est au moins 4,6, réduite si elle passe sous 3,8 (`classes.SeatPolicy`).
- Un professeur ne peut pas inscrire dans sa classe payante un élève dont il est l'enseignant dans une classe réelle (`classes.ConflictOfInterestRule`).
- Note du professeur : 40 % avis, 30 % progression mesurée, 20 % fidélité, 10 % fiabilité, avec moyenne bayésienne (`teachers.TeacherScore`).
- Mise à jour de la maîtrise par Bayesian Knowledge Tracing à chaque réponse (`learning.Bkt`).
