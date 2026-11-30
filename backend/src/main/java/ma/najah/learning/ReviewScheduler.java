package ma.najah.learning;

import java.time.Instant;
import java.util.UUID;

/**
 * Planification des révisions espacées d'une compétence maîtrisée.
 * Implémentation prévue : adaptateur autour de java-fsrs (io.github.open-spaced-repetition:fsrs),
 * à écrire dans {@code ma.najah.learning.internal} (ADR-013).
 */
public interface ReviewScheduler {

    /** Note de rappel donnée par l'élève ou déduite de sa réponse. */
    enum Recall { AGAIN, HARD, GOOD, EASY }

    /**
     * @return date de la prochaine révision de la compétence pour cet élève
     */
    Instant nextReview(UUID studentId, UUID skillId, Recall recall, Instant reviewedAt);
}
