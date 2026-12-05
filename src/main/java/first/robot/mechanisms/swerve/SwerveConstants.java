package first.robot.mechanisms.swerve;

import static org.wpilib.units.Units.Milliseconds;

import org.wpilib.math.controller.PIDController;
import org.wpilib.units.measure.Time;

public class SwerveConstants {
    
    public static final PIDController TRANSLATION_PID = new PIDController(4, 0, 0);

    public static final PIDController ROTATION_PID = new PIDController(3, 0, 0);

    public static final double DEADBAND = 0.05;

    public static final double SPEED_SCALE = 0.5;

    public static final Time SIMULATION_PERIOD = Milliseconds.of(1);
}
