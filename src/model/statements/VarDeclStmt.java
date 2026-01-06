package model.statements;

import model.program.PrgState;
import model.adt.MyIDictionary;
import model.types.IType;
import model.values.Value;
import model.exceptions.MyException;

/**
 * Statement representing a variable declaration.  When executed it
 * introduces a new variable of the given type into the symbol table
 * and initialises it with the default value of that type.
 * Redeclaring an already existing variable results in a
 * {@link MyException}.
 */
public class VarDeclStmt implements IStatement {
    private final String name;
    private final IType type;

    public VarDeclStmt(String name, IType type) {
        this.name = name;
        this.type = type;
    }

    @Override
    public PrgState execute(PrgState state) throws MyException {
        MyIDictionary<String, Value> symTable = state.getSymTable();
        if (symTable.isDefined(name)) {
            throw new MyException("Variable " + name + " is already declared");
        }
        symTable.put(name, type.defaultValue());
        return null;
    }

    @Override
    public String toString() {
        return type.toString() + " " + name;
    }

    @Override
    public IStatement deepCopy() {
        return new VarDeclStmt(name, type);
    }

    @Override
    public MyIDictionary<String, IType> typecheck(MyIDictionary<String, IType> typeEnv) throws MyException {
        // Add the new variable and its type to the type environment
        typeEnv.put(name, type);
        return typeEnv;
    }
}