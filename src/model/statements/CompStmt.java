package model.statements;

import model.program.PrgState;
import model.adt.MyIStack;
import model.adt.MyIDictionary;
import model.types.IType;
import model.exceptions.MyException;

/**
 * Compound statement representing the sequential composition of two
 * statements.  When executed, it pushes the second statement and
 * then the first statement onto the execution stack (in that order)
 * so that the first statement executes before the second.
 */
public class CompStmt implements IStatement {
    private final IStatement first;
    private final IStatement second;

    public CompStmt(IStatement first, IStatement second) {
        this.first = first;
        this.second = second;
    }

    @Override
    public PrgState execute(PrgState state) {
        MyIStack<IStatement> stk = state.getExeStack();
        stk.push(second);
        stk.push(first);
        return null;
    }

    @Override
    public String toString() {
        return "(" + first.toString() + "; " + second.toString() + ")";
    }

    @Override
    public IStatement deepCopy() {
        return new CompStmt(first.deepCopy(), second.deepCopy());
    }

    @Override
    public MyIDictionary<String, IType> typecheck(MyIDictionary<String, IType> typeEnv) throws MyException {
        // Typecheck the first statement then typecheck the second in the updated environment
        return second.typecheck(first.typecheck(typeEnv));
    }
}