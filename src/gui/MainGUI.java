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
import javafx.scene.layout.*;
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

import java.util.*;
import java.util.stream.Collectors;

public class MainGUI extends Application {

    /* ===================== MODEL SYM TABLE ===================== */
    public static class SymRow {
        private final String variable;
        private final String value;

        public SymRow(String variable, String value) {
            this.variable = variable;
            this.value = value;
        }

        public String getVariable() { return variable; }
        public String getValue() { return value; }
    }

    private final List<IStatement> programs = new ArrayList<>();
    private ProgramStateService service;

    // UI
    private TextField nrPrgStatesField;
    private Button runOneStepButton;

    private ListView<Integer> prgStateIdListView;
    private ListView<String> exeStackListView;

    private TableView<SymRow> symTableView;
    private TableView<Map.Entry<Integer, Value>> heapTable;

    private ListView<String> outputListView;
    private ListView<String> fileTableListView;

    @Override
    public void start(Stage primaryStage) {
        initExamples();
        showProgramSelection(primaryStage);
    }

    /* ===================== EXAMPLES (11) ===================== */
    private void initExamples() {

        IStatement ex1 = new CompStmt(
                new VarDeclStmt("v", new IntType()),
                new CompStmt(
                        new AssignStmt("v", new ValueExp(new IntValue(2))),
                        new PrintStmt(new VarExp("v"))
                )
        );
        typeCheck(ex1, 1);
        programs.add(ex1);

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

        IStatement ex11 = new CompStmt(
                new VarDeclStmt("x", new IntType()),
                new CompStmt(
                        new AssignStmt("x", new ValueExp(new BoolValue(true))),
                        new PrintStmt(new VarExp("x"))
                )
        );
        programs.add(ex11);
    }

    private void typeCheck(IStatement stmt, int index) {
        try {
            stmt.typecheck(new MyDictionary<String, IType>());
        } catch (MyException e) {
            System.out.println("Type check error in example " + index + ": " + e.getMessage());
        }
    }

    /* ===================== WINDOW 1: SELECT ===================== */
    private void showProgramSelection(Stage stage) {
        stage.setTitle("Select Program");

        ListView<String> listView = new ListView<>();
        listView.setItems(FXCollections.observableArrayList(
                programs.stream().map(Object::toString).collect(Collectors.toList())
        ));

        Button runButton = new Button("Run selected program");
        runButton.setMaxWidth(Double.MAX_VALUE);

        runButton.setOnAction(e -> {
            int index = listView.getSelectionModel().getSelectedIndex();
            if (index < 0) {
                showAlert(Alert.AlertType.WARNING, "No program selected", "Please select a program.");
                return;
            }
            prepareProgram(programs.get(index));
            showExecutionWindow();
            stage.close();
        });

        VBox root = new VBox(10, new Label("Available programs:"), listView, runButton);
        root.setPadding(new Insets(10));
        VBox.setVgrow(listView, Priority.ALWAYS);

        stage.setScene(new Scene(root, 800, 450));
        stage.show();
    }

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

    /* ===================== WINDOW 2: EXECUTION ===================== */
    private void showExecutionWindow() {
        Stage stage = new Stage();
        stage.setTitle("Toy Language Interpreter - Execution");

        // TOP BAR
        nrPrgStatesField = new TextField();
        nrPrgStatesField.setEditable(false);
        nrPrgStatesField.setPrefWidth(80);

        runOneStepButton = new Button("Run one step");
        runOneStepButton.setOnAction(e -> {
            try {
                service.oneStep();
                updateUI();
                if (service.isCompleted()) {
                    runOneStepButton.setDisable(true);
                    service.shutdownExecutor();
                }
            } catch (MyException ex) {
                showAlert(Alert.AlertType.INFORMATION, "Execution finished", ex.getMessage());
                runOneStepButton.setDisable(true);
                service.shutdownExecutor();
            }
        });

        HBox top = new HBox(10,
                new Label("Number of Program States:"),
                nrPrgStatesField,
                runOneStepButton
        );
        top.setPadding(new Insets(10));

        // LEFT: IDs
        prgStateIdListView = new ListView<>();
        prgStateIdListView.setPrefWidth(160);
        prgStateIdListView.setMaxWidth(160);

        VBox left = new VBox(5, new Label("Program State IDs"), prgStateIdListView);
        left.setPadding(new Insets(10));
        VBox.setVgrow(prgStateIdListView, Priority.ALWAYS);

        // CENTER: ExeStack + SymTable
        exeStackListView = new ListView<>();

        symTableView = new TableView<>();
        symTableView.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<SymRow, String> varCol = new TableColumn<>("Variable");
        varCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getVariable()));

        TableColumn<SymRow, String> valCol = new TableColumn<>("Value");
        valCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getValue()));

        symTableView.getColumns().setAll(varCol, valCol);

        VBox center = new VBox(5,
                new Label("Execution Stack"), exeStackListView,
                new Label("Symbol Table"), symTableView
        );
        center.setPadding(new Insets(10));
        VBox.setVgrow(exeStackListView, Priority.ALWAYS);
        VBox.setVgrow(symTableView, Priority.ALWAYS);

        // RIGHT: Heap + Output + FileTable
        heapTable = new TableView<>();
        heapTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<Map.Entry<Integer, Value>, Integer> addrCol = new TableColumn<>("Address");
        addrCol.setCellValueFactory(d -> new SimpleObjectProperty<>(d.getValue().getKey()));

        TableColumn<Map.Entry<Integer, Value>, String> heapValCol = new TableColumn<>("Value");
        heapValCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getValue().toString()));

        heapTable.getColumns().setAll(addrCol, heapValCol);

        outputListView = new ListView<>();
        fileTableListView = new ListView<>();

        VBox right = new VBox(5,
                new Label("Heap"), heapTable,
                new Label("Output"), outputListView,
                new Label("File Table"), fileTableListView
        );
        right.setPadding(new Insets(10));
        VBox.setVgrow(heapTable, Priority.ALWAYS);
        VBox.setVgrow(outputListView, Priority.ALWAYS);
        VBox.setVgrow(fileTableListView, Priority.ALWAYS);

        // SplitPane pentru proporții corecte (fără spații aiurea)
        SplitPane split = new SplitPane(left, center, right);
        split.setDividerPositions(0.16, 0.62); // left mic, center cel mai mare, right mediu

        // când selectezi alt ID => refresh SymTable & Stack
        prgStateIdListView.getSelectionModel().selectedItemProperty().addListener((obs, oldId, newId) -> {
            if (newId != null) populateSelectedStateDetails(newId);
        });

        BorderPane root = new BorderPane();
        root.setTop(top);
        root.setCenter(split);

        stage.setScene(new Scene(root, 1200, 700));
        stage.show();

        updateUI();
    }

    private void updateUI() {
        List<PrgState> prgStates = service.getProgramList();
        nrPrgStatesField.setText(String.valueOf(prgStates.size()));

        // păstrează selecția curentă dacă există
        Integer selectedId = prgStateIdListView.getSelectionModel().getSelectedItem();

        ObservableList<Integer> ids = FXCollections.observableArrayList(
                prgStates.stream().map(PrgState::getId).collect(Collectors.toList())
        );
        prgStateIdListView.setItems(ids);

        if (!ids.isEmpty()) {
            if (selectedId == null || !ids.contains(selectedId)) {
                prgStateIdListView.getSelectionModel().selectFirst();
                selectedId = prgStateIdListView.getSelectionModel().getSelectedItem();
            } else {
                prgStateIdListView.getSelectionModel().select(selectedId);
            }
            populateSelectedStateDetails(selectedId);
        } else {
            exeStackListView.setItems(FXCollections.emptyObservableList());
            symTableView.setItems(FXCollections.emptyObservableList());
        }

        if (!prgStates.isEmpty()) {
            // Heap (shared)
            heapTable.setItems(FXCollections.observableArrayList(
                    prgStates.get(0).getHeap().getContent().entrySet()
            ));

            // Output (shared)
            outputListView.setItems(FXCollections.observableArrayList(
                    prgStates.get(0).getOut().getList().stream().map(Object::toString).collect(Collectors.toList())
            ));

            // FileTable (shared)
            List<String> files = new ArrayList<>();
            prgStates.get(0).getFileTable().getContent().forEach((k, v) -> files.add(k.getValue()));
            fileTableListView.setItems(FXCollections.observableArrayList(files));
        } else {
            heapTable.setItems(FXCollections.emptyObservableList());
            outputListView.setItems(FXCollections.emptyObservableList());
            fileTableListView.setItems(FXCollections.emptyObservableList());
        }

        // forțează refresh (JavaFX uneori cache-uiește celulele)
        heapTable.refresh();
        symTableView.refresh();
        exeStackListView.refresh();
        outputListView.refresh();
        fileTableListView.refresh();
    }

    private void populateSelectedStateDetails(Integer id) {
        if (id == null) return;

        PrgState selected = service.getProgramList().stream()
                .filter(p -> p.getId() == id)
                .findFirst()
                .orElse(null);

        if (selected == null) return;

        // ExeStack (Iterable -> for-each)
        List<String> stackItems = new ArrayList<>();
        for (IStatement stmt : selected.getExeStack().getAll()) {
            stackItems.add(stmt.toString());
        }
        exeStackListView.setItems(FXCollections.observableArrayList(stackItems));

        // SymTable (convert to SymRow list)
        List<SymRow> rows = new ArrayList<>();
        for (Map.Entry<String, Value> e : selected.getSymTable().getContent().entrySet()) {
            rows.add(new SymRow(e.getKey(), e.getValue().toString()));
        }
        symTableView.setItems(FXCollections.observableArrayList(rows));

        symTableView.refresh();
        exeStackListView.refresh();
    }

    private void showAlert(Alert.AlertType type, String header, String content) {
        Alert alert = new Alert(type);
        alert.setHeaderText(header);
        alert.setContentText(content);
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
