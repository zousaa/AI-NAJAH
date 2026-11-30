package ma.najah.learning;

/**
 * Mise à jour de la probabilité de maîtrise par Bayesian Knowledge Tracing standard
 * (Corbett et Anderson), appelée à chaque réponse d'élève.
 */
public final class Bkt {

    /** Seuil à partir duquel une compétence est considérée comme maîtrisée. */
    public static final double MASTERY_THRESHOLD = 0.95;

    private Bkt() {
    }

    /**
     * @param pKnown  probabilité de maîtrise avant la réponse
     * @param correct la réponse est-elle juste
     * @param params  paramètres de la compétence
     * @return probabilité de maîtrise après la réponse et l'opportunité d'apprentissage
     */
    public static double update(double pKnown, boolean correct, BktParams params) {
        if (Double.isNaN(pKnown) || pKnown < 0.0 || pKnown > 1.0) {
            throw new IllegalArgumentException("pKnown doit être compris entre 0 et 1 : " + pKnown);
        }
        double slip = params.pSlip();
        double guess = params.pGuess();

        double posterior;
        if (correct) {
            double numerator = pKnown * (1 - slip);
            posterior = numerator / (numerator + (1 - pKnown) * guess);
        } else {
            double numerator = pKnown * slip;
            posterior = numerator / (numerator + (1 - pKnown) * (1 - guess));
        }
        return posterior + (1 - posterior) * params.pLearn();
    }

    public static boolean isMastered(double pKnown) {
        return pKnown >= MASTERY_THRESHOLD;
    }
}
