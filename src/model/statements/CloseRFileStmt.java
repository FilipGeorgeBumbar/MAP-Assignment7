package model.statements;

import model.adt.MyIFileTable;
import model.adt.MyIDictionary;
import model.adt.MyIHeap;
import model.expressions.IExp;
import model.program.PrgState;
import model.exceptions.MyException;
import model.values.StringValue;
import model.values.Value;
import model.types.StringType;
import model.types.IType;

import java.io.BufferedReader;
import java.io.IOException;

/**
 * Statement for closing an open file.  It takes an expression that
 * must evaluate to a string representing the file name.  The file
 * must already be open; otherwise an exception is thrown.  Once
 * closed, the file is removed from the file table.
 */
public class CloseRFileStmt implements IStatement {
    private final IExp exp;

    public CloseRFileStmt(IExp exp) {
        this.exp = exp;
    }

    @Override
    public PrgState execute(PrgState state) throws MyException {
        MyIDictionary<String, Value> symTable = state.getSymTable();
        MyIHeap heap = state.getHeap();
        MyIFileTable fileTable = state.getFileTable();
        Value val = exp.eval(symTable, heap);
        if (!val.getType().equals(new StringType())) {
            throw new MyException("Expression in closeRFile is not of type string");
        }
        StringValue fileName = (StringValue) val;
        BufferedReader br = fileTable.lookup(fileName);
        try {
            br.close();
        } catch (IOException e) {
            throw new MyException("Error closing file: " + fileName);
        }
        fileTable.remove(fileName);
        return null;
    }

    @Override
    public IStatement deepCopy() {
        return new CloseRFileStmt(exp.deepCopy());
    }

    @Override
    public MyIDictionary<String, IType> typecheck(MyIDictionary<String, IType> typeEnv) throws MyException {
        // The expression must have type string
        IType typeExp = exp.typecheck(typeEnv);
        if (typeExp.equals(new StringType())) {
            return typeEnv;
        } else {
            throw new MyException("CloseRFile: expression is not of type string");
        }
    }

    @Override
    public String toString() {
        return "closeRFile(" + exp.toString() + ")";
    }
}