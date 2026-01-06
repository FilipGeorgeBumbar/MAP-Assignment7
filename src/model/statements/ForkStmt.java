package model.statements;

import model.program.PrgState;
import model.adt.MyIStack;
import model.adt.MyIDictionary;
import model.adt.MyIList;
import model.adt.MyIFileTable;
import model.adt.MyIHeap;
import model.adt.MyStack;
import model.values.Value;
import model.exceptions.MyException;
import model.types.IType;
import model.adt.MyDictionary;

/**
 * Statement implementing the fork operation.  When executed, this
 * statement spawns a new program state (thread) that begins executing
 * the provided statement while the current program continues with the
 * rest of its execution.  The new thread has its own execution stack
 * and a cloned symbol table, but shares the output list, file table
 * and heap with the parent.  A unique id is assigned to the new
 * program state.  Only the fork statement returns a non-null
 * {@link PrgState}; all other statements return null.
 */
public class ForkStmt implements IStatement {
    private final IStatement stmt;

    /**
     * Construct a fork statement wrapping the given statement.  The
     * provided statement will be executed by the new thread.
     *
     * @param stmt the statement to execute in the forked thread
     */
    public ForkStmt(IStatement stmt) {
        this.stmt = stmt;
    }

    @Override
    public PrgState execute(PrgState state) throws MyException {
        // create a new execution stack for the forked thread
        MyIStack<IStatement> newStack = new MyStack<>();
        // clone the symbol table to isolate variables between threads
        MyIDictionary<String, Value> symTable = state.getSymTable();
        MyIDictionary<String, Value> newSymTable = new model.adt.MyDictionary<>();
        for (java.util.Map.Entry<String, Value> entry : symTable.getContent().entrySet()) {
            newSymTable.put(entry.getKey(), entry.getValue());
        }
        // share the output, file table and heap
        MyIList<Value> out = state.getOut();
        MyIFileTable fileTable = state.getFileTable();
        MyIHeap heap = state.getHeap();
        // create the new program state with the cloned structures; the constructor
        // will push a deep copy of the provided statement onto the new stack
        return new PrgState(newStack, newSymTable, out, fileTable, heap, stmt);
    }

    @Override
    public IStatement deepCopy() {
        return new ForkStmt(stmt.deepCopy());
    }

    @Override
    public MyIDictionary<String, IType> typecheck(MyIDictionary<String, IType> typeEnv) throws MyException {
        // Clone the type environment for the forked thread
        MyIDictionary<String, IType> newEnv = new MyDictionary<>();
        for (java.util.Map.Entry<String, IType> entry : typeEnv.getContent().entrySet()) {
            newEnv.put(entry.getKey(), entry.getValue());
        }
        stmt.typecheck(newEnv);
        return typeEnv;
    }

    @Override
    public String toString() {
        return "fork(" + stmt.toString() + ")";
    }
}