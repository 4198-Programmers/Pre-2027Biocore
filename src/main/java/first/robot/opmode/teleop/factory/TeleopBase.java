package first.robot.opmode.teleop.factory;

import org.wpilib.command3.Scheduler;
import org.wpilib.command3.button.CommandXboxController;
import org.wpilib.opmode.PeriodicOpMode;

import first.robot.Robot;
import yams.commands3.swerve.SwerveInputStream;

public class TeleopBase extends PeriodicOpMode {

    protected final Robot robot;

    protected final TeleopUser user;

    protected final CommandXboxController driver;

    protected final CommandXboxController operator;

    protected final SwerveInputStream stream;

    public TeleopBase(Robot robot, TeleopUser user) {
        
        this.robot = robot;

        this.user = user;

        this.driver = new CommandXboxController(0);

        this.operator = new CommandXboxController(1);

        stream = SwerveInputStream.of(
            robot.swerve.getDrive(),
            () -> user.translationModifier().applyAsDouble(-driver.getLeftY()),
            () -> user.translationModifier().applyAsDouble(-driver.getLeftX())
        )
        .withControllerRotationAxis(
            () -> user.rotationModifier().applyAsDouble(-driver.getRightX())
        )
        .withDeadband(user.deadband())
        .withAllianceRelativeControl();

        configureBindings();
    }

    /* Use this method to set controller bindings */
    protected void configureBindings() {}

    /* Called periodically when the robot is disabled */
    @Override
    public void disabledPeriodic() {}

    /* Called once when the robot is enabled */
    @Override
    public void start() {
        robot.swerve.setDefaultCommand(
            robot.swerve.driveCommand(stream)
        );
    }

    /* Called periodically when enabled */
    @Override
    public void periodic() {}

    /* Called when the robot is disabled */
    @Override
    public void end() {
        Scheduler.getDefault().cancelAll();
    }

    /* Called when the op mode is switched */
    @Override
    public void close() {}


}
