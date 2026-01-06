package model.expressions;

import model.values.Value;
import model.adt.MyIDictionary;
import model.adt.MyIHeap;
import model.types.IType;
import model.exceptions.MyException;

/**
 * Expression representing a constant value.  Evaluating a
 * {@code ValueExp} simply returns the encapsulated value.  Since values are
 * immutable, deep copying this expression returns a new {@code ValueExp}
 * wrapping the same value.
 */
public class ValueExp implements IExp {
    private final Value e;

    public ValueExp(Value e) {
        this.e = e;
    }

    @Override
    public Value eval(MyIDictionary<String, Value> tbl, MyIHeap heap) {
        // The heap is not used when evaluating a constant value; return the encapsulated value.
        return e;
    }

    @Override
    public String toString() {
        return e.toString();
    }

    @Override
    public IExp deepCopy() {
        // Values are immutable so we can reuse the same instance safely
        return new ValueExp(e);
    }

    @Override
    public IType typecheck(MyIDictionary<String, IType> typeEnv) throws MyException {
        // The type of a constant expression is the type of its encapsulated value
        return e.getType();
    }
}