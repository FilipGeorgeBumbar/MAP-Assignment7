package model.values;

import model.types.IType;
import model.types.RefType;

/**
 * Value representing a reference to a heap address.  A reference
 * stores the address of a value allocated on the heap and the
 * {@link IType} of the value stored at that address.  Address 0
 * represents the null reference.
 */
public class RefValue implements Value {
    private final int address;
    private final IType locationType;

    /**
     * Construct a reference value with the given address and
     * location type.
     *
     * @param address      the heap address (0 indicates null)
     * @param locationType the type of the value stored at the address
     */
    public RefValue(int address, IType locationType) {
        this.address = address;
        this.locationType = locationType;
    }

    /**
     * Return the heap address stored in this reference.
     *
     * @return the address
     */
    public int getAddress() {
        return address;
    }

    /**
     * Return the type of the value referenced by this value.
     *
     * @return the location type
     */
    public IType getLocationType() {
        return locationType;
    }

    @Override
    public IType getType() {
        return new RefType(locationType);
    }

    @Override
    public String toString() {
        return "(" + address + ", " + locationType.toString() + ")";
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof RefValue)) return false;
        RefValue that = (RefValue) other;
        return address == that.address && locationType.equals(that.locationType);
    }
}