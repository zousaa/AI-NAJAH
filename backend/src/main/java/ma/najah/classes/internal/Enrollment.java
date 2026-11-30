package ma.najah.classes.internal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;
import ma.najah.classes.EnrollmentStatus;
import ma.najah.classes.Payer;

@Entity
@Table(name = "enrollments")
public class Enrollment {

    @Id
    private UUID id;

    @Column(name = "organization_id", nullable = false)
    private UUID organizationId;

    @Column(name = "class_id", nullable = false)
    private UUID classId;

    @Column(name = "student_id", nullable = false)
    private UUID studentId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 24)
    private EnrollmentStatus status;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private Payer payer;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected Enrollment() {
        // JPA
    }

    public Enrollment(UUID id, UUID organizationId, UUID classId, UUID studentId,
                      EnrollmentStatus status, Payer payer) {
        this.id = id;
        this.organizationId = organizationId;
        this.classId = classId;
        this.studentId = studentId;
        this.status = status;
        this.payer = payer;
        this.createdAt = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public UUID getClassId() {
        return classId;
    }

    public UUID getStudentId() {
        return studentId;
    }

    public EnrollmentStatus getStatus() {
        return status;
    }

    public void activate() {
        this.status = EnrollmentStatus.ACTIVE;
    }
}
