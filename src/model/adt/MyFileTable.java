package model.adt;

import model.values.StringValue;
import model.exceptions.MyException;
import java.io.BufferedReader;
import java.util.HashMap;
import java.util.Map;

/**
 * Concrete implementation of the file table for assignment A3.  This
 * class uses a {@link HashMap} to associate file names (wrapped in
 * {@link StringValue}) with their corresponding {@link BufferedReader}
 * objects.  It ensures that each file is opened at most once and
 * provides methods to add, look up and remove entries safely.
 */
public class MyFileTable implements MyIFileTable {
    private final Map<StringValue, BufferedReader> fileTable;

    /**
     * Construct an empty file table.
     */
    public MyFileTable() {
        this.fileTable = new HashMap<>();
    }

    @Override
    public void add(StringValue fileName, BufferedReader reader) throws MyException {
        if (fileTable.containsKey(fileName)) {
            throw new MyException("File already opened: " + fileName);
        }
        fileTable.put(fileName, reader);
    }

    @Override
    public BufferedReader lookup(StringValue fileName) throws MyException {
        if (!fileTable.containsKey(fileName)) {
            throw new MyException("File not opened: " + fileName);
        }
        return fileTable.get(fileName);
    }

    @Override
    public boolean isDefined(StringValue fileName) {
        return fileTable.containsKey(fileName);
    }

    @Override
    public void remove(StringValue fileName) throws MyException {
        if (!fileTable.containsKey(fileName)) {
            throw new MyException("File not opened: " + fileName);
        }
        fileTable.remove(fileName);
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<StringValue, BufferedReader> entry : fileTable.entrySet()) {
            sb.append(entry.getKey().toString()).append(" -> ").append(entry.getValue()).append("\n");
        }
        return sb.toString();
    }

    @Override
    public Map<StringValue, BufferedReader> getContent() {
        return fileTable;
    }
}