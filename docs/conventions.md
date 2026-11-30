# Conventions de l'équipe

## Git

- Branche principale : `main`, protégée ; tout passe par une pull request relue.
- Branches : `feat/<sujet>`, `fix/<sujet>`, `chore/<sujet>`, `docs/<sujet>`.
- Messages de commit : format Conventional Commits, en français ou en anglais, un sujet par commit (`feat(classes): limite de places dynamique`).

## Code

- Backend : Java 21, packages `ma.najah.<module>`. Le code interne d'un module va dans un sous-package `internal` ; seul le package racine du module est visible des autres.
- Un module ne lit jamais les tables d'un autre module. Il appelle son API publique ou écoute ses événements.
- Les noms du domaine restent en anglais dans le code (`SchoolClass`, `Enrollment`) ; libellés et messages utilisateur en français et en arabe via les fichiers de traduction.
- Python : formatage `ruff format`, vérification `ruff check`, types annotés.
- TypeScript : mode strict.

## Données et sécurité

- Jamais de donnée d'identité d'élève dans un prompt LLM : identifiant pseudonyme uniquement.
- Jamais de secret dans le dépôt ; `.env.example` documente les variables.
- Toute nouvelle table métier porte `organization_id` et une politique RLS, sauf justification dans la PR.

## Adoption d'une brique open source

- Licence MIT, Apache 2.0, BSD ou LGPL pour ce qui est livré aux utilisateurs ; AGPL seulement pour l'outillage interne non modifié.
- Pour un modèle d'IA, vérifier la licence des poids et des données d'entraînement.
- Dépôt actif au cours des 12 derniers mois ; la brique reste derrière une interface interne.
- Toute adoption fait l'objet d'une ADR.
