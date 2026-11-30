# Décisions d'architecture (ADR)

Chaque décision structurante est consignée ici. Une décision n'est jamais effacée : si elle change, on ajoute une nouvelle ADR qui la remplace et on passe l'ancienne au statut « Remplacée ».

Format : contexte, décision, alternatives écartées, conséquences. Modèle : [`template.md`](template.md).

| N° | Décision | Statut |
| --- | --- | --- |
| 001 | Monolithe modulaire Spring Modulith | Acceptée |
| 002 | Service IA séparé en Python | Acceptée |
| 003 | PostgreSQL + pgvector | Acceptée |
| 004 | Multi-tenant par colonne + Row Level Security | Acceptée |
| 005 | Classe virtuelle Najah = classe ordinaire de l'organisation Najah Direct | Acceptée |
| 006 | Moteur adaptatif en Java, le LLM ne décide jamais du parcours | Acceptée |
| 007 | Hébergement au Maroc ; seul le LLM est externe, en texte pseudonymisé | Acceptée |
| 008 | LiveKit + Excalidraw auto-hébergés | Acceptée |
| 009 | Keycloak pour l'identité | Acceptée |
| 010 | Registre d'événements Spring Modulith plutôt que Kafka | Acceptée |
| 011 | Briques open source spécialisées plutôt qu'un LMS | Acceptée |
| 012 | Kill Bill pour la facturation à partir de la phase 2 | Proposée |
| 013 | BKT en Java calibré par pyBKT ; révisions par java-fsrs | Acceptée |
| 014 | MoulSot auto-hébergé pour la voix en darija | Proposée (test en phase 0) |
| 015 | OCR du marché au MVP, open source en plan B | Acceptée |

Le détail de chaque décision est dans [`decisions.md`](decisions.md).
