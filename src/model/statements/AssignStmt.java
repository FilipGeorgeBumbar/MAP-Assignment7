package model.statements;

import model.program.PrgState;
import model.adt.MyIDictionary;
import model.expressions.IExp;
import model.exceptions.MyException;
import model.values.Value;
import model.adt.MyIHeap;
import model.types.IType;

/**
 * Statement representing assignment of an expression to a variable.
 * The statement evaluates the expression, checks that the type of the
 * expression matches the declared type of the variable and updates
 * the symbol table.  Assigning to an undeclared variable or a type
 * mismatch results in a {@link MyException}.
 */
public class AssignStmt implements IStatement {
    private final String id;
    private final IExp exp;

    public AssignStmt(String id, IExp exp) {
        this.id = id;
        this.exp = exp;
    }

    @Override
    public PrgState execute(PrgState state) throws MyException {
        MyIDictionary<String, Value> symTbl = state.getSymTable();
        if (!symTbl.isDefined(id)) {
            throw new MyException("Variable " + id + " is not declared");
        }
        MyIHeap heap = state.getHeap();
        Value val = exp.eval(symTbl, heap);
        Value varVal = symTbl.lookup(id);
        if (!val.getType().equals(varVal.getType())) {
            throw new MyException("Type of expression and type of variable " + id + " do not match");
        }
        symTbl.update(id, val);
        return null;
    }

    @Override
    public String toString() {
        return id + " = " + exp.toString();
    }

    @Override
    public IStatement deepCopy() {
        return new AssignStmt(id, exp.deepCopy());
    }

    @Override
    public MyIDictionary<String, IType> typecheck(MyIDictionary<String, IType> typeEnv) throws MyException {
        IType typeVar = typeEnv.lookup(id);
        IType typeExp = exp.typecheck(typeEnv);
        if (typeVar.equals(typeExp)) {
            return typeEnv;
        } else {
            throw new MyException("Assignment: right hand side and left hand side have different types");
        }
    }
}