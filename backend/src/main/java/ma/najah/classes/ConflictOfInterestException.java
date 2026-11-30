package ma.najah.classes;

import java.util.UUID;

public class ConflictOfInterestException extends RuntimeException {

    public ConflictOfInterestException(UUID teacherId) {
        super("Ce professeur enseigne déjà à l'élève dans une classe réelle : inscription payante refusée ("
                + teacherId + ")");
    }
}
