package model.exceptions;

/**
 * Base exception class for all interpreter‐specific errors.  Any
 * error detected during expression evaluation, statement execution
 * or ADT manipulation should result in an instance of this class
 * (or one of its subclasses) being thrown.
 */
public class MyException extends Exception {
    public MyException(String message) {
        super(message);
    }
}