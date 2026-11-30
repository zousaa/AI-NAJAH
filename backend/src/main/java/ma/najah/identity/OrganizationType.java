package ma.najah.identity;

/** Les quatre portes d'entrée de Najah reposent sur ce type (ADR-005). */
public enum OrganizationType {
    /** École privée ou groupe scolaire sous licence. */
    SCHOOL,
    /** Centre de soutien partenaire. */
    CENTER,
    /** Professeur indépendant avec abonnement Professeur. */
    TEACHER,
    /** Organisation unique qui porte les classes virtuelles Najah des élèves individuels. */
    NAJAH_DIRECT
}
