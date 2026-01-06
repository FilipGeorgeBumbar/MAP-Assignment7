package model.statements;

import model.program.PrgState;
import model.adt.MyIDictionary;
import model.types.IType;
import model.exceptions.MyException;

/**
 * Statement representing a no-op.  Executing a {@code NopStmt} leaves the
 * program state unchanged.
 */
public class NopStmt implements IStatement {
    @Override
    public PrgState execute(PrgState state) {
        return null;
    }

    @Override
    public String toString() {
        return "nop";
    }

    @Override
    public IStatement deepCopy() {
        return new NopStmt();
    }

    @Override
    public MyIDictionary<String, IType> typecheck(MyIDictionary<String, IType> typeEnv) throws MyException {
        // no-op does not change the type environment
        return typeEnv;
    }
}