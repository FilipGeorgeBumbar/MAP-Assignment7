package model.adt;

import java.util.ArrayList;
import java.util.List;

/**
 * Concrete implementation of {@link MyIList} backed by an
 * {@link ArrayList}.  Elements are stored in the order they are
 * added.  This structure is used to accumulate printed values
 * produced by the interpreter.
 *
 * @param <T> type of elements stored in the list
 */
public class MyList<T> implements MyIList<T> {
    private final List<T> list;

    public MyList() {
        this.list = new ArrayList<>();
    }

    @Override
    public void add(T v) {
        list.add(v);
    }

    @Override
    public List<T> getList() {
        return list;
    }

    @Override
    public String toString() {
        return list.toString();
    }
}