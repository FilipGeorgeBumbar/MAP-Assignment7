package view;

/**
 * Command that terminates the interpreter when executed.
 */
public class ExitCommand extends Command {
    public ExitCommand(String key, String desc) {
        super(key, desc);
    }

    @Override
    public void execute() {
        System.exit(0);
    }
}