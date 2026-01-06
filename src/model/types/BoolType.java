package model.types;

import model.values.Value;
import model.values.BoolValue;

/**
 * Type representing boolean values.  All values of this type are
 * instances of {@link model.values.BoolValue}.  Equality between two
 * types is based on class identity; two BoolType instances are
 * considered equal.
 */
public class BoolType implements IType {
    @Override
    public boolean equals(Object another) {
        return another instanceof BoolType;
    }

    @Override
    public String toString() {
        return "bool";
    }

    @Override
    public Value defaultValue() {
        return new BoolValue(false);
    }
}