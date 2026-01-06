package repository;

import java.util.ArrayList;
import java.util.List;
import model.program.PrgState;

/**
 * Concrete implementation of {@link MyIRepository} that stores a
 * single program state in a list.  For assignment A2 no logging to
 * a file is performed.
 */
public class MyRepository implements MyIRepository {
    private List<PrgState> prgStates;
    /**
     * Path of the log file where program states are written.  Each call
     * to {@link #logPrgStateExec()} appends the current state to this file.
     */
    private final String logFilePath;

    public MyRepository(PrgState prg, String logFilePath) {
        this.prgStates = new ArrayList<>();
        this.prgStates.add(prg);
        this.logFilePath = logFilePath;
    }

    @Override
    public List<PrgState> getPrgList() {
        return prgStates;
    }

    @Override
    public void setPrgList(List<PrgState> newPrgList) {
        this.prgStates = newPrgList;
    }

    @Override
    public void add(PrgState prg) {
        prgStates.add(prg);
    }

    /* getCrtPrg removed in concurrent version */

    @Override
    public void logPrgStateExec(model.program.PrgState prg) throws model.exceptions.MyException {
        try (java.io.PrintWriter logFile = new java.io.PrintWriter(new java.io.FileWriter(logFilePath, true))) {
            // log the id of the program state first
            logFile.println("ID=" + prg.getId());
            logFile.println("ExeStack:");
            logFile.println(prg.getExeStack().toString());
            logFile.println("SymTable:");
            logFile.println(prg.getSymTable().toString());
            logFile.println("Out:");
            logFile.println(prg.getOut().toString());
            logFile.println("FileTable:");
            logFile.println(prg.getFileTable().toString());
            // log heap content
            logFile.println("Heap:");
            logFile.println(prg.getHeap().toString());
            logFile.println();
        } catch (java.io.IOException e) {
            throw new model.exceptions.MyException("Error writing to log file: " + e.getMessage());
        }
    }
}