/**
 * Conversations avec le tuteur IA : quotas par offre, étape d'indice, règle
 * « solution complète après 3 tentatives », escalade vers un professeur.
 * Les appels au modèle passent par le service IA, jamais directement.
 */
@org.springframework.modulith.ApplicationModule(displayName = "Tutorat IA")
package ma.najah.tutoring;
