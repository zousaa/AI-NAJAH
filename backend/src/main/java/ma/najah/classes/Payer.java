package ma.najah.classes;

/** Qui paie l'inscription. */
public enum Payer {
    /** Licence établissement. */
    ORGANIZATION,
    /** Offre individuelle ou classe virtuelle payante. */
    PARENT,
    /** Offre Classe gratuite d'un enseignant. */
    NONE
}
