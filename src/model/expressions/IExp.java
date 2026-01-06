package model.expressions;

import model.values.Value;
import model.adt.MyIDictionary;
import model.exceptions.MyException;
import model.adt.MyIHeap;
import model.types.IType;

/**
 * Interface for expressions in the toy language.  Expressions can
 * evaluate themselves in the context of a symbol table to yield a
 * {@link Value}.  Expressions should be immutable and support deep
 * copying such that program state can be cloned without sharing
 * expression instances.
 */
public interface IExp {
    /**
     * Evaluate the expression using values from the given symbol table and heap.
     *
     * @param tbl  the symbol table providing variable bindings
     * @param heap the heap providing dynamically allocated values
     * @return the {@link Value} produced by evaluating this expression
     * @throws MyException if evaluation fails (e.g. undefined variable,
     *                     wrong operand type, division by zero, invalid heap access, etc.)
     */
    Value eval(MyIDictionary<String, Value> tbl, model.adt.MyIHeap heap) throws MyException;

    /**
     * Create a deep copy of this expression.  Deep copying ensures that
     * modifying one program state does not inadvertently modify another
     * through shared expression trees.
     *
     * @return a new expression equivalent to this one
     */
    IExp deepCopy();

    /**
     * Perform static type checking on this expression using the given type environment.
     * The environment maps variable names to their declared types.  Type checking does
     * not inspect the heap; it ensures that operands are used consistently according to
     * their static types.  If the expression is well-typed, the method returns the
     * type of the expression.  Otherwise it throws a {@link MyException}.
     *
     * @param typeEnv the current type environment mapping variable names to types
     * @return the static type of this expression
     * @throws MyException if type checking fails
     */
    IType typecheck(MyIDictionary<String, IType> typeEnv) throws MyException;
}