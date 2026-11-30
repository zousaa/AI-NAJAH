package ma.najah.classes.internal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;
import ma.najah.classes.ClassKind;

@Entity
@Table(name = "school_classes")
public class SchoolClass {

    @Id
    private UUID id;

    @Column(name = "organization_id", nullable = false)
    private UUID organizationId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private ClassKind kind;

    @Column(nullable = false)
    private String name;

    @Column(name = "teacher_id")
    private UUID teacherId;

    @Column(name = "seat_limit", nullable = false)
    private int seatLimit;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected SchoolClass() {
        // JPA
    }

    public SchoolClass(UUID id, UUID organizationId, ClassKind kind, String name, UUID teacherId, int seatLimit) {
        this.id = id;
        this.organizationId = organizationId;
        this.kind = kind;
        this.name = name;
        this.teacherId = teacherId;
        this.seatLimit = seatLimit;
        this.createdAt = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public UUID getOrganizationId() {
        return organizationId;
    }

    public ClassKind getKind() {
        return kind;
    }

    public String getName() {
        return name;
    }

    public UUID getTeacherId() {
        return teacherId;
    }

    public int getSeatLimit() {
        return seatLimit;
    }

    public void changeSeatLimit(int seatLimit) {
        this.seatLimit = seatLimit;
    }
}
