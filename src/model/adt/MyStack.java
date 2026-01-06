package model.adt;

import java.util.ArrayDeque;
import java.util.Deque;

import model.exceptions.MyException;

/**
 * Concrete implementation of {@link MyIStack} using a {@link Deque}
 * (specifically an {@link ArrayDeque}).  The top of the stack
 * corresponds to the front of the deque.  This implementation
 * provides constant‐time push and pop operations.
 *
 * @param <T> type of elements stored in the stack
 */
public class MyStack<T> implements MyIStack<T> {
    private final Deque<T> stack;

    public MyStack() {
        this.stack = new ArrayDeque<>();
    }

    @Override
    public T pop() throws MyException {
        if (stack.isEmpty()) {
            throw new MyException("Stack is empty");
        }
        return stack.pop();
    }

    @Override
    public void push(T v) {
        stack.push(v);
    }

    @Override
    public boolean isEmpty() {
        return stack.isEmpty();
    }

    @Override
    public Iterable<T> getAll() {
        return stack;
    }

    @Override
    public String toString() {
        return stack.toString();
    }
}