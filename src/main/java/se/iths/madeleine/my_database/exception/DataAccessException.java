package se.iths.madeleine.my_database.exception;

public class DataAccessException extends RuntimeException {
    public DataAccessException(String message, Throwable e) {
        super(message, e);
    }
}
