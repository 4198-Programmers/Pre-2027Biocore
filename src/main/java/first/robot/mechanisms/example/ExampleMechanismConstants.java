package first.robot.mechanisms.example;

import org.wpilib.hardware.bus.CANPort;

import com.revrobotics.spark.SparkLowLevel.MotorType;
import com.team4198.lib.mechanisms.Motor;
import com.team4198.lib.mechanisms.SimpleMotorMechanismConstants;
import com.team4198.lib.mechanisms.Motor.ControllerType;

public class ExampleMechanismConstants {

    public static final CANPort CAN_PORT = CANPort.CAN_D1; // TODO: Set CANPort

    public static final int MOTOR_ID = 14; // TODO: Set Motor ID

    public static final MotorType MOTOR_TYPE = MotorType.kBrushless;

    public static final double MOTOR_SPEED = 0.5;

    public static final SimpleMotorMechanismConstants CONFIG = new SimpleMotorMechanismConstants("Example Mechanism");

    static {
        CONFIG.setLeader(
            new Motor(CAN_PORT, MOTOR_ID, MOTOR_TYPE, ControllerType.kSparkMax)
                .inverted(true)
        );
    }
}
