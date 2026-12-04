package first.robot.mechanisms.example;

import org.wpilib.hardware.bus.CANPort;

import com.team4198.lib.mechanisms.Motor;
import com.team4198.lib.mechanisms.SimpleMotorMechanismConstants;

public class ExampleConstants {

    public static final CANPort CAN_PORT = CANPort.CAN_D1; // TODO: Set CANPort

    public static final int MOTOR_ID = 14; // TODO: Set Motor ID

    public static final double MOTOR_SPEED = 0.5;

    public static final SimpleMotorMechanismConstants CONFIG = new SimpleMotorMechanismConstants("Example Mechanism");

    static {
        CONFIG.setLeader(
            Motor.neo550(CAN_PORT, MOTOR_ID)
                .inverted(true)
                .configure()
        );
    }
}
