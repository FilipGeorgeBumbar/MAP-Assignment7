package gui;

import controller.Controller;
import model.exceptions.MyException;
import model.program.PrgState;
import model.values.Value;
import model.values.RefValue;

import java.util.*;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.stream.Collectors;

/**
 * Service layer used by the JavaFX GUI.  It wraps a {@link Controller}
 * instance and exposes operations for executing one computational step for
 * all active program states.  The service also performs conservative
 * garbage collection on the shared heap before each step and maintains
 * an executor service for running statements concurrently.
 */
public class ProgramStateService {
    private final Controller controller;
    private ExecutorService executor;

    /**
     * Construct a new service for the given controller.  The executor is
     * lazily created on the first call to {@link #oneStep()}.
     *
     * @param controller the controller managing the repository of program states
     */
    public ProgramStateService(Controller controller) {
        this.controller = controller;
        this.executor = null;
    }

    /**
     * Return the underlying controller.  This can be useful for
     * accessing the repository directly or reading program output.
     *
     * @return the wrapped controller
     */
    public Controller getController() {
        return controller;
    }

    /**
     * Return the current list of program states held by the repository.
     *
     * @return the list of program states
     */
    public List<PrgState> getProgramList() {
        return controller.getRepo().getPrgList();
    }

    /**
     * Remove all completed programs (i.e. those whose execution stack is empty)
     * from the provided list.  The returned list contains only the programs
     * that still have instructions to execute.
     *
     * @param prgList the original list of program states
     * @return a new list without completed programs
     */
    private List<PrgState> removeCompletedPrg(List<PrgState> prgList) {
        return prgList.stream()
                .filter(PrgState::isNotCompleted)
                .collect(Collectors.toList());
    }

    /**
     * Collect all reachable heap addresses starting from the given symbol
     * table values.  Both direct references in the symbol table and
     * transitive references stored in the heap are traversed.
     *
     * @param symTableValues the values in the symbol table
     * @param heap           the current heap content
     * @return a list of reachable heap addresses
     */
    private List<Integer> getAddrFromSymTable(Collection<Value> symTableValues, Map<Integer, Value> heap) {
        Set<Integer> addresses = new HashSet<>();
        Deque<Integer> worklist = new ArrayDeque<>();
        // collect direct references from the symbol table
        for (Value val : symTableValues) {
            if (val instanceof RefValue ref) {
                int addr = ref.getAddress();
                if (addr != 0 && addresses.add(addr)) {
                    worklist.add(addr);
                }
            }
        }
        // follow transitive references on the heap
        while (!worklist.isEmpty()) {
            int current = worklist.removeFirst();
            Value heapVal = heap.get(current);
            if (heapVal instanceof RefValue refVal) {
                int nestedAddr = refVal.getAddress();
                if (nestedAddr != 0 && addresses.add(nestedAddr)) {
                    worklist.addLast(nestedAddr);
                }
            }
        }
        return new ArrayList<>(addresses);
    }

    /**
     * Build a new heap map containing only those entries that are reachable
     * from any symbol table in any program state.  Unreachable entries are
     * discarded.  This conservative collection ensures that heap entries
     * referenced indirectly through other heap entries are also kept.
     *
     * @param prgList the list of program states
     * @param heap    the current heap content
     * @return a new heap map containing only reachable entries
     */
    private Map<Integer, Value> conservativeGarbageCollector(List<PrgState> prgList, Map<Integer, Value> heap) {
        List<Integer> symTableAddresses = new ArrayList<>();
        for (PrgState prg : prgList) {
            symTableAddresses.addAll(getAddrFromSymTable(prg.getSymTable().getContent().values(), heap));
        }
        Map<Integer, Value> newHeap = new HashMap<>();
        for (Map.Entry<Integer, Value> entry : heap.entrySet()) {
            if (symTableAddresses.contains(entry.getKey())) {
                newHeap.put(entry.getKey(), entry.getValue());
            }
        }
        return newHeap;
    }

    /**
     * Execute one computational step for each program in the provided list.
     * The method logs the state of each program before and after execution
     * and collects any new program states created by fork statements.
     *
     * @param prgList the list of current program states
     * @throws MyException if an error occurs during execution
     */
    private void oneStepForAll(List<PrgState> prgList) throws MyException {
        // log current program states before execution
        for (PrgState prg : prgList) {
            controller.getRepo().logPrgStateExec(prg);
        }
        // prepare callables to execute one step for each program
        List<Callable<PrgState>> callList = prgList.stream()
                .map((PrgState p) -> (Callable<PrgState>) p::oneStep)
                .collect(Collectors.toList());
        try {
            // lazily create the executor service
            if (executor == null) {
                executor = Executors.newFixedThreadPool(2);
            }
            // execute all programs concurrently
            List<Future<PrgState>> futures = executor.invokeAll(callList);
            // collect newly created threads
            List<PrgState> newPrgList = new ArrayList<>();
            for (Future<PrgState> future : futures) {
                PrgState p = future.get();
                if (p != null) {
                    newPrgList.add(p);
                }
            }
            // add the new threads to the list
            prgList.addAll(newPrgList);
            // log current program states after execution
            for (PrgState prg : prgList) {
                controller.getRepo().logPrgStateExec(prg);
            }
            // update repository with the new list of programs
            controller.getRepo().setPrgList(prgList);
        } catch (InterruptedException | ExecutionException e) {
            throw new MyException(e.getMessage());
        }
    }

    /**
     * Execute one computational step for all active program states.  Before
     * executing the step the method performs conservative garbage collection
     * on the shared heap.  If no active programs remain an exception is
     * thrown to signal completion.
     *
     * @throws MyException if all programs have completed or an error occurs
     */
    public void oneStep() throws MyException {
        List<PrgState> prgList = removeCompletedPrg(controller.getRepo().getPrgList());
        if (prgList.isEmpty()) {
            throw new MyException("Program execution finished");
        }
        // perform garbage collection before executing the next step
        Map<Integer, Value> newHeap = conservativeGarbageCollector(prgList, prgList.get(0).getHeap().getContent());
        prgList.get(0).getHeap().setContent(newHeap);
        // execute one step for all programs
        oneStepForAll(prgList);
    }

    /**
     * Determine whether all programs in the repository have completed.
     * A program is completed when its execution stack is empty.
     *
     * @return true if no program has instructions left to execute
     */
    public boolean isCompleted() {
        return controller.getRepo().getPrgList().stream().noneMatch(PrgState::isNotCompleted);
    }

    /**
     * Shut down the executor service if it has been created.  This should
     * be called when the program execution is finished to release any
     * resources associated with the thread pool.
     */
    public void shutdownExecutor() {
        if (executor != null) {
            executor.shutdownNow();
            executor = null;
        }
    }
}