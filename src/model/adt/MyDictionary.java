package model.adt;

import java.util.HashMap;
import java.util.Map;

import model.exceptions.MyException;

/**
 * Concrete implementation of {@link MyIDictionary} using a
 * {@link HashMap}.  It supports typical dictionary operations such
 * as insertion, update, lookup and retrieval of the full map.
 * Lookup of a missing key results in a {@link MyException}.
 *
 * @param <K> type of keys
 * @param <V> type of values
 */
public class MyDictionary<K, V> implements MyIDictionary<K, V> {
    private final Map<K, V> dictionary;

    public MyDictionary() {
        this.dictionary = new HashMap<>();
    }

    @Override
    public boolean isDefined(K id) {
        return dictionary.containsKey(id);
    }

    @Override
    public void update(K id, V val) {
        dictionary.put(id, val);
    }

    @Override
    public void put(K id, V val) {
        dictionary.put(id, val);
    }

    @Override
    public V lookup(K id) throws MyException {
        if (!dictionary.containsKey(id)) {
            throw new MyException("Key " + id + " is not defined");
        }
        return dictionary.get(id);
    }

    @Override
    public Map<K, V> getContent() {
        return dictionary;
    }

    @Override
    public String toString() {
        return dictionary.toString();
    }
}