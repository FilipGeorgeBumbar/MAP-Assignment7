package view;

/**
 * Base class for commands used by the text menu.  A command has a
 * key used to identify it in the menu and a human–readable
 * description.  Subclasses implement the {@code execute} method to
 * perform the command's specific action.
 */
public abstract class Command {
    private final String key;
    private final String description;

    public Command(String key, String description) {
        this.key = key;
        this.description = description;
    }

    /**
     * Execute the command.  Concrete subclasses must provide an
     * implementation.
     */
    public abstract void execute();

    /**
     * Return the key associated with this command.
     *
     * @return the key string
     */
    public String getKey() {
        return key;
    }

    /**
     * Return the description of this command.
     *
     * @return the description string
     */
    public String getDescription() {
        return description;
    }
}