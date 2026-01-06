package model.adt;

import model.values.Value;
import model.exceptions.MyException;
import java.util.Map;

/**
 * Interface for a simple heap used to store dynamically allocated values.
 * The heap maps integer addresses to {@link Value} objects.  New
 * locations are obtained via {@link #allocate(Value)}, which returns
 * a fresh address.  Stored values can be retrieved and updated using
 * their address.  Addresses are integers greater than zero.
 */
public interface MyIHeap {
    /**
     * Allocate a new value on the heap and return its address.  The
     * address will be unique within the heap.  Subsequent calls to
     * {@code allocate} will return increasing addresses.
     *
     * @param value the value to store on the heap
     * @return the address at which the value was stored
     */
    int allocate(Value value);

    /**
     * Retrieve the value stored at the given address.  If the
     * address is not defined in the heap, a {@link MyException} is
     * thrown.
     *
     * @param address the heap address
     * @return the value associated with the address
     * @throws MyException if the address does not exist in the heap
     */
    Value get(int address) throws MyException;

    /**
     * Update the value stored at the given address.  The address
     * must already exist in the heap.  If it does not, a
     * {@link MyException} is thrown.
     *
     * @param address the heap address
     * @param value   the new value to store
     * @throws MyException if the address does not exist in the heap
     */
    void update(int address, Value value) throws MyException;

    /**
     * Determine whether the given address is present in the heap.
     *
     * @param address the address to check
     * @return true if the address exists, false otherwise
     */
    boolean isDefined(int address);

    /**
     * Return a view of the heap's content as a map.  The keys of
     * this map are the addresses and the values are the stored
     * {@link Value} objects.  The returned map should not be
     * modified directly; use the other methods for updates.
     *
     * @return a map representing the heap's content
     */
    Map<Integer, Value> getContent();

    /**
     * Replace the entire heap content.  This method is used when
     * copying program states or restoring heap content from a
     * previous snapshot.
     *
     * @param newContent the new heap content
     */
    void setContent(Map<Integer, Value> newContent);
}