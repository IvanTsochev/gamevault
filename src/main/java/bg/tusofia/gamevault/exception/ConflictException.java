package bg.tusofia.gamevault.exception;

/** Mapped to HTTP 409 - the request clashes with existing data (duplicate, still referenced, ...). */
public class ConflictException extends RuntimeException {

    public ConflictException(String message) {
        super(message);
    }
}
