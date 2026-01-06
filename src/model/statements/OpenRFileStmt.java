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
import java.io.FileNotFoundException;
import java.io.FileReader;

/**
 * Statement for opening a file for reading.  It takes an expression
 * that must evaluate to a string representing the file path.  If the
 * file is not already open, it creates a {@link BufferedReader} and
 * stores it in the program state's file table.  An exception is
 * thrown if the file is already open or if the expression does not
 * evaluate to a string.
 */
public class OpenRFileStmt implements IStatement {
    private final IExp exp;

    public OpenRFileStmt(IExp exp) {
        this.exp = exp;
    }

    @Override
    public PrgState execute(PrgState state) throws MyException {
        MyIDictionary<String, Value> symTable = state.getSymTable();
        MyIHeap heap = state.getHeap();
        MyIFileTable fileTable = state.getFileTable();
        Value val = exp.eval(symTable, heap);
        if (!val.getType().equals(new StringType())) {
            throw new MyException("Expression in openRFile is not of type string");
        }
        StringValue strVal = (StringValue) val;
        if (fileTable.isDefined(strVal)) {
            throw new MyException("File already open: " + strVal);
        }
        try {
            BufferedReader br = new BufferedReader(new FileReader(strVal.getValue()));
            fileTable.add(strVal, br);
        } catch (FileNotFoundException e) {
            throw new MyException("File not found: " + strVal);
        }
        return null;
    }

    @Override
    public IStatement deepCopy() {
        return new OpenRFileStmt(exp.deepCopy());
    }

    @Override
    public MyIDictionary<String, IType> typecheck(MyIDictionary<String, IType> typeEnv) throws MyException {
        // The expression must have type string
        IType typeExp = exp.typecheck(typeEnv);
        if (typeExp.equals(new StringType())) {
            return typeEnv;
        } else {
            throw new MyException("OpenRFile: expression is not of type string");
        }
    }

    @Override
    public String toString() {
        return "openRFile(" + exp.toString() + ")";
    }
}