package model.program;

import model.adt.MyIStack;
import model.adt.MyIDictionary;
import model.adt.MyIList;
import model.adt.MyIHeap;
import model.values.Value;
import model.statements.IStatement;

/**
 * Class representing the complete state of a running program.  The
 * state consists of an execution stack of statements, a symbol
 * table mapping variable names to values, and an output list for
 * collected print results.  The original program is stored for
 * potential reset operations.  Program state objects are created
 * with an initial stack containing the original program.
 */
public class PrgState {
    /**
     * Unique identifier of this program state.  Each program state created
     * via the constructor or a fork statement receives a unique id obtained
     * from the {@link #getNewId()} method.  The id helps distinguish
     * concurrent threads when logging or displaying program states.
     */
    private final int id;

    // static field used to generate unique ids for program states
    private static int nextId = 1;

    /**
     * Generate a new unique id in a thread–safe manner.  This method is
     * synchronized to ensure that concurrent fork operations produce
     * distinct ids.  The first generated id is 1.
     *
     * @return a fresh unique id
     */
    public synchronized static int getNewId() {
        return nextId++;
    }

    private MyIStack<IStatement> exeStack;
    private MyIDictionary<String, Value> symTable;
    private MyIList<Value> out;
    /**
     * The file table holds mappings from file names (strings) to open
     * file readers.  It is introduced in assignment A3 to support
     * operations on external files.
     */
    private model.adt.MyIFileTable fileTable;
    /**
     * The heap stores dynamically allocated values.  It is introduced
     * in assignment A4 to support reference types and new/read/write
     * heap operations.  In assignment A5 the heap is shared among
     * concurrently executing threads.
     */
    private MyIHeap heap;
    private IStatement originalProgram;

    public PrgState(MyIStack<IStatement> stk,
                    MyIDictionary<String, Value> symTbl,
                    MyIList<Value> out,
                    model.adt.MyIFileTable fileTable,
                    MyIHeap heap,
                    IStatement prg) {
        this.id = getNewId();
        this.exeStack = stk;
        this.symTable = symTbl;
        this.out = out;
        this.fileTable = fileTable;
        this.heap = heap;
        // deep copy the original program to avoid sharing syntax trees among threads
        this.originalProgram = prg.deepCopy();
        // push the original program on the execution stack
        stk.push(prg);
    }

    public MyIStack<IStatement> getExeStack() {
        return exeStack;
    }

    public void setExeStack(MyIStack<IStatement> exeStack) {
        this.exeStack = exeStack;
    }

    public MyIDictionary<String, Value> getSymTable() {
        return symTable;
    }

    public void setSymTable(MyIDictionary<String, Value> symTable) {
        this.symTable = symTable;
    }

    public MyIList<Value> getOut() {
        return out;
    }

    public void setOut(MyIList<Value> out) {
        this.out = out;
    }

    /**
     * Get the file table associated with this program state.
     *
     * @return the current file table
     */
    public model.adt.MyIFileTable getFileTable() {
        return fileTable;
    }

    public void setFileTable(model.adt.MyIFileTable fileTable) {
        this.fileTable = fileTable;
    }

    /**
     * Get the heap associated with this program state.
     *
     * @return the current heap
     */
    public MyIHeap getHeap() {
        return heap;
    }

    public void setHeap(MyIHeap heap) {
        this.heap = heap;
    }

    public IStatement getOriginalProgram() {
        return originalProgram;
    }

    public void setOriginalProgram(IStatement originalProgram) {
        this.originalProgram = originalProgram;
    }

    /**
     * Return the identifier of this program state.
     *
     * @return the unique id assigned at construction
     */
    public int getId() {
        return this.id;
    }

    /**
     * Determine whether this program state still has statements to execute.
     *
     * @return true if the execution stack is not empty, false otherwise
     */
    public boolean isNotCompleted() {
        return !this.exeStack.isEmpty();
    }

    /**
     * Execute one step for this program state.  The method pops a statement
     * from the execution stack and executes it.  If the statement is a fork
     * statement, it will return a new program state; for all other
     * statements it returns null.  It throws a {@link model.exceptions.MyException}
     * if the stack is empty.
     *
     * @return a new program state if the executed statement spawns a thread,
     *         or null otherwise
     * @throws model.exceptions.MyException if there is no statement to execute
     */
    public PrgState oneStep() throws model.exceptions.MyException {
        if (this.exeStack.isEmpty()) {
            throw new model.exceptions.MyException("Program state stack is empty");
        }
        model.statements.IStatement crtStmt = this.exeStack.pop();
        return crtStmt.execute(this);
    }

    @Override
    public String toString() {
        return "ID=" + id + "\n" +
               "ExeStack: " + exeStack + "\n" +
               "SymTable: " + symTable + "\n" +
               "Out: " + out + "\n" +
               "FileTable: " + fileTable + "\n" +
               "Heap: " + heap + "\n";
    }
}