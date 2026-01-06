package model.statements;

import model.program.PrgState;
import model.adt.MyIStack;
import model.expressions.IExp;
import model.adt.MyIHeap;
import model.values.Value;
import model.values.BoolValue;
import model.types.BoolType;
import model.exceptions.MyException;
import model.adt.MyIDictionary;
import model.types.IType;
import model.adt.MyDictionary;

/**
 * Statement representing a conditional.  Evaluates a boolean
 * expression; if true pushes the "then" branch onto the execution
 * stack, otherwise pushes the "else" branch.  The branches are
 * themselves statements and will be executed by subsequent steps of
 * the interpreter.
 */
public class IfStmt implements IStatement {
    private final IExp exp;
    private final IStatement thenS;
    private final IStatement elseS;

    public IfStmt(IExp exp, IStatement thenS, IStatement elseS) {
        this.exp = exp;
        this.thenS = thenS;
        this.elseS = elseS;
    }

    @Override
    public PrgState execute(PrgState state) throws MyException {
        // Evaluate the condition using both the symbol table and the heap
        MyIHeap heap = state.getHeap();
        Value cond = exp.eval(state.getSymTable(), heap);
        if (!cond.getType().equals(new BoolType())) {
            throw new MyException("Conditional expression is not a boolean");
        }
        BoolValue bcond = (BoolValue) cond;
        MyIStack<IStatement> stk = state.getExeStack();
        if (bcond.getValue()) {
            stk.push(thenS);
        } else {
            stk.push(elseS);
        }
        return null;
    }

    @Override
    public String toString() {
        return "IF(" + exp.toString() + ") THEN(" + thenS.toString() + ") ELSE(" + elseS.toString() + ")";
    }

    @Override
    public IStatement deepCopy() {
        return new IfStmt(exp.deepCopy(), thenS.deepCopy(), elseS.deepCopy());
    }

    @Override
    public MyIDictionary<String, IType> typecheck(MyIDictionary<String, IType> typeEnv) throws MyException {
        // Typecheck the condition
        IType condType = exp.typecheck(typeEnv);
        if (condType.equals(new BoolType())) {
            // Clone the type environment for then branch
            MyIDictionary<String, IType> thenEnv = new MyDictionary<>();
            for (java.util.Map.Entry<String, IType> entry : typeEnv.getContent().entrySet()) {
                thenEnv.put(entry.getKey(), entry.getValue());
            }
            thenS.typecheck(thenEnv);
            // Clone the type environment for else branch
            MyIDictionary<String, IType> elseEnv = new MyDictionary<>();
            for (java.util.Map.Entry<String, IType> entry : typeEnv.getContent().entrySet()) {
                elseEnv.put(entry.getKey(), entry.getValue());
            }
            elseS.typecheck(elseEnv);
            return typeEnv;
        } else {
            throw new MyException("The condition of IF has not the type bool");
        }
    }
}