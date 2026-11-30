package ma.najah.teachers;

/**
 * Note globale d'un professeur sur 5.
 * Pondération : 40 % avis élèves et parents, 30 % progression mesurée,
 * 20 % fidélité (réinscription), 10 % fiabilité.
 * Les avis sont lissés par une moyenne bayésienne pour qu'un seul avis ne fasse pas basculer la note.
 */
public final class TeacherScore {

    /** Nombre d'avis « fictifs » à la moyenne de la plateforme ajoutés au lissage. */
    static final int PRIOR_WEIGHT = 10;

    private TeacherScore() {
    }

    /**
     * @param averageRating    moyenne brute des avis, de 1 à 5
     * @param ratingCount      nombre d'avis d'élèves payants
     * @param platformMean     moyenne des avis sur toute la plateforme, de 1 à 5
     * @param progression      progression mesurée des élèves, normalisée de 0 à 1
     * @param retention        taux de réinscription mensuel, de 0 à 1
     * @param reliability      fiabilité (ponctualité, annulations, délais), de 0 à 1
     * @return note globale de 0 à 5, arrondie au dixième
     */
    public static double compute(double averageRating, int ratingCount, double platformMean,
                                 double progression, double retention, double reliability) {
        if (ratingCount < 0) {
            throw new IllegalArgumentException("ratingCount négatif");
        }
        double smoothedRating = (PRIOR_WEIGHT * platformMean + ratingCount * averageRating)
                / (PRIOR_WEIGHT + ratingCount);
        double score = 0.40 * smoothedRating
                + 0.30 * clamp01(progression) * 5
                + 0.20 * clamp01(retention) * 5
                + 0.10 * clamp01(reliability) * 5;
        return Math.round(score * 10) / 10.0;
    }

    private static double clamp01(double value) {
        return Math.max(0.0, Math.min(1.0, value));
    }
}
