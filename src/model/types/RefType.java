package model.types;

import model.values.Value;
import model.values.RefValue;

/**
 * Type representing a reference to a heap-allocated value.  A
 * {@code RefType} wraps another {@link IType} that denotes the type
 * of the value stored at the heap location.  For example,
 * {@code RefType(new IntType())} describes a reference to an
 * integer.  The default value of a reference type is a null
 * reference (address 0).
 */
public class RefType implements IType {
    private final IType inner;

    /**
     * Create a reference type whose referenced values have the
     * specified inner type.
     *
     * @param inner the type of the referenced value
     */
    public RefType(IType inner) {
        this.inner = inner;
    }

    /**
     * Return the type of the values referenced by this type.
     *
     * @return the inner type
     */
    public IType getInner() {
        return inner;
    }

    @Override
    public Value defaultValue() {
        // A reference's default value is a null reference (address 0)
        return new RefValue(0, inner);
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof RefType)) return false;
        RefType that = (RefType) other;
        return inner.equals(that.inner);
    }

    @Override
    public String toString() {
        return "Ref(" + inner.toString() + ")";
    }
}