package hu.unideb.inf.logbook.exception;

// The request is formatted correctly but breaks a business rule (e.g. a completed service in the future) -> HTTP 400
public class BusinessRuleException extends RuntimeException {

    public BusinessRuleException(String message) {
        super(message);
    }
}
