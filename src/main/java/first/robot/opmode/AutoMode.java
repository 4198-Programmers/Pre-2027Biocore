package first.robot.opmode;

import org.wpilib.opmode.Autonomous;
import org.wpilib.opmode.PeriodicOpMode;

import first.robot.Robot;

@Autonomous(name = "Auto", group = "Autos")
public class AutoMode extends PeriodicOpMode {
    
    private final Robot robot;

    public AutoMode(Robot robot) {
        this.robot = robot;
    }

    @Override
    public void periodic() {
        // Anything you want to do with the robot you can do in here to update it periodically
    }
}
