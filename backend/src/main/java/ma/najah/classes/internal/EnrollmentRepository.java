package ma.najah.classes.internal;

import java.util.Collection;
import java.util.Set;
import java.util.UUID;
import ma.najah.classes.ClassKind;
import ma.najah.classes.EnrollmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface EnrollmentRepository extends JpaRepository<Enrollment, UUID> {

    long countByClassIdAndStatusIn(UUID classId, Collection<EnrollmentStatus> statuses);

    boolean existsByClassIdAndStudentIdAndStatusIn(UUID classId, UUID studentId, Collection<EnrollmentStatus> statuses);

    /** Enseignants de l'élève dans les classes d'un type donné, pour un statut d'inscription donné. */
    @Query("""
            select c.teacherId from SchoolClass c, Enrollment e
            where e.classId = c.id
              and e.studentId = :studentId
              and c.kind = :kind
              and e.status = :status
              and c.teacherId is not null
            """)
    Set<UUID> findTeacherIdsOfStudent(@Param("studentId") UUID studentId,
                                      @Param("kind") ClassKind kind,
                                      @Param("status") EnrollmentStatus status);
}
