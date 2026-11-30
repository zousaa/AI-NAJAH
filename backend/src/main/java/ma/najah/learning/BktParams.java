package ma.najah.learning;

/**
 * Paramètres du Bayesian Knowledge Tracing pour une compétence.
 * Valeurs par défaut au lancement, puis estimées chaque nuit par pyBKT (ADR-013).
 *
 * @param pInit  probabilité que la compétence soit déjà maîtrisée avant toute pratique
 * @param pLearn probabilité de passer de « non maîtrisée » à « maîtrisée » après une opportunité
 * @param pSlip  probabilité de se tromper alors que la compétence est maîtrisée
 * @param pGuess probabilité de réussir alors que la compétence n'est pas maîtrisée
 */
public record BktParams(double pInit, double pLearn, double pSlip, double pGuess) {

    public static final BktParams DEFAULT = new BktParams(0.20, 0.15, 0.10, 0.20);

    public BktParams {
        requireProbability("pInit", pInit);
        requireProbability("pLearn", pLearn);
        requireProbability("pSlip", pSlip);
        requireProbability("pGuess", pGuess);
        if (pSlip + pGuess >= 1.0) {
            throw new IllegalArgumentException("pSlip + pGuess doit rester < 1 pour que le modèle soit identifiable");
        }
    }

    private static void requireProbability(String name, double value) {
        if (Double.isNaN(value) || value < 0.0 || value > 1.0) {
            throw new IllegalArgumentException(name + " doit être compris entre 0 et 1 : " + value);
        }
    }
}
