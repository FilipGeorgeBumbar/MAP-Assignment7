package model.types;

import model.values.Value;

/**
 * Interface describing a type in the toy language.  Each type is
 * able to produce a default value for itself.  Types should
 * override equals so that type comparison works as expected.
 */
public interface IType {
    /**
     * Produce the default value associated with this type.  For
     * example, {@code int} defaults to 0 and {@code bool} defaults
     * to false.
     *
     * @return a new {@link Value} representing the default value
     */
    Value defaultValue();
}