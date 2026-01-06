package model.exceptions;

/**
 * Exception signalling errors within the abstract data structures.
 */
public class ADTException extends MyException {
    public ADTException(String message) {
        super(message);
    }
}