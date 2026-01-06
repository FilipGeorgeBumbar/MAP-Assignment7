package model.statements;

import model.program.PrgState;
import model.exceptions.MyException;
import model.adt.MyIDictionary;
import model.types.IType;

/**
 * Interface for statements in the toy language.  Statements modify
 * the program state and may throw interpreter exceptions when
 * conditions are violated (e.g. undeclared variables, type
 * mismatches).  Statements should support deep copying so that
 * program threads can be cloned.
 */
public interface IStatement {
    /**
     * Execute the statement on the given program state.  The
     * execution may modify the execution stack, the symbol table,
     * output or other state components.
     *
     * @param state the current program state
     * @return the updated program state
     * @throws MyException if execution encounters an error
     */
    PrgState execute(PrgState state) throws MyException;

    /**
     * Create a deep copy of this statement.  Deep copying ensures that
     * separate program threads do not share statement subtrees.
     *
     * @return a new statement equivalent to this one
     */
    IStatement deepCopy();

    /**
     * Perform static type checking on this statement using the provided type environment.
     * The environment maps variable names to their declared types.  Type checking ensures
     * that variables are used consistently and that assignments and expressions respect
     * declared types.  If the statement is well-typed, the method returns the potentially
     * updated type environment.  Otherwise it throws a {@link MyException}.
     *
     * @param typeEnv the current type environment mapping variable names to types
     * @return the (possibly updated) type environment after this statement
     * @throws MyException if type checking fails
     */
    MyIDictionary<String, IType> typecheck(MyIDictionary<String, IType> typeEnv) throws MyException;
}