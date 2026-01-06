package model.statements;

import model.adt.MyIDictionary;
import model.adt.MyIFileTable;
import model.adt.MyIHeap;
import model.program.PrgState;
import model.exceptions.MyException;
import model.values.StringValue;
import model.values.Value;
import model.values.IntValue;
import model.types.StringType;
import model.types.IntType;
import model.expressions.IExp;
import model.types.IType;

import java.io.BufferedReader;
import java.io.IOException;

/**
 * Statement for reading a line from an open file into an integer
 * variable.  It takes an expression that must evaluate to a string
 * (the file name) and a variable name.  The line read is parsed
 * as an integer; if the end of file is reached, the variable is
 * assigned the value 0.  The variable must be declared and have
 * type int.
 */
public class ReadFileStmt implements IStatement {
    private final IExp exp;
    private final String varName;

    public ReadFileStmt(IExp exp, String varName) {
        this.exp = exp;
        this.varName = varName;
    }

    @Override
    public PrgState execute(PrgState state) throws MyException {
        MyIDictionary<String, Value> symTable = state.getSymTable();
        MyIHeap heap = state.getHeap();
        MyIFileTable fileTable = state.getFileTable();
        Value varVal = symTable.lookup(varName);
        if (!varVal.getType().equals(new IntType())) {
            throw new MyException("Variable " + varName + " must be of type int for readFile");
        }
        Value fileVal = exp.eval(symTable, heap);
        if (!fileVal.getType().equals(new StringType())) {
            throw new MyException("File expression is not of type string");
        }
        StringValue fileName = (StringValue) fileVal;
        BufferedReader br = fileTable.lookup(fileName);
        try {
            String line = br.readLine();
            int val;
            if (line == null) {
                val = 0;
            } else {
                try {
                    val = Integer.parseInt(line);
                } catch (NumberFormatException e) {
                    throw new MyException("Could not parse integer from file line: " + line);
                }
            }
            symTable.update(varName, new IntValue(val));
        } catch (IOException e) {
            throw new MyException("Error reading from file: " + fileName);
        }
        return null;
    }

    @Override
    public IStatement deepCopy() {
        return new ReadFileStmt(exp.deepCopy(), varName);
    }

    @Override
    public MyIDictionary<String, IType> typecheck(MyIDictionary<String, IType> typeEnv) throws MyException {
        // Variable must be of type int; expression must be of type string
        IType typeVar = typeEnv.lookup(varName);
        IType typeExp = exp.typecheck(typeEnv);
        if (!typeVar.equals(new IntType())) {
            throw new MyException("ReadFile: variable " + varName + " is not of type int");
        }
        if (!typeExp.equals(new StringType())) {
            throw new MyException("ReadFile: expression is not of type string");
        }
        return typeEnv;
    }

    @Override
    public String toString() {
        return "readFile(" + exp.toString() + ", " + varName + ")";
    }
}