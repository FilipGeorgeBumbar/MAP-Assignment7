package model.adt;

import model.exceptions.MyException;
import java.util.Map;

/**
 * Generic dictionary interface used for the symbol table and other
 * associative structures in the toy language.  It allows storing
 * key–value pairs, updating existing keys, querying for presence of
 * a key, looking up a value and retrieving the entire content of the
 * map.
 *
 * @param <K> type of keys
 * @param <V> type of values
 */
public interface MyIDictionary<K, V> {
    /**
     * Check whether a key has been defined in the dictionary.
     *
     * @param id the key to test
     * @return true if the key exists, false otherwise
     */
    boolean isDefined(K id);

    /**
     * Update the value associated with a key.  If the key is not
     * present it is silently added.
     *
     * @param id the key
     * @param val the new value
     */
    void update(K id, V val);

    /**
     * Insert a new key–value pair.  If the key already exists this
     * method overwrites the previous value.
     *
     * @param id the key
     * @param val the value
     */
    void put(K id, V val);

    /**
     * Retrieve the value associated with a key.
     *
     * @param id the key to look up
     * @return the value associated with id
     * @throws MyException if the key is not present
     */
    V lookup(K id) throws MyException;

    /**
     * Return a map view of the dictionary.  Modifications to the
     * returned map will affect the underlying dictionary.
     *
     * @return the underlying map
     */
    Map<K, V> getContent();
}