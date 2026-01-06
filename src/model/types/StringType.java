package model.types;

import model.values.Value;
import model.values.StringValue;

/**
 * Type class for strings in the toy language.  Added in assignment
 * A3 to allow variables of type string and operations on file names.
 */
public class StringType implements IType {
    @Override
    public Value defaultValue() {
        return new StringValue("");
    }

    @Override
    public boolean equals(Object obj) {
        return obj instanceof StringType;
    }

    @Override
    public String toString() {
        return "string";
    }
}