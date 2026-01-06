package main;

import controller.Controller;
import model.adt.*;
import model.expressions.*;
import model.statements.*;
import model.types.*;
import model.values.*;
import model.adt.MyHeap;
import model.adt.MyIHeap;
import model.types.RefType;
import model.statements.NewStmt;
import model.statements.WriteHeapStmt;
import model.expressions.ReadHeapExp;
import model.program.PrgState;
import repository.MyIRepository;
import repository.MyRepository;
import view.TextMenu;
import view.ExitCommand;
import view.RunExample;
import model.exceptions.MyException;
import model.adt.MyDictionary;
import model.types.IType;

/**
 * Entry point of the toy language interpreter.  Defines a few
 * example programs, constructs their program states and controllers
 * and registers them with the text menu.  Users can choose which
 * example to run.  Each example will be executed completely and the
 * results printed on the console.
 */
public class Interpreter {
    public static void main(String[] args) {
        // Example 1: int v; v=2; print(v)
        IStatement ex1 = new CompStmt(
                new VarDeclStmt("v", new IntType()),
                new CompStmt(
                        new AssignStmt("v", new ValueExp(new IntValue(2))),
                        new PrintStmt(new VarExp("v"))
                )
        );
        // Perform type checking for example 1
        try {
            ex1.typecheck(new MyDictionary<String, IType>());
        } catch (MyException e) {
            System.out.println("Type check error in example 1: " + e.getMessage());
        }

        // Build program state for example 1
        MyIStack<IStatement> stack1 = new MyStack<>();
        MyIDictionary<String, Value> symTable1 = new MyDictionary<>();
        MyIList<Value> out1 = new MyList<>();
        MyIFileTable fileTable1 = new MyFileTable();
        MyIHeap heap1 = new MyHeap();
        PrgState prg1 = new PrgState(stack1, symTable1, out1, fileTable1, heap1, ex1);
        MyIRepository repo1 = new MyRepository(prg1, "log1.txt");
        Controller ctr1 = new Controller(repo1);

        // Example 2: int a; int b; a = 2+3*5; b = a+1; print(b)
        IStatement ex2 = new CompStmt(
                new VarDeclStmt("a", new IntType()),
                new CompStmt(
                        new VarDeclStmt("b", new IntType()),
                        new CompStmt(
                                new AssignStmt("a",
                                        new ArithExp('+', new ValueExp(new IntValue(2)),
                                                new ArithExp('*', new ValueExp(new IntValue(3)), new ValueExp(new IntValue(5))))),
                                new CompStmt(
                                        new AssignStmt("b", new ArithExp('+', new VarExp("a"), new ValueExp(new IntValue(1)))),
                                        new PrintStmt(new VarExp("b"))
                                )
                        )
                )
        );
        // Perform type checking for example 2
        try {
            ex2.typecheck(new MyDictionary<String, IType>());
        } catch (MyException e) {
            System.out.println("Type check error in example 2: " + e.getMessage());
        }

        MyIStack<IStatement> stack2 = new MyStack<>();
        MyIDictionary<String, Value> symTable2 = new MyDictionary<>();
        MyIList<Value> out2 = new MyList<>();
        MyIFileTable fileTable2 = new MyFileTable();
        MyIHeap heap2 = new MyHeap();
        PrgState prg2 = new PrgState(stack2, symTable2, out2, fileTable2, heap2, ex2);
        MyIRepository repo2 = new MyRepository(prg2, "log2.txt");
        Controller ctr2 = new Controller(repo2);

        // Example 3: bool a; int v; a = true; if(a) then v=2 else v=3; print(v)
        IStatement ex3 = new CompStmt(
                new VarDeclStmt("a", new BoolType()),
                new CompStmt(
                        new VarDeclStmt("v", new IntType()),
                        new CompStmt(
                                new AssignStmt("a", new ValueExp(new BoolValue(true))),
                                new CompStmt(
                                        new IfStmt(new VarExp("a"),
                                                new AssignStmt("v", new ValueExp(new IntValue(2))),
                                                new AssignStmt("v", new ValueExp(new IntValue(3)))),
                                        new PrintStmt(new VarExp("v"))
                                )
                        )
                )
        );
        // Perform type checking for example 3
        try {
            ex3.typecheck(new MyDictionary<String, IType>());
        } catch (MyException e) {
            System.out.println("Type check error in example 3: " + e.getMessage());
        }

        MyIStack<IStatement> stack3 = new MyStack<>();
        MyIDictionary<String, Value> symTable3 = new MyDictionary<>();
        MyIList<Value> out3 = new MyList<>();
        MyIFileTable fileTable3 = new MyFileTable();
        MyIHeap heap3 = new MyHeap();
        PrgState prg3 = new PrgState(stack3, symTable3, out3, fileTable3, heap3, ex3);
        MyIRepository repo3 = new MyRepository(prg3, "log3.txt");
        Controller ctr3 = new Controller(repo3);

        // Example 4: string varf; varf = "test.in"; openRFile(varf);
        // int varc; readFile(varf, varc); print(varc); readFile(varf, varc); print(varc); closeRFile(varf)
        IStatement ex4 = new CompStmt(
                new VarDeclStmt("varf", new StringType()),
                new CompStmt(
                        new AssignStmt("varf", new ValueExp(new StringValue("test.in"))),
                        new CompStmt(
                                new OpenRFileStmt(new VarExp("varf")),
                                new CompStmt(
                                        new VarDeclStmt("varc", new IntType()),
                                        new CompStmt(
                                                new ReadFileStmt(new VarExp("varf"), "varc"),
                                                new CompStmt(
                                                        new PrintStmt(new VarExp("varc")),
                                                        new CompStmt(
                                                                new ReadFileStmt(new VarExp("varf"), "varc"),
                                                                new CompStmt(
                                                                        new PrintStmt(new VarExp("varc")),
                                                                        new CloseRFileStmt(new VarExp("varf"))
                                                                )
                                                        )
                                                )
                                        )
                                )
                        )
                )
        );
        // Perform type checking for example 4
        try {
            ex4.typecheck(new MyDictionary<String, IType>());
        } catch (MyException e) {
            System.out.println("Type check error in example 4: " + e.getMessage());
        }

        MyIStack<IStatement> stack4 = new MyStack<>();
        MyIDictionary<String, Value> symTable4 = new MyDictionary<>();
        MyIList<Value> out4 = new MyList<>();
        MyIFileTable fileTable4 = new MyFileTable();
        MyIHeap heap4 = new MyHeap();
        PrgState prg4 = new PrgState(stack4, symTable4, out4, fileTable4, heap4, ex4);
        MyIRepository repo4 = new MyRepository(prg4, "log4.txt");
        Controller ctr4 = new Controller(repo4);

        // Example 5: relational expressions demonstration
        IStatement ex5 = new CompStmt(
                new VarDeclStmt("r", new BoolType()),
                new CompStmt(
                        new AssignStmt("r", new RelationalExp(new ValueExp(new IntValue(5)), new ValueExp(new IntValue(2)), ">")),
                        new CompStmt(
                                new PrintStmt(new VarExp("r")),
                                new CompStmt(
                                        new AssignStmt("r", new RelationalExp(new ValueExp(new IntValue(5)), new ValueExp(new IntValue(5)), "==")),
                                        new CompStmt(
                                                new PrintStmt(new VarExp("r")),
                                                new CompStmt(
                                                        new AssignStmt("r", new RelationalExp(new ValueExp(new IntValue(5)), new ValueExp(new IntValue(6)), "!=")),
                                                        new PrintStmt(new VarExp("r"))
                                                )
                                        )
                                )
                        )
                )
        );
        // Perform type checking for example 5
        try {
            ex5.typecheck(new MyDictionary<String, IType>());
        } catch (MyException e) {
            System.out.println("Type check error in example 5: " + e.getMessage());
        }

        MyIStack<IStatement> stack5 = new MyStack<>();
        MyIDictionary<String, Value> symTable5 = new MyDictionary<>();
        MyIList<Value> out5 = new MyList<>();
        MyIFileTable fileTable5 = new MyFileTable();
        MyIHeap heap5 = new MyHeap();
        PrgState prg5 = new PrgState(stack5, symTable5, out5, fileTable5, heap5, ex5);
        MyIRepository repo5 = new MyRepository(prg5, "log5.txt");
        Controller ctr5 = new Controller(repo5);

        // Example 6: heap allocation and read demonstration
        // Program: Ref int v; new(v, 20); print(v); print(rH(v))
        IStatement ex6 = new CompStmt(
                new VarDeclStmt("v", new RefType(new IntType())),
                new CompStmt(
                        new NewStmt("v", new ValueExp(new IntValue(20))),
                        new CompStmt(
                                new PrintStmt(new VarExp("v")),
                                new PrintStmt(new ReadHeapExp(new VarExp("v")))
                        )
                )
        );
        // Perform type checking for example 6
        try {
            ex6.typecheck(new MyDictionary<String, IType>());
        } catch (MyException e) {
            System.out.println("Type check error in example 6: " + e.getMessage());
        }
        MyIStack<IStatement> stack6 = new MyStack<>();
        MyIDictionary<String, Value> symTable6 = new MyDictionary<>();
        MyIList<Value> out6 = new MyList<>();
        MyIFileTable fileTable6 = new MyFileTable();
        MyIHeap heap6 = new MyHeap();
        PrgState prg6 = new PrgState(stack6, symTable6, out6, fileTable6, heap6, ex6);
        MyIRepository repo6 = new MyRepository(prg6, "log6.txt");
        Controller ctr6 = new Controller(repo6);

        // Example 7: heap write demonstration
        // Program: Ref int v; new(v, 20); print(rH(v)); writeHeap(v, 30); print(rH(v))
        IStatement ex7 = new CompStmt(
                new VarDeclStmt("v", new RefType(new IntType())),
                new CompStmt(
                        new NewStmt("v", new ValueExp(new IntValue(20))),
                        new CompStmt(
                                new PrintStmt(new ReadHeapExp(new VarExp("v"))),
                                new CompStmt(
                                        new WriteHeapStmt("v", new ValueExp(new IntValue(30))),
                                        new PrintStmt(new ReadHeapExp(new VarExp("v")))
                                )
                        )
                )
        );
        // Perform type checking for example 7
        try {
            ex7.typecheck(new MyDictionary<String, IType>());
        } catch (MyException e) {
            System.out.println("Type check error in example 7: " + e.getMessage());
        }
        MyIStack<IStatement> stack7 = new MyStack<>();
        MyIDictionary<String, Value> symTable7 = new MyDictionary<>();
        MyIList<Value> out7 = new MyList<>();
        MyIFileTable fileTable7 = new MyFileTable();
        MyIHeap heap7 = new MyHeap();
        PrgState prg7 = new PrgState(stack7, symTable7, out7, fileTable7, heap7, ex7);
        MyIRepository repo7 = new MyRepository(prg7, "log7.txt");
        Controller ctr7 = new Controller(repo7);

        // Example 8: while loop demonstration
        // Program: int v; v=4; while (v > 0) { print(v); v = v - 1; } print(v)
        IStatement ex8 = new CompStmt(
                new VarDeclStmt("v", new IntType()),
                new CompStmt(
                        new AssignStmt("v", new ValueExp(new IntValue(4))),
                        new CompStmt(
                                new WhileStmt(
                                        new RelationalExp(new VarExp("v"), new ValueExp(new IntValue(0)), ">"),
                                        new CompStmt(
                                                new PrintStmt(new VarExp("v")),
                                                new AssignStmt("v", new ArithExp('-', new VarExp("v"), new ValueExp(new IntValue(1))))
                                        )
                                ),
                                new PrintStmt(new VarExp("v"))
                        )
                )
        );
        // Perform type checking for example 8
        try {
            ex8.typecheck(new MyDictionary<String, IType>());
        } catch (MyException e) {
            System.out.println("Type check error in example 8: " + e.getMessage());
        }
        MyIStack<IStatement> stack8 = new MyStack<>();
        MyIDictionary<String, Value> symTable8 = new MyDictionary<>();
        MyIList<Value> out8 = new MyList<>();
        MyIFileTable fileTable8 = new MyFileTable();
        MyIHeap heap8 = new MyHeap();
        PrgState prg8 = new PrgState(stack8, symTable8, out8, fileTable8, heap8, ex8);
        MyIRepository repo8 = new MyRepository(prg8, "log8.txt");
        Controller ctr8 = new Controller(repo8);

        // Example 9: nested references and garbage collection
        // Program: Ref int v; new(v,20); Ref Ref int a; new(a,v); new(v,30); print(rH(rH(a)))
        IStatement ex9 = new CompStmt(
                // declare v as reference to int
                new VarDeclStmt("v", new RefType(new IntType())),
                new CompStmt(
                        new NewStmt("v", new ValueExp(new IntValue(20))),
                        new CompStmt(
                                // declare a as reference to reference to int
                                new VarDeclStmt("a", new RefType(new RefType(new IntType()))),
                                new CompStmt(
                                        // allocate v's value on heap and assign to a
                                        new NewStmt("a", new VarExp("v")),
                                        new CompStmt(
                                                // allocate new int 30 for v
                                                new NewStmt("v", new ValueExp(new IntValue(30))),
                                                // print the value pointed to by a twice (rH(rH(a)))
                                                new PrintStmt(new ReadHeapExp(new ReadHeapExp(new VarExp("a"))))
                                        )
                                )
                        )
                )
        );
        // Perform type checking for example 9
        try {
            ex9.typecheck(new MyDictionary<String, IType>());
        } catch (MyException e) {
            System.out.println("Type check error in example 9: " + e.getMessage());
        }
        MyIStack<IStatement> stack9 = new MyStack<>();
        MyIDictionary<String, Value> symTable9 = new MyDictionary<>();
        MyIList<Value> out9 = new MyList<>();
        MyIFileTable fileTable9 = new MyFileTable();
        MyIHeap heap9 = new MyHeap();
        PrgState prg9 = new PrgState(stack9, symTable9, out9, fileTable9, heap9, ex9);
        MyIRepository repo9 = new MyRepository(prg9, "log9.txt");
        Controller ctr9 = new Controller(repo9);

        // Example 10: concurrent program with fork
        // Program: int v; Ref int a; v=10; new(a,22);
        // fork(wH(a,30); v=32; print(v); print(rH(a)));
        // print(v); print(rH(a))
        IStatement ex10 = new CompStmt(
                new VarDeclStmt("v", new IntType()),
                new CompStmt(
                        new VarDeclStmt("a", new RefType(new IntType())),
                        new CompStmt(
                                new AssignStmt("v", new ValueExp(new IntValue(10))),
                                new CompStmt(
                                        new NewStmt("a", new ValueExp(new IntValue(22))),
                                        new CompStmt(
                                                new ForkStmt(
                                                        new CompStmt(
                                                                new WriteHeapStmt("a", new ValueExp(new IntValue(30))),
                                                                new CompStmt(
                                                                        new AssignStmt("v", new ValueExp(new IntValue(32))),
                                                                        new CompStmt(
                                                                                new PrintStmt(new VarExp("v")),
                                                                                new PrintStmt(new ReadHeapExp(new VarExp("a")))
                                                                        )
                                                                )
                                                        )
                                                ),
                                                new CompStmt(
                                                        new PrintStmt(new VarExp("v")),
                                                        new PrintStmt(new ReadHeapExp(new VarExp("a")))
                                                )
                                        )
                                )
                        )
                )
        );
        // Perform type checking for example 10
        try {
            ex10.typecheck(new MyDictionary<String, IType>());
        } catch (MyException e) {
            System.out.println("Type check error in example 10: " + e.getMessage());
        }
        MyIStack<IStatement> stack10 = new MyStack<>();
        MyIDictionary<String, Value> symTable10 = new MyDictionary<>();
        MyIList<Value> out10 = new MyList<>();
        MyIFileTable fileTable10 = new MyFileTable();
        MyIHeap heap10 = new MyHeap();
        PrgState prg10 = new PrgState(stack10, symTable10, out10, fileTable10, heap10, ex10);
        MyIRepository repo10 = new MyRepository(prg10, "log10.txt");
        Controller ctr10 = new Controller(repo10);

        // Example 11: deliberate type error
        IStatement ex11 = new CompStmt(
                new VarDeclStmt("x", new IntType()),
                new CompStmt(
                        new AssignStmt("x", new ValueExp(new BoolValue(true))),
                        new PrintStmt(new VarExp("x"))
                )
        );
        // Create program state WITHOUT typecheck - error will appear at runtime
        MyIStack<IStatement> stack11 = new MyStack<>();
        MyIDictionary<String, Value> symTable11 = new MyDictionary<>();
        MyIList<Value> out11 = new MyList<>();
        MyIFileTable fileTable11 = new MyFileTable();
        MyIHeap heap11 = new MyHeap();
        PrgState prg11 = new PrgState(stack11, symTable11, out11, fileTable11, heap11, ex11);
        MyIRepository repo11 = new MyRepository(prg11, "log11.txt");
        Controller ctr11 = new Controller(repo11);



        // Create and populate menu
        TextMenu menu = new TextMenu();
        menu.addCommand(new ExitCommand("0", "exit"));
        menu.addCommand(new RunExample("1", ex1.toString(), ctr1));
        menu.addCommand(new RunExample("2", ex2.toString(), ctr2));
        menu.addCommand(new RunExample("3", ex3.toString(), ctr3));
        menu.addCommand(new RunExample("4", ex4.toString(), ctr4));
        menu.addCommand(new RunExample("5", ex5.toString(), ctr5));
        menu.addCommand(new RunExample("6", ex6.toString(), ctr6));
        menu.addCommand(new RunExample("7", ex7.toString(), ctr7));
        menu.addCommand(new RunExample("8", ex8.toString(), ctr8));
        menu.addCommand(new RunExample("9", ex9.toString(), ctr9));
        menu.addCommand(new RunExample("10", ex10.toString(), ctr10));
        menu.addCommand(new RunExample("11", ex11.toString(), ctr11));

        // Show menu - this loops forever
        menu.show();
    }
}