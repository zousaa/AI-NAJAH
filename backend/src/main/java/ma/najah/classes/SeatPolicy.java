package ma.najah.classes;

import ma.najah.teachers.TeacherTier;

/**
 * Limite de places d'une classe virtuelle, calculée à partir du palier et de la note du professeur.
 * Jamais saisie à la main.
 */
public final class SeatPolicy {

    /** La note n'influe sur les places qu'à partir de ce nombre d'avis. */
    static final int MIN_RATINGS_FOR_ADJUSTMENT = 10;

    private SeatPolicy() {
    }

    public static int seatLimit(TeacherTier tier, double score, int ratingCount) {
        int base = tier.baseSeatsPerClass();
        if (ratingCount < MIN_RATINGS_FOR_ADJUSTMENT) {
            return base;
        }
        if (score >= 4.6) {
            return (int) Math.ceil(base * 1.2);
        }
        if (score < 3.8) {
            return (int) Math.floor(base * 0.8);
        }
        return base;
    }

    /**
     * Une classe se ferme aux nouvelles inscriptions si la note reste sous 3,5 pendant 2 mois.
     */
    public static boolean acceptsNewEnrollments(double score, int consecutiveMonthsBelowThreshold) {
        return !(score < 3.5 && consecutiveMonthsBelowThreshold >= 2);
    }
}
