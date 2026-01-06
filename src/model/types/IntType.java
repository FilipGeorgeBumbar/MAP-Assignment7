package model.types;

import model.values.Value;
import model.values.IntValue;

/**
 * Type representing integer values.  All values of this type are
 * instances of {@link model.values.IntValue}.  Equality between two
 * types is based on class identity; two IntType instances are
 * considered equal.
 */
public class IntType implements IType {
    @Override
    public boolean equals(Object another) {
        return another instanceof IntType;
    }

    @Override
    public String toString() {
        return "int";
    }

    @Override
    public Value defaultValue() {
        return new IntValue(0);
    }
}