package model.statements;

import model.program.PrgState;
import model.adt.MyIList;
import model.adt.MyIDictionary;
import model.adt.MyIHeap;
import model.exceptions.MyException;
import model.expressions.IExp;
import model.values.Value;
import model.types.IType;

/**
 * Statement representing output of an expression.  When executed it
 * evaluates the expression and appends the resulting value to the
 * output list in the program state.  The symbol table is used to
 * resolve variables appearing in the expression.
 */
public class PrintStmt implements IStatement {
    private final IExp exp;

    public PrintStmt(IExp exp) {
        this.exp = exp;
    }

    @Override
    public PrgState execute(PrgState state) throws MyException {
        MyIList<Value> out = state.getOut();
        MyIDictionary<String, Value> symTbl = state.getSymTable();
        MyIHeap heap = state.getHeap();
        Value val = exp.eval(symTbl, heap);
        out.add(val);
        return null;
    }

    @Override
    public String toString() {
        return "print(" + exp.toString() + ")";
    }

    @Override
    public IStatement deepCopy() {
        return new PrintStmt(exp.deepCopy());
    }

    @Override
    public MyIDictionary<String, IType> typecheck(MyIDictionary<String, IType> typeEnv) throws MyException {
        // Typecheck the expression and return the environment unchanged
        exp.typecheck(typeEnv);
        return typeEnv;
    }
}