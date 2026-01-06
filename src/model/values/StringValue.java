package model.values;

import model.types.IType;
import model.types.StringType;

/**
 * A value class for strings in the toy language.  In assignment A3
 * strings are used to represent file names when working with the
 * file table.  Instances of this class are immutable.
 */
public class StringValue implements Value {
    private final String val;

    /**
     * Construct a new string value wrapping the given Java string.
     *
     * @param v the underlying string
     */
    public StringValue(String v) {
        this.val = v;
    }

    @Override
    public IType getType() {
        return new StringType();
    }

    /**
     * Retrieve the inner Java string.
     *
     * @return the wrapped string
     */
    public String getValue() {
        return val;
    }

    @Override
    public String toString() {
        return val;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof StringValue)) return false;
        return val.equals(((StringValue) other).val);
    }
}