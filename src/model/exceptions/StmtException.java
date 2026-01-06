package model.exceptions;

/**
 * Exception signalling errors during statement execution.
 */
public class StmtException extends MyException {
    public StmtException(String message) {
        super(message);
    }
}