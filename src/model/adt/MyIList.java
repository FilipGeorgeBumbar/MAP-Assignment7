package model.adt;

import java.util.List;

/**
 * Generic list interface used by the interpreter for storing output
 * values.  It exposes methods to add a new element to the end of
 * the list and to retrieve the underlying list.  The underlying list
 * can be read directly for display purposes.
 *
 * @param <T> type of elements stored in the list
 */
public interface MyIList<T> {
    /**
     * Append a value at the end of the list.
     *
     * @param v element to add
     */
    void add(T v);

    /**
     * Return the underlying list representation.  Modifications to
     * the returned list will affect the original list.
     *
     * @return a list containing all elements in order
     */
    List<T> getList();
}