package first.robot;

import org.wpilib.command3.button.CommandXboxController;

public class RobotContainer {
    private static RobotContainer INSTANCE;

    private final CommandXboxController driver = new CommandXboxController(0);
    private final CommandXboxController operator = new CommandXboxController(1);

    public static RobotContainer getInstance() {
        if (INSTANCE == null) {
            INSTANCE = new RobotContainer();
        }

        return INSTANCE;
    }

    public RobotContainer() {
        configureBindings("None");
    }

    /* Configures button bindings based on the operational mode */
    public void configureBindings(String opMode) {
        defaultBinds();
        switch (opMode) {
            case "Teleop":
                teleopBinds();
                break;
            case "Auto":
                autoBinds();
                break;
            case "Test":
                testBinds();
                break;
        }
    }

    /* Always binded binds should go here */
    public void defaultBinds() {}

    /* Binds that should only be active during teleop should go here */
    public void teleopBinds() {}

    /* Binds that should only be active during auto should go here */
    public void autoBinds() {}

    /* Binds that should only be active during test should go here */
    public void testBinds() {}
}
