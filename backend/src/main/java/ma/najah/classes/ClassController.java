package ma.najah.classes;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.NoSuchElementException;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * API des inscriptions.
 * TODO : contrôle d'autorisation (parent de l'élève, admin de l'établissement ou élève majeur).
 */
@RestController
@RequestMapping("/api/classes")
class ClassController {

    private final EnrollmentService enrollmentService;

    ClassController(EnrollmentService enrollmentService) {
        this.enrollmentService = enrollmentService;
    }

    record EnrollRequest(@NotNull UUID studentId, @NotNull Payer payer) {
    }

    record EnrollmentCreated(UUID enrollmentId) {
    }

    @PostMapping("/{classId}/enrollments")
    @ResponseStatus(HttpStatus.CREATED)
    EnrollmentCreated enroll(@PathVariable UUID classId, @Valid @RequestBody EnrollRequest request) {
        return new EnrollmentCreated(enrollmentService.enroll(classId, request.studentId(), request.payer()));
    }

    @ExceptionHandler(NoSuchElementException.class)
    ProblemDetail notFound(NoSuchElementException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, e.getMessage());
    }

    @ExceptionHandler({ClassFullException.class, IllegalStateException.class})
    ProblemDetail conflict(RuntimeException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, e.getMessage());
    }

    @ExceptionHandler(ConflictOfInterestException.class)
    ProblemDetail forbiddenByRule(ConflictOfInterestException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.UNPROCESSABLE_ENTITY, e.getMessage());
    }
}
