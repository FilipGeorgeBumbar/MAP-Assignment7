package repository;

import java.util.List;
import model.program.PrgState;

/**
 * Interface for program state repositories.  A repository manages
 * one or more {@link PrgState} instances.  Operations include
 * retrieving and updating the list of program states.
 */
public interface MyIRepository {
    /**
     * Return the list of program states currently managed by the repository.
     *
     * @return list of program states
     */
    List<PrgState> getPrgList();

    /**
     * Replace the current list of program states.
     *
     * @param prgList new list of program states
     */
    void setPrgList(List<PrgState> prgList);

    /**
     * Add a new program state to the repository.
     *
     * @param prg program state to add
     */
    void add(PrgState prg);

    /**
     * Log the given program state to the repository's log file.  The
     * repository implementation should append the provided program state
     * to the log file, writing the contents of the execution stack, symbol table,
     * output list, file table and heap.  This method is called before and after
     * each execution step in the controller.
     *
     * @param prg the program state to log
     * @throws model.exceptions.MyException if the log file cannot be written
     */
    void logPrgStateExec(PrgState prg) throws model.exceptions.MyException;
}