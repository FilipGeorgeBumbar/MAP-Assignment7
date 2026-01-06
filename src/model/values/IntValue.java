// src/model/values/IntValue.java
package model.values;

import model.types.IntType;
import model.types.IType;

public class IntValue implements Value {
    private final int value;

    public IntValue(int value) {
        this.value = value;
    }

    // Accessor required by RelationalExp
    public int getValue() {
        return value;
    }

    public IType getType() {
        return new IntType();
    }

    @Override
    public String toString() {
        return Integer.toString(value);
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof IntValue)) return false;
        return ((IntValue) other).value == this.value;
    }
}
