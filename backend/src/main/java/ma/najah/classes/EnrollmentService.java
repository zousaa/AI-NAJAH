package ma.najah.classes;

import java.util.EnumSet;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.UUID;
import ma.najah.classes.internal.Enrollment;
import ma.najah.classes.internal.EnrollmentRepository;
import ma.najah.classes.internal.SchoolClass;
import ma.najah.classes.internal.SchoolClassRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Inscription d'un élève dans une classe, réelle ou virtuelle.
 * Une inscription payante reste en attente jusqu'à l'événement PaymentConfirmed du module billing.
 */
@Service
public class EnrollmentService {

    private static final Set<EnrollmentStatus> OCCUPYING_A_SEAT =
            EnumSet.of(EnrollmentStatus.ACTIVE, EnrollmentStatus.PENDING_PAYMENT);

    private final SchoolClassRepository classes;
    private final EnrollmentRepository enrollments;
    private final ApplicationEventPublisher events;

    public EnrollmentService(SchoolClassRepository classes, EnrollmentRepository enrollments,
                             ApplicationEventPublisher events) {
        this.classes = classes;
        this.enrollments = enrollments;
        this.events = events;
    }

    @Transactional
    public UUID enroll(UUID classId, UUID studentId, Payer payer) {
        SchoolClass schoolClass = classes.findById(classId)
                .orElseThrow(() -> new NoSuchElementException("Classe inconnue : " + classId));

        if (enrollments.existsByClassIdAndStudentIdAndStatusIn(classId, studentId, OCCUPYING_A_SEAT)) {
            throw new IllegalStateException("L'élève est déjà inscrit dans cette classe");
        }

        if (schoolClass.getKind() == ClassKind.VIRTUAL && payer == Payer.PARENT) {
            Set<UUID> realClassTeachers = enrollments.findTeacherIdsOfStudent(
                    studentId, ClassKind.REAL, EnrollmentStatus.ACTIVE);
            ConflictOfInterestRule.check(schoolClass.getTeacherId(), realClassTeachers);
        }

        long occupied = enrollments.countByClassIdAndStatusIn(classId, OCCUPYING_A_SEAT);
        if (occupied >= schoolClass.getSeatLimit()) {
            throw new ClassFullException(classId);
        }

        EnrollmentStatus status = payer == Payer.PARENT
                ? EnrollmentStatus.PENDING_PAYMENT
                : EnrollmentStatus.ACTIVE;
        Enrollment enrollment = enrollments.save(new Enrollment(
                UUID.randomUUID(), schoolClass.getOrganizationId(), classId, studentId, status, payer));

        events.publishEvent(new StudentEnrolled(enrollment.getId(), classId, studentId, status));
        return enrollment.getId();
    }
}
