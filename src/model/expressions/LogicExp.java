package model.expressions;

import model.values.Value;
import model.values.BoolValue;
import model.types.BoolType;
import model.adt.MyIDictionary;
import model.adt.MyIHeap;
import model.exceptions.MyException;
import model.types.IType;

/**
 * Expression representing a logical binary operation between two
 * boolean expressions.  Supported operators are '&' for logical
 * conjunction and '|' for logical disjunction.  Evaluation enforces
 * that both operands are booleans and performs the corresponding
 * logical operation on their values.
 */
public class LogicExp implements IExp {
    private final char op;
    private final IExp e1;
    private final IExp e2;

    public LogicExp(char op, IExp e1, IExp e2) {
        this.op = op;
        this.e1 = e1;
        this.e2 = e2;
    }

    @Override
    public Value eval(MyIDictionary<String, Value> tbl, MyIHeap heap) throws MyException {
        Value v1 = e1.eval(tbl, heap);
        if (!v1.getType().equals(new BoolType())) {
            throw new MyException("First operand is not a boolean");
        }
        Value v2 = e2.eval(tbl, heap);
        if (!v2.getType().equals(new BoolType())) {
            throw new MyException("Second operand is not a boolean");
        }
        BoolValue b1 = (BoolValue) v1;
        BoolValue b2 = (BoolValue) v2;
        boolean n1 = b1.getValue();
        boolean n2 = b2.getValue();
        return switch (op) {
            case '&' -> new BoolValue(n1 && n2);
            case '|' -> new BoolValue(n1 || n2);
            default -> throw new MyException("Invalid logical operator");
        };
    }

    @Override
    public String toString() {
        String opString = switch (op) {
            case '&' -> "and";
            case '|' -> "or";
            default -> Character.toString(op);
        };
        return "(" + e1.toString() + " " + opString + " " + e2.toString() + ")";
    }

    @Override
    public IExp deepCopy() {
        return new LogicExp(op, e1.deepCopy(), e2.deepCopy());
    }

    @Override
    public IType typecheck(MyIDictionary<String, IType> typeEnv) throws MyException {
        // Both operands must be booleans for logical operations
        IType type1 = e1.typecheck(typeEnv);
        IType type2 = e2.typecheck(typeEnv);
        if (type1.equals(new BoolType())) {
            if (type2.equals(new BoolType())) {
                return new BoolType();
            } else {
                throw new MyException("Second operand is not a boolean");
            }
        } else {
            throw new MyException("First operand is not a boolean");
        }
    }
}