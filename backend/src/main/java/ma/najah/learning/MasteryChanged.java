package ma.najah.learning;

import java.time.Instant;
import java.util.UUID;

/**
 * Publié par le module learning après chaque mise à jour de maîtrise.
 * Consommé par reporting (carte des lacunes, rapports parents).
 */
public record MasteryChanged(UUID studentId, UUID skillId, double previous, double current, Instant at) {

    public boolean becameMastered() {
        return !Bkt.isMastered(previous) && Bkt.isMastered(current);
    }
}
