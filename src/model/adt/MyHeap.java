package model.adt;

import model.values.Value;
import model.exceptions.MyException;

import java.util.HashMap;
import java.util.Map;

/**
 * Concrete implementation of the {@link MyIHeap} interface.  Uses a
 * {@link HashMap} to store values keyed by an integer address.
 * Addresses are assigned sequentially starting from 1.  When an
 * address is allocated the heap will not reuse it; thus freed
 * addresses are not reclaimed.  This simple scheme is sufficient
 * for the educational toy language where programs are short-lived.
 */
public class MyHeap implements MyIHeap {
    private final Map<Integer, Value> heap;
    private int nextFreeAddress;

    /**
     * Construct an empty heap with the first free address equal to 1.
     */
    public MyHeap() {
        this.heap = new HashMap<>();
        this.nextFreeAddress = 1;
    }

    @Override
    public int allocate(Value value) {
        int addr = nextFreeAddress;
        heap.put(addr, value);
        nextFreeAddress = addr + 1;
        return addr;
    }

    @Override
    public Value get(int address) throws MyException {
        if (!heap.containsKey(address)) {
            throw new MyException("Invalid heap address: " + address);
        }
        return heap.get(address);
    }

    @Override
    public void update(int address, Value value) throws MyException {
        if (!heap.containsKey(address)) {
            throw new MyException("Invalid heap address: " + address);
        }
        heap.put(address, value);
    }

    @Override
    public boolean isDefined(int address) {
        return heap.containsKey(address);
    }

    @Override
    public Map<Integer, Value> getContent() {
        return heap;
    }

    @Override
    public void setContent(Map<Integer, Value> newContent) {
        heap.clear();
        heap.putAll(newContent);
    }

    @Override
    public String toString() {
        return heap.toString();
    }
}