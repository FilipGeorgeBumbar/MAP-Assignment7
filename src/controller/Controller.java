package controller;

import model.program.PrgState;
import model.exceptions.MyException;
import repository.MyIRepository;
import model.statements.IStatement;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Controller executes a single program to completion.
 * It prints intermediate/final states only when displayFlag is true.
 */

public class Controller {
    /** Repository storing the list of current program states. */
    private final MyIRepository repo;
    /** Flag to control whether intermediate states are printed to the console. */
    private boolean displayFlag;
    /** Executor service used to run one step for all program states concurrently. */
    private ExecutorService executor;

    public Controller(MyIRepository repo) {
        this.repo = repo;
        this.displayFlag = false;
        this.executor = null;
    }

    public void setDisplayFlag(boolean flag) {
        this.displayFlag = flag;
    }

    public boolean getDisplayFlag() {
        return this.displayFlag;
    }

    /**
     * Return the repository used by this controller.  Exposed so that
     * the view can access the program state or output list after
     * execution without using the display flag.
     *
     * @return the repository instance
     */
    public MyIRepository getRepo() {
        return this.repo;
    }

    /**
     * Remove all completed program states from the provided list.  A program
     * state is considered completed when its execution stack is empty.
     *
     * @param inPrgList list of program states
     * @return a new list containing only the program states that have not completed
     */
    private List<PrgState> removeCompletedPrg(List<PrgState> inPrgList) {
        return inPrgList.stream()
                .filter(PrgState::isNotCompleted)
                .collect(Collectors.toList());
    }

    /**
     * Execute one step for all program states in the list concurrently.  The
     * method logs the state of each program before and after execution, runs
     * one step on each program using an executor service, collects any new
     * program states returned by fork statements and updates the repository.
     *
     * @param prgList list of current program states
     */
    private void oneStepForAllPrg(List<PrgState> prgList) throws MyException {
        // log the current program states before execution
        for (PrgState prg : prgList) {
            repo.logPrgStateExec(prg);
            // If displayFlag is set, also print the state before executing a step
            if (displayFlag) {
                System.out.println(prg);
            }
        }
        // prepare callables for one step execution
        List<Callable<PrgState>> callList = prgList.stream()
                .map((PrgState p) -> (Callable<PrgState>) (() -> p.oneStep()))
                .collect(Collectors.toList());
        try {
            // execute all callables concurrently
            List<Future<PrgState>> futures = executor.invokeAll(callList);
            // collect new program states created by fork statements
            List<PrgState> newPrgList = futures.stream()
                    .map(f -> {
                        try {
                            return f.get();
                        } catch (Exception e) {
                            throw new RuntimeException(e.getMessage());
                        }
                    })
                    .filter(p -> p != null)
                    .collect(Collectors.toList());
            // add the newly created threads to the list of existing threads
            prgList.addAll(newPrgList);
        // log the current program states after execution
        for (PrgState prg : prgList) {
            repo.logPrgStateExec(prg);
        }
        // if displayFlag is set, print each program state to the console so the
        // user can see the intermediate state of every thread.  We print
        // after logging the state to ensure that the state shown matches
        // exactly what was written to the log file.
        if (displayFlag) {
            for (PrgState prg : prgList) {
                System.out.println(prg);
            }
        }
        // update the repository
        repo.setPrgList(prgList);
        } catch (InterruptedException e) {
            throw new MyException(e.getMessage());
        }
    }

    /**
     * Conservative garbage collector for concurrent programs.  It collects
     * addresses reachable from any symbol table of any program state and
     * keeps in the heap only those entries whose keys appear in this set.
     *
     * @param prgList list of program states
     * @param heap    the current heap content
     * @return a new heap containing only the reachable entries
     */
    private java.util.Map<Integer, model.values.Value> conservativeGarbageCollector(List<PrgState> prgList,
                                                                                     java.util.Map<Integer, model.values.Value> heap) {
        java.util.List<Integer> symTableAddresses = new java.util.ArrayList<>();
        for (PrgState prg : prgList) {
            symTableAddresses.addAll(getAddrFromSymTable(prg.getSymTable().getContent().values(), heap));
        }
        java.util.Map<Integer, model.values.Value> newHeap = new java.util.HashMap<>();
        for (java.util.Map.Entry<Integer, model.values.Value> entry : heap.entrySet()) {
            if (symTableAddresses.contains(entry.getKey())) {
                newHeap.put(entry.getKey(), entry.getValue());
            }
        }
        return newHeap;
    }

    /**
     * Execute all program states until completion using concurrency.  This
     * method sets up an executor service, repeatedly executes one step for
     * all program states, performs garbage collection across all states and
     * removes completed states until none remain.
     */
    public void allSteps() throws MyException {
        // create a fixed thread pool with 2 threads
        executor = Executors.newFixedThreadPool(2);
        // get the list of program states from the repository
        List<PrgState> prgList = removeCompletedPrg(repo.getPrgList());
        while (!prgList.isEmpty()) {
            // perform conservative garbage collection across all program states
            java.util.Map<Integer, model.values.Value> newHeap = conservativeGarbageCollector(prgList, prgList.get(0).getHeap().getContent());
            // update the shared heap content
            prgList.get(0).getHeap().setContent(newHeap);
            // execute one step for all program states
            oneStepForAllPrg(prgList);
            // remove completed program states
            prgList = removeCompletedPrg(repo.getPrgList());
        }
        // shut down the executor service
        executor.shutdownNow();
    }

    /**
     * Collect all heap addresses reachable from the symbol table and heap values.
     * Starting with the addresses referenced directly in the symbol table,
     * traverse the heap and collect addresses referenced by values stored in the
     * heap to ensure transitive closure of references.  This avoids collecting
     * heap entries that are still reachable indirectly through other heap
     * entries.
     *
     * @param symTableValues the collection of values from the symbol table
     * @param heap           the current heap content
     * @return a list of all reachable heap addresses
     */
    private java.util.List<Integer> getAddrFromSymTable(java.util.Collection<model.values.Value> symTableValues,
                                                         java.util.Map<Integer, model.values.Value> heap) {
        java.util.Set<Integer> addresses = new java.util.HashSet<>();
        java.util.Queue<Integer> worklist = new java.util.ArrayDeque<>();
        // collect addresses directly referenced in the symbol table
        for (model.values.Value val : symTableValues) {
            if (val instanceof model.values.RefValue ref) {
                int addr = ref.getAddress();
                if (addr != 0 && addresses.add(addr)) {
                    worklist.add(addr);
                }
            }
        }
        // traverse heap references transitively
        while (!worklist.isEmpty()) {
            int current = worklist.remove();
            model.values.Value heapVal = heap.get(current);
            if (heapVal instanceof model.values.RefValue refVal) {
                int nestedAddr = refVal.getAddress();
                if (nestedAddr != 0 && addresses.add(nestedAddr)) {
                    worklist.add(nestedAddr);
                }
            }
        }
        return new java.util.ArrayList<>(addresses);
    }

    /**
     * Filter the heap to retain only those entries whose addresses appear in the
     * provided list.  Entries with addresses not in the list are discarded.  The
     * returned map is a fresh copy and does not modify the original heap map.
     *
     * @param symTableAddr list of addresses reachable from the symbol table and heap
     * @param heap         the current heap content
     * @return a new map containing only reachable heap entries
     */
    private java.util.Map<Integer, model.values.Value> unsafeGarbageCollector(java.util.List<Integer> symTableAddr,
                                                                              java.util.Map<Integer, model.values.Value> heap) {
        java.util.Map<Integer, model.values.Value> newHeap = new java.util.HashMap<>();
        for (java.util.Map.Entry<Integer, model.values.Value> entry : heap.entrySet()) {
            if (symTableAddr.contains(entry.getKey())) {
                newHeap.put(entry.getKey(), entry.getValue());
            }
        }
        return newHeap;
    }
}
