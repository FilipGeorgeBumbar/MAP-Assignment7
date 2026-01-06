package view;

import controller.Controller;
import model.program.PrgState;
import model.values.Value;
import repository.MyIRepository;

import java.util.List;
import java.util.Scanner;

/**
 * Prompts whether to print each step, runs the controller and always
 * prints the program output values at the end.
 */
public class RunExample extends Command {
    private final Controller ctr;

    public RunExample(String key, String description, Controller ctr) {
        super(key, description);
        this.ctr = ctr;
    }

    @Override
    public void execute() {
        Scanner scanner = new Scanner(System.in); // do not close System.in
        try {
            System.out.print("Print each step? (y/n): ");
            String ans = scanner.nextLine().trim().toLowerCase();
            boolean displayEachStep = ans.equals("y") || ans.equals("yes");
            ctr.setDisplayFlag(displayEachStep);

            ctr.allSteps();

            MyIRepository repo = ctr.getRepo();
            List<PrgState> prgList = repo.getPrgList();
            System.out.println("Program output:");
            if (!prgList.isEmpty()) {
                // The output list is shared among all program states.  To avoid
                // duplicate printing, display the Out list from the first program only.
                for (Value v : prgList.get(0).getOut().getList()) {
                    System.out.println(v);
                }
            }
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
