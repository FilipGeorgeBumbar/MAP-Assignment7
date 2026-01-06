package model.expressions;

import model.values.IntValue;
import model.values.Value;
import model.types.IntType;
import model.values.BoolValue;
import model.adt.MyIDictionary;
import model.adt.MyIHeap;
import model.exceptions.MyException;
import model.types.BoolType;
import model.types.IType;

/**
 * Relational expression class implementing comparisons between two
 * integer expressions.  Supported operators are <, <=, ==, !=, > and >=.
 * The result of evaluating a relational expression is a {@link BoolValue}.
 */
public class RelationalExp implements IExp {
    private final IExp e1;
    private final IExp e2;
    private final String op;

    /**
     * Construct a new relational expression.
     *
     * @param e1 the left operand
     * @param e2 the right operand
     * @param op the relational operator (one of "<", "<=", "==", "!=", ">", ">=")
     */
    public RelationalExp(IExp e1, IExp e2, String op) {
        this.e1 = e1;
        this.e2 = e2;
        this.op = op;
    }

    @Override
    public Value eval(MyIDictionary<String, Value> tbl, MyIHeap heap) throws MyException {
        Value v1 = e1.eval(tbl, heap);
        if (!v1.getType().equals(new IntType())) {
            throw new MyException("First operand is not an integer in relational expression");
        }
        Value v2 = e2.eval(tbl, heap);
        if (!v2.getType().equals(new IntType())) {
            throw new MyException("Second operand is not an integer in relational expression");
        }
        IntValue i1 = (IntValue) v1;
        IntValue i2 = (IntValue) v2;
        int n1 = i1.getValue();
        int n2 = i2.getValue();
        boolean result;
        switch (op) {
            case "<":
                result = n1 < n2;
                break;
            case "<=":
                result = n1 <= n2;
                break;
            case "==":
                result = n1 == n2;
                break;
            case "!=":
                result = n1 != n2;
                break;
            case ">":
                result = n1 > n2;
                break;
            case ">=":
                result = n1 >= n2;
                break;
            default:
                throw new MyException("Invalid relational operator: " + op);
        }
        return new BoolValue(result);
    }

    @Override
    public IExp deepCopy() {
        return new RelationalExp(e1.deepCopy(), e2.deepCopy(), op);
    }

    @Override
    public IType typecheck(MyIDictionary<String, IType> typeEnv) throws MyException {
        // Both operands must be integers; the result is boolean
        IType type1 = e1.typecheck(typeEnv);
        IType type2 = e2.typecheck(typeEnv);
        if (type1.equals(new IntType())) {
            if (type2.equals(new IntType())) {
                return new BoolType();
            } else {
                throw new MyException("Second operand is not an integer in relational expression");
            }
        } else {
            throw new MyException("First operand is not an integer in relational expression");
        }
    }

    @Override
    public String toString() {
        return e1.toString() + " " + op + " " + e2.toString();
    }
}