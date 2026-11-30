/**
 * Offres, abonnements (élève, classe, établissement, professeur), licences, commissions,
 * versements aux professeurs. Seul module qui parle aux prestataires de paiement.
 * Kill Bill prendra en charge le cycle de facturation en phase 2 (ADR-012).
 */
@org.springframework.modulith.ApplicationModule(displayName = "Facturation")
package ma.najah.billing;
