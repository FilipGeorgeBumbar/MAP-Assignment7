package model.values;

import model.types.IType;

/**
 * Interface for all values in the toy language.  Each value must know
 * its type.  Values are immutable objects and comparisons between
 * values should be based on their content rather than reference
 * equality; therefore classes implementing this interface should
 * override {@code equals}.
 */
public interface Value {
    /**
     * Return the type of this value.  For example, an IntValue
     * returns an IntType and a BoolValue returns a BoolType.
     *
     * @return the static type of the value
     */
    IType getType();
}