package model.expressions;

import model.values.Value;
import model.adt.MyIDictionary;
import model.adt.MyIHeap;
import model.exceptions.MyException;
import model.types.IType;

/**
 * Expression representing a reference to a variable.  The value of
 * the expression is the value associated with the variable name in
 * the symbol table.  Attempting to evaluate an undefined variable
 * results in a {@link MyException}.
 */
public class VarExp implements IExp {
    private final String id;

    public VarExp(String id) {
        this.id = id;
    }

    @Override
    public Value eval(MyIDictionary<String, Value> tbl, MyIHeap heap) throws MyException {
        // The heap is not used when evaluating a variable expression; the value is retrieved from the symbol table.
        return tbl.lookup(id);
    }

    @Override
    public String toString() {
        return id;
    }

    @Override
    public IExp deepCopy() {
        return new VarExp(id);
    }

    @Override
    public IType typecheck(MyIDictionary<String, IType> typeEnv) throws MyException {
        // The type of a variable is obtained from the type environment
        return typeEnv.lookup(id);
    }
}