package model.values;

import model.types.IType;
import model.types.BoolType;

/**
 * Value class representing boolean values.  Holds an immutable
 * {@code boolean} and can report its type.  Two BoolValue instances
 * are considered equal if they wrap the same boolean value.
 */
public class BoolValue implements Value {
    private final boolean value;

    public BoolValue(boolean v) {
        this.value = v;
    }

    public boolean getValue() {
        return value;
    }

    @Override
    public IType getType() {
        return new BoolType();
    }

    @Override
    public boolean equals(Object another) {
        if (another instanceof BoolValue other) {
            return other.value == value;
        }
        return false;
    }

    @Override
    public String toString() {
        return Boolean.toString(value);
    }
}