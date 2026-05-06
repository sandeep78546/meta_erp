package uk.co.metaenterprices.api.infra.exception;

/**
 * @author Sampson Alfred
 */

public class UserRegistrationException extends RuntimeException {
    public UserRegistrationException(String message) {
        super(message);
    }
}
