package model.exceptions;

/**
 * Exception signalling errors during expression evaluation.
 */
public class EvalException extends MyException {
    public EvalException(String message) {
        super(message);
    }
}