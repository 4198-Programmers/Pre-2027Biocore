package first.robot;

import org.wpilib.command3.button.CommandXboxController;

import first.robot.mechanisms.example.ExampleMechanism;
import first.robot.mechanisms.example.ExampleMechanismConstants;

public class RobotContainer {
    private static RobotContainer INSTANCE;

    // The robot's controllers are defined here...
    private CommandXboxController driver = new CommandXboxController(0);
    private CommandXboxController operator = new CommandXboxController(1);

    // The robot's mechanisms are defined here...
    private final ExampleMechanism rollerExample = new ExampleMechanism();

    public static RobotContainer getInstance() {
        if (INSTANCE == null) {
            INSTANCE = new RobotContainer();
        }

        return INSTANCE;
    }

    public RobotContainer() {
        configureBindings("None");
    }

    private void clearButtonBindings() {
        driver = new CommandXboxController(0);
        operator = new CommandXboxController(1);
    }

    /* Configures button bindings based on the operational mode */
    public void configureBindings(String opMode) {

        clearButtonBindings();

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

    /* Always binded bindings should go here */
    public void defaultBinds() {

        operator.a().whileTrue(
            rollerExample.runAtPercentCommand(ExampleMechanismConstants.MOTOR_SPEED)
        );
    }

    /* Binds that should only be active during teleop should go here */
    public void teleopBinds() {}

    /* Binds that should only be active during auto should go here */
    public void autoBinds() {}

    /* Binds that should only be active during test should go here */
    public void testBinds() {}
}
