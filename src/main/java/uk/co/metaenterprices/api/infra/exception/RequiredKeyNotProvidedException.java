package uk.co.metaenterprices.api.infra.exception;

public class RequiredKeyNotProvidedException extends RuntimeException {
    
    public RequiredKeyNotProvidedException(String message) {
        super(message);
    }
    
}
