package model.statements;

import model.program.PrgState;
import model.adt.MyIStack;
import model.expressions.IExp;
import model.values.BoolValue;
import model.types.BoolType;
import model.exceptions.MyException;
import model.values.Value;
import model.adt.MyIDictionary;
import model.types.IType;

/**
 * Statement implementing a while loop.  The statement has the form
 * {@code while (exp) stmt}, where {@code exp} is a boolean expression
 * and {@code stmt} is the body of the loop.  Evaluation proceeds by
 * repeatedly evaluating the condition; if it is true, the body and the
 * while statement itself are pushed onto the execution stack so that
 * the body executes and the condition is checked again.  If the
 * condition is false, execution continues with the next statement on
 * the stack.
 */
public class WhileStmt implements IStatement {
    private final IExp exp;
    private final IStatement stmt;

    /**
     * Construct a new while statement.
     *
     * @param exp  the boolean condition expression
     * @param stmt the statement representing the loop body
     */
    public WhileStmt(IExp exp, IStatement stmt) {
        this.exp = exp;
        this.stmt = stmt;
    }

    @Override
    public PrgState execute(PrgState state) throws MyException {
        // evaluate the condition using the symbol table and heap
        Value cond = exp.eval(state.getSymTable(), state.getHeap());
        if (!cond.getType().equals(new BoolType())) {
            throw new MyException("condition exp is not a boolean");
        }
        BoolValue bcond = (BoolValue) cond;
        MyIStack<IStatement> stk = state.getExeStack();
        if (bcond.getValue()) {
            // if true, push this while and then the body to execute body first
            stk.push(new WhileStmt(exp.deepCopy(), stmt.deepCopy()));
            stk.push(stmt);
        }
        // if false, do nothing (while is removed from stack)
        return null;
    }

    @Override
    public IStatement deepCopy() {
        return new WhileStmt(exp.deepCopy(), stmt.deepCopy());
    }

    @Override
    public MyIDictionary<String, IType> typecheck(MyIDictionary<String, IType> typeEnv) throws MyException {
        // Typecheck the condition expression
        IType condType = exp.typecheck(typeEnv);
        if (condType.equals(new BoolType())) {
            // Typecheck the body in the same environment
            stmt.typecheck(typeEnv); // deep copy
            return typeEnv;

        } else {
            throw new MyException("The condition of WHILE has not the type bool");
        }
    }

    @Override
    public String toString() {
        return "while(" + exp.toString() + ") " + stmt.toString();
    }
}