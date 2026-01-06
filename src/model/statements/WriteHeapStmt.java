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
 * Statement for writing a new value to a heap location.  The
 * statement has the form {@code writeHeap(varName, exp)} where
 * {@code varName} must reference a heap address and {@code exp}
 * evaluates to the new value.  The variable's referenced type must
 * match the type of the evaluated expression.  If the address is
 * not defined in the heap, an exception is thrown.
 */
public class WriteHeapStmt implements IStatement {
    private final String varName;
    private final IExp exp;

    /**
     * Construct a new heap write statement.
     *
     * @param varName the name of the reference variable
     * @param exp     the expression whose evaluated value will be written
     */
    public WriteHeapStmt(String varName, IExp exp) {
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
        if (!(varVal instanceof RefValue)) {
            throw new MyException("Variable " + varName + " must be a RefValue");
        }
        RefValue refVal = (RefValue) varVal;
        int addr = refVal.getAddress();
        if (!heap.isDefined(addr)) {
            throw new MyException("Invalid heap address " + addr);
        }
        Value evalVal = exp.eval(symTable, heap);
        if (!evalVal.getType().equals(refVal.getLocationType())) {
            throw new MyException("Type of written value and location type of variable do not match");
        }
        heap.update(addr, evalVal);
        return null;
    }

    @Override
    public IStatement deepCopy() {
        return new WriteHeapStmt(varName, exp.deepCopy());
    }

    @Override
    public MyIDictionary<String, IType> typecheck(MyIDictionary<String, IType> typeEnv) throws MyException {
        // The variable must be a reference type and the expression type must match the inner type
        IType typeVar = typeEnv.lookup(varName);
        if (typeVar instanceof RefType) {
            RefType ref = (RefType) typeVar;
            IType typeExp = exp.typecheck(typeEnv);
            if (typeExp.equals(ref.getInner())) {
                return typeEnv;
            } else {
                throw new MyException("WriteHeap: right hand side and left hand side have different types");
            }
        } else {
            throw new MyException("WriteHeap: variable is not of RefType");
        }
    }

    @Override
    public String toString() {
        return "writeHeap(" + varName + ", " + exp.toString() + ")";
    }
}