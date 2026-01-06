package model.statements;

import model.program.PrgState;
import model.adt.MyIDictionary;
import model.adt.MyIHeap;
import model.exceptions.MyException;
import model.expressions.IExp;
import model.types.RefType;
import model.values.RefValue;
import model.values.Value;
import model.types.IType;

/**
 * Statement for dynamically allocating a new value on the heap.  The
 * statement has the form {@code new(varName, exp)} where {@code varName}
 * must be of a reference type and {@code exp} is evaluated to obtain
 * the value to store on the heap.  A fresh address is allocated on
 * the heap and the variable is updated with a reference to that
 * address.  Type checking ensures that the type of {@code exp}
 * matches the inner type of the reference variable.
 */
public class NewStmt implements IStatement {
    private final String varName;
    private final IExp exp;

    /**
     * Construct a new heap allocation statement.
     *
     * @param varName the name of the reference variable to update
     * @param exp     the expression whose evaluated value will be stored
     */
    public NewStmt(String varName, IExp exp) {
        this.varName = varName;
        this.exp = exp;
    }

    @Override
    public PrgState execute(PrgState state) throws MyException {
        MyIDictionary<String, Value> symTable = state.getSymTable();
        MyIHeap heap = state.getHeap();
        if (!symTable.isDefined(varName)) {
            throw new MyException("Variable " + varName + " is not declared");
        }
        Value varVal = symTable.lookup(varName);
        if (!(varVal.getType() instanceof RefType)) {
            throw new MyException("Variable " + varName + " must be of reference type");
        }
        RefType refType = (RefType) varVal.getType();
        Value evalVal = exp.eval(symTable, heap);
        if (!evalVal.getType().equals(refType.getInner())) {
            throw new MyException("Type of allocated value and inner type of reference variable do not match");
        }
        int addr = heap.allocate(evalVal);
        symTable.update(varName, new RefValue(addr, refType.getInner()));
        return null;
    }

    @Override
    public IStatement deepCopy() {
        return new NewStmt(varName, exp.deepCopy());
    }

    @Override
    public MyIDictionary<String, IType> typecheck(MyIDictionary<String, IType> typeEnv) throws MyException {
        // The variable must have a reference type whose inner type matches the expression type
        IType typeVar = typeEnv.lookup(varName);
        IType typeExp = exp.typecheck(typeEnv);
        if (typeVar.equals(new RefType(typeExp))) {
            return typeEnv;
        } else {
            throw new MyException("NEW stmt: right hand side and left hand side have different types");
        }
    }

    @Override
    public String toString() {
        return "new(" + varName + ", " + exp.toString() + ")";
    }
}