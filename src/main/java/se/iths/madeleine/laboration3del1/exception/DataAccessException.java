package se.iths.madeleine.laboration3del1.exception;

public class DataAccessException extends RuntimeException {
    public DataAccessException(String message, Throwable e) {
        super(message, e);
    }
}
