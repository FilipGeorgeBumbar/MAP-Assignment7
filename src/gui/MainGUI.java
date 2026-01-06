package gui;

import controller.Controller;
import javafx.application.Application;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import model.adt.*;
import model.exceptions.MyException;
import model.expressions.*;
import model.program.PrgState;
import model.statements.*;
import model.types.*;
import model.values.*;
import repository.MyIRepository;
import repository.MyRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Entry point for the JavaFX graphical user interface.  This class
 * presents an initial window where the user can select one of the
 * predefined example programs and then opens a second window to
 * execute the selected program step by step.  The main window
 * displays the state of the interpreter including the heap, symbol
 * table, output, file table, list of program identifiers, and the
 * execution stack for the selected program.
 */
public class MainGUI extends Application {
    /**
     * List of example statements available for selection.  Each entry
     * corresponds to one program that can be executed by the interpreter.
     */
    private final List<IStatement> programs = new ArrayList<>();

    /**
     * The service wrapping a controller for the currently running program.
     */
    private ProgramStateService service;

    // UI components for the main execution window
    private TextField nrPrgStatesField;
    private Button runOneStepButton;
    private TableView<Map.Entry<Integer, Value>> heapTable;
    private TableView<Map.Entry<String, Value>> symTableView;
    private ListView<String> exeStackListView;
    private ListView<String> outputListView;
    private ListView<String> fileTableListView;
    private ListView<Integer> prgStateIdListView;

    @Override
    public void start(Stage primaryStage) {
        // load the predefined examples
        initExamples();
        // display the program selection window
        showProgramSelection(primaryStage);
    }

    /**
     * Initialize the list of predefined example programs.  Each example
     * corresponds to one of the tasks from the interpreter assignments.
     * Type checking is performed for examples that require it; any
     * detected type errors are printed to the console but the example
     * remains available for execution.
     */
    private void initExamples() {
        // Example 1: int v; v=2; print(v)
        IStatement ex1 = new CompStmt(
                new VarDeclStmt("v", new IntType()),
                new CompStmt(
                        new AssignStmt("v", new ValueExp(new IntValue(2))),
                        new PrintStmt(new VarExp("v"))
                )
        );
        typeCheck(ex1, 1);
        programs.add(ex1);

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
        typeCheck(ex2, 2);
        programs.add(ex2);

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
        typeCheck(ex3, 3);
        programs.add(ex3);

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
        typeCheck(ex4, 4);
        programs.add(ex4);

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
        typeCheck(ex5, 5);
        programs.add(ex5);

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
        typeCheck(ex6, 6);
        programs.add(ex6);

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
        typeCheck(ex7, 7);
        programs.add(ex7);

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
        typeCheck(ex8, 8);
        programs.add(ex8);

        // Example 9: nested references and garbage collection
        // Program: Ref int v; new(v,20); Ref Ref int a; new(a,v); new(v,30); print(rH(rH(a)))
        IStatement ex9 = new CompStmt(
                new VarDeclStmt("v", new RefType(new IntType())),
                new CompStmt(
                        new NewStmt("v", new ValueExp(new IntValue(20))),
                        new CompStmt(
                                new VarDeclStmt("a", new RefType(new RefType(new IntType()))),
                                new CompStmt(
                                        new NewStmt("a", new VarExp("v")),
                                        new CompStmt(
                                                new NewStmt("v", new ValueExp(new IntValue(30))),
                                                new PrintStmt(new ReadHeapExp(new ReadHeapExp(new VarExp("a"))))
                                        )
                                )
                        )
                )
        );
        typeCheck(ex9, 9);
        programs.add(ex9);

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
        typeCheck(ex10, 10);
        programs.add(ex10);

        // Example 11: deliberate type error (execution will throw an error)
        IStatement ex11 = new CompStmt(
                new VarDeclStmt("x", new IntType()),
                new CompStmt(
                        new AssignStmt("x", new ValueExp(new BoolValue(true))),
                        new PrintStmt(new VarExp("x"))
                )
        );
        // no type check for ex11
        programs.add(ex11);
    }

    /**
     * Perform static type checking for a statement.  Any detected
     * exceptions are printed to the console but do not prevent the
     * program from being added to the examples list.  Each example
     * corresponds to its position in the list (starting from 1).
     *
     * @param stmt the statement to type check
     * @param index the index of the example (used for error messages)
     */
    private void typeCheck(IStatement stmt, int index) {
        try {
            stmt.typecheck(new MyDictionary<String, IType>());
        } catch (MyException e) {
            System.out.println("Type check error in example " + index + ": " + e.getMessage());
        }
    }

    /**
     * Display the initial window that allows the user to select one
     * of the predefined programs to execute.  The window contains a
     * list of program descriptions and a button to launch the selected
     * program.  When a program is chosen the current window is closed
     * and the execution window is opened.
     *
     * @param stage the primary stage provided by the JavaFX runtime
     */
    private void showProgramSelection(Stage stage) {
        stage.setTitle("Select Program");
        ListView<String> listView = new ListView<>();
        // populate the list view with string representations of the programs
        List<String> programDescriptions = programs.stream()
                .map(IStatement::toString)
                .collect(Collectors.toList());
        listView.setItems(FXCollections.observableArrayList(programDescriptions));
        listView.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);

        Button runButton = new Button("Run selected program");
        runButton.setOnAction(event -> {
            int index = listView.getSelectionModel().getSelectedIndex();
            if (index < 0) {
                showAlert(Alert.AlertType.WARNING, "No program selected", "Please select a program to run.");
                return;
            }
            IStatement selectedProgram = programs.get(index);
            // initialize the program state and service
            prepareProgram(selectedProgram);
            // open the execution window
            showExecutionWindow();
            // close the selection stage
            stage.close();
        });

        VBox vbox = new VBox();
        vbox.setPadding(new Insets(10));
        vbox.setSpacing(10);
        vbox.getChildren().addAll(new Label("Available programs:"), listView, runButton);
        Scene scene = new Scene(vbox, 600, 400);
        stage.setScene(scene);
        stage.show();
    }

    /**
     * Create the repository, controller and service for the given program.
     * This method constructs the initial program state with fresh data
     * structures for the stack, symbol table, output list, file table
     * and heap, and wraps it in a repository and controller.
     *
     * @param program the statement representing the root of the AST
     */
    private void prepareProgram(IStatement program) {
        MyIStack<IStatement> stack = new MyStack<>();
        MyIDictionary<String, Value> symTable = new MyDictionary<>();
        MyIList<Value> out = new MyList<>();
        MyIFileTable fileTable = new MyFileTable();
        MyIHeap heap = new MyHeap();
        PrgState state = new PrgState(stack, symTable, out, fileTable, heap, program);
        MyIRepository repo = new MyRepository(state, "logGUI.txt");
        Controller controller = new Controller(repo);
        this.service = new ProgramStateService(controller);
    }

    /**
     * Build and display the main execution window.  This window shows
     * the current interpreter state and provides a button to execute
     * one computational step.  UI components are stored as fields
     * so that they can be updated after each step.
     */
    private void showExecutionWindow() {
        Stage stage = new Stage();
        stage.setTitle("Toy Language Interpreter - Execution");

        // Top bar: number of programs and run button
        Label nrPrgStatesLabel = new Label("Number of Program States:");
        nrPrgStatesField = new TextField();
        nrPrgStatesField.setEditable(false);
        nrPrgStatesField.setPrefWidth(80);
        runOneStepButton = new Button("Run one step");
        runOneStepButton.setOnAction(event -> {
            try {
                service.oneStep();
                updateUI();
                if (service.isCompleted()) {
                    runOneStepButton.setDisable(true);
                    service.shutdownExecutor();
                }
            } catch (MyException e) {
                showAlert(Alert.AlertType.INFORMATION, "Execution finished", e.getMessage());
                runOneStepButton.setDisable(true);
                service.shutdownExecutor();
            }
        });
        HBox topBox = new HBox();
        topBox.setSpacing(10);
        topBox.setPadding(new Insets(10));
        topBox.getChildren().addAll(nrPrgStatesLabel, nrPrgStatesField, runOneStepButton);

        // Left: list of program state IDs
        prgStateIdListView = new ListView<>();
        prgStateIdListView.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);
        // When a program id is selected update the symbol table and stack views
        prgStateIdListView.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                populateSelectedStateDetails(newVal);
            }
        });
        VBox leftBox = new VBox();
        leftBox.setSpacing(5);
        leftBox.setPadding(new Insets(10));
        leftBox.getChildren().addAll(new Label("Program State IDs"), prgStateIdListView);
        leftBox.setPrefWidth(120);

        // Center: execution stack and symbol table
        exeStackListView = new ListView<>();
        symTableView = new TableView<>();
        // define columns for the symbol table
        TableColumn<Map.Entry<String, Value>, String> varNameCol = new TableColumn<>("Variable");
        varNameCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getKey()));
        TableColumn<Map.Entry<String, Value>, String> varValueCol = new TableColumn<>("Value");
        varValueCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getValue().toString()));
        symTableView.getColumns().addAll(varNameCol, varValueCol);
        symTableView.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        VBox centerBox = new VBox();
        centerBox.setSpacing(5);
        centerBox.setPadding(new Insets(10));
        centerBox.getChildren().addAll(new Label("Execution Stack"), exeStackListView, new Label("Symbol Table"), symTableView);
        VBox.setVgrow(exeStackListView, Priority.ALWAYS);
        VBox.setVgrow(symTableView, Priority.ALWAYS);

        // Right: heap table, output list and file table
        heapTable = new TableView<>();
        TableColumn<Map.Entry<Integer, Value>, Integer> addressCol = new TableColumn<>("Address");
        addressCol.setCellValueFactory(data -> new SimpleObjectProperty<>(data.getValue().getKey()));
        TableColumn<Map.Entry<Integer, Value>, String> heapValueCol = new TableColumn<>("Value");
        heapValueCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getValue().toString()));
        heapTable.getColumns().addAll(addressCol, heapValueCol);
        heapTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        outputListView = new ListView<>();
        fileTableListView = new ListView<>();
        VBox rightBox = new VBox();
        rightBox.setSpacing(5);
        rightBox.setPadding(new Insets(10));
        rightBox.getChildren().addAll(new Label("Heap"), heapTable, new Label("Output"), outputListView, new Label("File Table"), fileTableListView);
        VBox.setVgrow(heapTable, Priority.ALWAYS);
        VBox.setVgrow(outputListView, Priority.ALWAYS);
        VBox.setVgrow(fileTableListView, Priority.ALWAYS);

        // Main layout: top bar and three columns
        BorderPane root = new BorderPane();
        root.setTop(topBox);
        HBox mainContent = new HBox();
        mainContent.getChildren().addAll(leftBox, centerBox, rightBox);
        HBox.setHgrow(centerBox, Priority.ALWAYS);
        HBox.setHgrow(rightBox, Priority.ALWAYS);
        root.setCenter(mainContent);

        Scene scene = new Scene(root, 1000, 600);
        stage.setScene(scene);
        stage.show();

        // populate the UI with the initial state
        updateUI();
    }

    /**
     * Update all UI components to reflect the current interpreter state.
     * The number of program states, heap, output, file table, and list
     * of program identifiers are refreshed.  The symbol table and
     * execution stack for the selected program are updated via
     * {@link #populateSelectedStateDetails(Integer)}.
     */
    private void updateUI() {
        List<PrgState> prgStates = service.getProgramList();
        // update number of program states
        nrPrgStatesField.setText(String.valueOf(prgStates.size()));

        // update heap table if at least one program exists
        if (!prgStates.isEmpty()) {
            Map<Integer, Value> heapContent = prgStates.get(0).getHeap().getContent();
            ObservableList<Map.Entry<Integer, Value>> heapItems = FXCollections.observableArrayList(heapContent.entrySet());
            heapTable.setItems(heapItems);
            // update output list
            List<String> outValues = prgStates.get(0).getOut().getList().stream()
                    .map(Value::toString)
                    .collect(Collectors.toList());
            outputListView.setItems(FXCollections.observableArrayList(outValues));
            // update file table
            List<String> fileNames = new ArrayList<>();
            // the file table is shared among all program states; use the first state's table
            prgStates.get(0).getFileTable().getContent().forEach((key, br) -> fileNames.add(key.getValue()));
            fileTableListView.setItems(FXCollections.observableArrayList(fileNames));
        } else {
            heapTable.setItems(FXCollections.emptyObservableList());
            outputListView.setItems(FXCollections.emptyObservableList());
            fileTableListView.setItems(FXCollections.emptyObservableList());
        }
        // update list of program state IDs
        ObservableList<Integer> ids = FXCollections.observableArrayList(
                prgStates.stream().map(PrgState::getId).collect(Collectors.toList()));
        prgStateIdListView.setItems(ids);
        if (!ids.isEmpty()) {
            // select the first id by default if nothing selected
            Integer selected = prgStateIdListView.getSelectionModel().getSelectedItem();
            if (selected == null || !ids.contains(selected)) {
                prgStateIdListView.getSelectionModel().selectFirst();
                selected = prgStateIdListView.getSelectionModel().getSelectedItem();
            }
            populateSelectedStateDetails(selected);
        } else {
            exeStackListView.setItems(FXCollections.emptyObservableList());
            symTableView.setItems(FXCollections.emptyObservableList());
        }
    }

    /**
     * Populate the execution stack and symbol table views for the
     * program with the given identifier.  The selected identifier
     * corresponds to a program state currently in the repository.
     *
     * @param id the unique identifier of the program state to display
     */
    private void populateSelectedStateDetails(Integer id) {
        List<PrgState> prgStates = service.getProgramList();
        PrgState selectedPrg = prgStates.stream()
                .filter(p -> p.getId() == id)
                .findFirst()
                .orElse(null);
        if (selectedPrg == null) {
            return;
        }
        // update execution stack: show top first
        List<String> stackStatements = new ArrayList<>();
        for (Object stmt : selectedPrg.getExeStack().getAll()) {
            stackStatements.add(stmt.toString());
        }
        exeStackListView.setItems(FXCollections.observableArrayList(stackStatements));
        // update symbol table
        Map<String, Value> symTableContent = selectedPrg.getSymTable().getContent();
        ObservableList<Map.Entry<String, Value>> symTableItems = FXCollections.observableArrayList(symTableContent.entrySet());
        symTableView.setItems(symTableItems);
    }

    /**
     * Display an alert dialog with the given title, header and content.
     *
     * @param type   the type of alert (information, warning, etc.)
     * @param header the header text of the alert
     * @param content the content text of the alert
     */
    private void showAlert(Alert.AlertType type, String header, String content) {
        Alert alert = new Alert(type);
        alert.setHeaderText(header);
        alert.setContentText(content);
        alert.showAndWait();
    }

    /**
     * Launch the JavaFX application.  This static entry point is
     * required when launching a JavaFX application from a non-modular
     * environment such as IntelliJ.  It simply delegates to
     * {@link Application#launch}.
     *
     * @param args command line arguments (unused)
     */
    public static void main(String[] args) {
        launch(args);
    }
}