package uk.co.metaenterprices.api.infra.exception;

/**
 * Exception thrown when there are validation problems with file names. Used to prevent persistence
 * of files with incorrect names.
 */
public class FileNameValidationException extends RuntimeException {

    public FileNameValidationException(String message) {
        super(message);
    }

    public FileNameValidationException(String message, Throwable cause) {
        super(message, cause);
    }
}

