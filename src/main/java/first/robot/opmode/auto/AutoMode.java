package first.robot.opmode.auto;

import static org.wpilib.units.Units.Seconds;

import org.wpilib.command3.Scheduler;
import org.wpilib.opmode.Autonomous;
import org.wpilib.opmode.PeriodicOpMode;

import first.robot.Robot;
import first.robot.mechanisms.example.ExampleConstants;

@Autonomous(name = "Auto", group = "Autos")
public class AutoMode extends PeriodicOpMode {
    
    private final Robot robot;

    public AutoMode(Robot robot) {
        this.robot = robot;
    }

    @Override
    public void start() {
        Scheduler.getDefault().schedule(
            robot.example.setPctTo(ExampleConstants.MOTOR_SPEED)
                .withTimeout(Seconds.of(5.0))
        );
    }

    @Override
    public void periodic() {}

    @Override
    public void end() {
        Scheduler.getDefault().cancelAll();
    }

    
}
