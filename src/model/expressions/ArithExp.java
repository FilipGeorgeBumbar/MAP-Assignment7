package model.expressions;

import model.values.Value;
import model.values.IntValue;
import model.types.IntType;
import model.adt.MyIDictionary;
import model.adt.MyIHeap;
import model.exceptions.MyException;
import model.types.IType;

/**
 * Expression representing an arithmetic binary operation between two
 * integer expressions.  Supported operators are '+', '-', '*', and
 * '/'.  The evaluation enforces that both operands are integers and
 * performs the corresponding arithmetic on their values.  Division
 * by zero throws a {link to MyException}.
 */
public class ArithExp implements IExp {
    private final char op;
    private final IExp e1;
    private final IExp e2;

    public ArithExp(char op, IExp e1, IExp e2) {
        this.op = op;
        this.e1 = e1;
        this.e2 = e2;
    }

    @Override
    public Value eval(MyIDictionary<String, Value> tbl, MyIHeap heap) throws MyException {
        Value v1 = e1.eval(tbl, heap);
        if (!v1.getType().equals(new IntType())) {
            throw new MyException("First operand is not an integer");
        }
        Value v2 = e2.eval(tbl, heap);
        if (!v2.getType().equals(new IntType())) {
            throw new MyException("Second operand is not an integer");
        }
        IntValue i1 = (IntValue) v1;
        IntValue i2 = (IntValue) v2;
        int n1 = i1.getValue();
        int n2 = i2.getValue();
        return switch (op) {
            case '+' -> new IntValue(n1 + n2);
            case '-' -> new IntValue(n1 - n2);
            case '*' -> new IntValue(n1 * n2);
            case '/' -> {
                if (n2 == 0) {
                    throw new MyException("Division by zero");
                }
                yield new IntValue(n1 / n2);
            }
            default -> throw new MyException("Invalid arithmetic operator");
        };
    }

    @Override
    public String toString() {
        return "(" + e1.toString() + " " + op + " " + e2.toString() + ")";
    }

    @Override
    public IExp deepCopy() {
        return new ArithExp(op, e1.deepCopy(), e2.deepCopy());
    }

    @Override
    public IType typecheck(MyIDictionary<String, IType> typeEnv) throws MyException {
        // Both operands must be integers for arithmetic operations
        IType type1 = e1.typecheck(typeEnv);
        IType type2 = e2.typecheck(typeEnv);
        if (type1.equals(new IntType())) {
            if (type2.equals(new IntType())) {
                return new IntType();
            } else {
                throw new MyException("Second operand is not an integer");
            }
        } else {
            throw new MyException("First operand is not an integer");
        }
    }
}