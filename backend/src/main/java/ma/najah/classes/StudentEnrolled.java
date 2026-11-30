package ma.najah.classes;

import java.util.UUID;

/** Publié quand un élève est inscrit (ou pré-inscrit en attente de paiement) dans une classe. */
public record StudentEnrolled(UUID enrollmentId, UUID classId, UUID studentId, EnrollmentStatus status) {
}
