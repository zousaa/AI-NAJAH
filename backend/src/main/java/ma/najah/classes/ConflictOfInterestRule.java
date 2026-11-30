package ma.najah.classes;

import java.util.Set;
import java.util.UUID;

/**
 * Un professeur ne peut pas faire payer, dans sa classe virtuelle, un élève dont il est
 * l'enseignant dans une classe réelle (note ministérielle sur les cours payants).
 */
public final class ConflictOfInterestRule {

    private ConflictOfInterestRule() {
    }

    /**
     * @param virtualClassTeacherId    professeur de la classe virtuelle payante
     * @param realClassTeacherIds      enseignants de l'élève dans ses classes réelles actives
     * @throws ConflictOfInterestException si le professeur enseigne déjà à l'élève en classe réelle
     */
    public static void check(UUID virtualClassTeacherId, Set<UUID> realClassTeacherIds) {
        if (virtualClassTeacherId != null && realClassTeacherIds.contains(virtualClassTeacherId)) {
            throw new ConflictOfInterestException(virtualClassTeacherId);
        }
    }
}
