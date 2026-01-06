package view;

import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;
import java.util.LinkedHashMap;

/**
 * Textual user interface presenting a menu of commands to the user.
 * Commands can be registered with keys and descriptions.  The menu
 * loops indefinitely asking the user to choose a command key and
 * executes the corresponding command.  Invalid options are
 * reported and the menu is shown again.
 */
public class TextMenu {
    private final Map<String, Command> commands;

    public TextMenu() {
        this.commands = new LinkedHashMap<>();
    }

    /**
     * Register a new command with the menu.  If another command with
     * the same key exists it will be overwritten.
     *
     * @param c the command to add
     */
    public void addCommand(Command c) {
        commands.put(c.getKey(), c);
    }

    private void printMenu() {
        for (Command com : commands.values()) {
            String line = String.format("%4s : %s", com.getKey(), com.getDescription());
            System.out.println(line);
        }
    }

    /**
     * Show the menu and execute the selected command.  This method
     * never returns; it terminates the program when an ExitCommand
     * executes.
     */
    public void show() {
        Scanner scanner = new Scanner(System.in);
        while (true) {
            printMenu();
            System.out.print("Input the option: ");
            String key = scanner.nextLine();
            Command com = commands.get(key);
            if (com == null) {
                System.out.println("Invalid Option");
                continue;
            }
            com.execute();
        }
    }
}