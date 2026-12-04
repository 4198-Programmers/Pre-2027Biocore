package first.robot.opmode;

import org.wpilib.command3.Scheduler;
import org.wpilib.opmode.PeriodicOpMode;
import org.wpilib.opmode.Utility;

import first.robot.Robot;

@Utility(name = "Testing")
public class TestMode extends PeriodicOpMode {

    private final Robot robot;

    public TestMode(Robot robot) {
        this.robot = robot;
    }

    /* Called periodically when the robot is disabled */
    @Override
    public void disabledPeriodic() {}

    /* Called once when the robot is enabled */
    @Override
    public void start() {}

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
