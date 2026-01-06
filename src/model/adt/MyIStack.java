package model.adt;

import model.exceptions.MyException;

/**
 * Interface describing a generic stack ADT used by the interpreter for
 * storing statements.  A stack supports push and pop operations and
 * exposes a method to check if it is empty as well as a method to
 * iterate through all of its elements.  Popping from an empty stack
 * results in a {@link model.exceptions.MyException}.
 *
 * @param <T> type of elements stored in the stack
 */
public interface MyIStack<T> {
    /**
     * Remove and return the element at the top of the stack.
     *
     * @return the most recently pushed element
     * @throws MyException if the stack is empty
     */
    T pop() throws MyException;

    /**
     * Push a new element onto the top of the stack.
     *
     * @param v element to push
     */
    void push(T v);

    /**
     * Test whether the stack has no elements.
     *
     * @return true if the stack is empty, false otherwise
     */
    boolean isEmpty();

    /**
     * Return an iterable over the elements in the stack.  This can be
     * used to display the entire contents of the stack.  The iteration
     * order is from top of the stack to the bottom.
     *
     * @return an iterable view of the stack
     */
    Iterable<T> getAll();
}