package model.adt;

import model.values.StringValue;
import model.exceptions.MyException;
import java.io.BufferedReader;
import java.util.Map;

/**
 * Interface for the FileTable used in assignment A3.  The file table
 * maintains a mapping between string values (file names) and open
 * file descriptors represented by {@link BufferedReader}s.  It
 * allows the interpreter to check if a file is already open, to
 * retrieve the reader for a given file, to add new entries when
 * opening a file and to close/remove entries when closing a file.
 */
public interface MyIFileTable {
    /**
     * Add a new mapping from the given file name to the provided
     * {@link BufferedReader}.  If the file is already open, an
     * exception is thrown to signal the error.
     *
     * @param fileName the key (string value) identifying the file
     * @param reader   the reader associated with the open file
     * @throws MyException if the file is already present in the table
     */
    void add(StringValue fileName, BufferedReader reader) throws MyException;

    /**
     * Look up the reader associated with a given file name.  If the
     * file is not open, an exception is thrown.
     *
     * @param fileName the key identifying the file
     * @return the associated {@link BufferedReader}
     * @throws MyException if the key does not exist in the table
     */
    BufferedReader lookup(StringValue fileName) throws MyException;

    /**
     * Determine whether a file is already open.
     *
     * @param fileName the key identifying the file
     * @return true if the file is already in the table, false otherwise
     */
    boolean isDefined(StringValue fileName);

    /**
     * Remove an entry from the file table.  If the file is not open,
     * an exception is thrown.
     *
     * @param fileName the key identifying the file to remove
     * @throws MyException if the key is not present in the table
     */
    void remove(StringValue fileName) throws MyException;

    /**
     * Return a string representing the current contents of the file table.
     * Each entry maps a string value (the file path) to a reader
     * reference.  This is used for logging the program state.
     *
     * @return a textual representation of the file table
     */
    String toString();

    /**
     * Accessor for the internal mapping used by the file table.  The
     * returned map should not be modified directly, but can be used
     * for iteration when logging.
     *
     * @return the underlying mapping from {@link StringValue} to
     *         {@link BufferedReader}
     */
    Map<StringValue, BufferedReader> getContent();
}