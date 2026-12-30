package first.robot.opmode.teleop.factory;

import org.wpilib.command3.Command;
import org.wpilib.command3.Scheduler;
import org.wpilib.command3.button.CommandXboxController;
import org.wpilib.opmode.PeriodicOpMode;

import first.robot.Robot;

public class TeleopBase extends PeriodicOpMode {

    protected final Robot robot;

    protected final TeleopUser user;

    protected final CommandXboxController driver;

    protected final CommandXboxController operator;

    public TeleopBase(Robot robot, TeleopUser user) {
        
        this.robot = robot;

        this.user = user;

        this.driver = new CommandXboxController(0);

        this.operator = new CommandXboxController(1);

        user.bindings().configure(robot, driver, operator);
    }

    /* Called periodically when the robot is disabled */
    @Override
    public void disabledPeriodic() {}

    /* Called once when the robot is enabled */
    @Override
    public void start() {
        Scheduler.getDefault().schedule(
            Command.noRequirements(
                coroutine -> {
                    user.bindings().configure(robot, driver, operator);
                    coroutine.park();
                }
            ).named("Teleop Bindings")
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
