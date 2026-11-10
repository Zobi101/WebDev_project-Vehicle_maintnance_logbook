package hu.unideb.inf.logbook.exception;

// The resource would clash with an existing one (e.g. same license plate) -> HTTP 409
public class DuplicateResourceException extends RuntimeException {

    public DuplicateResourceException(String message) {
        super(message);
    }
}
