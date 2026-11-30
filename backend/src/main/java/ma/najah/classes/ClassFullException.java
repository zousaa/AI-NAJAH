package ma.najah.classes;

import java.util.UUID;

public class ClassFullException extends RuntimeException {

    public ClassFullException(UUID classId) {
        super("La classe n'a plus de place disponible : " + classId);
    }
}
