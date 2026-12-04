package first.robot.opmode;

import org.wpilib.command3.Scheduler;
import org.wpilib.command3.button.RobotModeTriggers;
import org.wpilib.opmode.PeriodicOpMode;
import org.wpilib.opmode.Teleop;

import first.robot.Robot;
import yams.commands3.swerve.SwerveInputStream;

@Teleop(name = "Teleop")
public class TeleopMode extends PeriodicOpMode {
    
    private final Robot robot;

    private final SwerveInputStream stream;

    public TeleopMode(Robot robot) {
        this.robot = robot;

        stream = SwerveInputStream.of(
            robot.swerve.getDrive(),
            () -> -robot.driver.getLeftY(),
            () -> -robot.driver.getLeftX()
        )
        .withControllerRotationAxis(
            () -> -robot.driver.getRightX()
        )
        .withDeadband(0.05)
        .withScaleTranslation(0.5)
        .withScaleRotation(0.5)
        .withAllianceRelativeControl();
    }

    /* Called periodically when the robot is disabled */
    @Override
    public void disabledPeriodic() {}

    /* Called once when the robot is enabled */
    @Override
    public void start() {}

    /* Called periodically when enabled */
    @Override
    public void periodic() {
        RobotModeTriggers.teleop().whileTrue(
            robot.swerve.driveCommand(stream)
        );
    }

    /* Called when the robot is disabled */
    @Override
    public void end() {
        Scheduler.getDefault().cancelAll();
    }

    /* Called when the op mode is switched */
    @Override
    public void close() {}


}
