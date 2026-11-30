# Décisions d'architecture — détail

## ADR-001 — Monolithe modulaire Spring Modulith

- Statut : Acceptée
- Contexte : équipe de 2 à 5 développeurs, besoin d'aller vite sans perdre la structure.
- Décision : un seul déployable Spring Boot, 11 modules dont les frontières sont vérifiées par `ModularityTests`.
- Alternatives écartées : microservices dès le départ (coût d'exploitation, transactions distribuées).
- Conséquences : un module ne sort en service séparé que s'il a une charge ou un cycle de vie propre.

## ADR-002 — Service IA séparé en Python

- Statut : Acceptée
- Décision : le service IA (FastAPI) porte le LLM, les prompts, la vérification, la voix, l'OCR et le calibrage BKT.
- Alternatives écartées : IA dans le backend Java (écosystème IA moins riche).
- Conséquences : contrat d'API interne versionné entre backend et service IA ; le backend reste le seul point d'entrée des apps.

## ADR-003 — PostgreSQL + pgvector

- Statut : Acceptée
- Décision : un seul moteur pour les données métier, la Row Level Security et la recherche vectorielle du RAG.
- Alternatives écartées : base vectorielle dédiée (un composant de plus à opérer pour un volume modéré).

## ADR-004 — Multi-tenant par colonne + Row Level Security

- Statut : Acceptée
- Décision : `organization_id` sur les tables métier, filtré par l'application et, en seconde barrière, par des politiques RLS.
- Alternatives écartées : un schéma par établissement (des milliers de petites organisations, un élève dans plusieurs organisations).

## ADR-005 — Classe virtuelle Najah = classe ordinaire

- Statut : Acceptée
- Décision : un élève sans école cliente est inscrit dans une classe `VIRTUAL` de l'organisation Najah Direct ; un professeur indépendant a sa propre organisation `TEACHER`.
- Conséquences : un seul modèle et les mêmes outils pour l'établissement, la classe d'enseignant, l'élève individuel et l'abonnement Professeur.

## ADR-006 — Moteur adaptatif en Java, LLM non décideur

- Statut : Acceptée
- Décision : le module `learning` calcule la maîtrise et choisit les exercices ; le LLM explique et corrige.
- Conséquences : comportement explicable aux parents et testable ; coût IA maîtrisé.

## ADR-007 — Hébergement au Maroc

- Statut : Acceptée
- Contexte : loi 09-08, transferts hors Maroc soumis à autorisation de la CNDP à défaut de pays adéquat ; utilisateurs mineurs.
- Décision : base, fichiers, voix et modèles open source hébergés au Maroc ; seul le LLM externe reçoit du texte pseudonymisé.

## ADR-008 — LiveKit + Excalidraw auto-hébergés

- Statut : Acceptée
- Décision : visio WebRTC LiveKit et tableau blanc Excalidraw ; BigBlueButton en alternative.
- Conséquences : enregistrements de séances de mineurs stockés au Maroc.

## ADR-009 — Keycloak

- Statut : Acceptée
- Décision : OIDC via Keycloak, MFA pour professeurs et admins.
- Conséquences : un composant de plus à opérer, en échange des comptes multi-rôles, des comptes enfants et du SSO futur des écoles.

## ADR-010 — Registre d'événements Spring Modulith

- Statut : Acceptée
- Décision : les événements entre modules sont publiés via Spring Modulith avec persistance JPA (équivalent outbox), sans Kafka.
- Conséquences : à réévaluer au-delà de 50 000 élèves.

## ADR-011 — Briques open source plutôt qu'un LMS

- Statut : Acceptée
- Décision : pas de Moodle ni d'Open edX ; on assemble Keycloak, LiveKit, Excalidraw, Kill Bill, java-fsrs, pyBKT, SymPy et on construit le métier.
- Conséquences : le graphe de compétences, les classes et places, la notation des professeurs et les rapports restent du code Najah.

## ADR-012 — Kill Bill pour la facturation

- Statut : Proposée (décision finale en phase 2)
- Décision : Kill Bill gère le cycle de facturation ; un plugin de paiement CMI est à écrire. En phase 1, des tables `billing` simples suffisent.
- À surveiller : effort du plugin CMI comparé à une facturation codée à la main.

## ADR-013 — BKT en Java, calibrage pyBKT, révisions java-fsrs

- Statut : Acceptée
- Décision : mise à jour BKT en Java à chaque réponse ; paramètres estimés chaque nuit par pyBKT dans le service IA ; planification des révisions par java-fsrs.

## ADR-014 — MoulSot pour la voix en darija

- Statut : Proposée
- Décision : modèle MoulSot v0.3 auto-hébergé, sous réserve d'un test sur 200 enregistrements d'élèves et de la vérification de la licence des poids.

## ADR-015 — OCR du marché au MVP

- Statut : Acceptée
- Décision : service OCR mathématique du marché pour les énoncés complets ; pix2tex et surya en plan B auto-hébergé (pix2tex ne lit bien que les équations isolées).
