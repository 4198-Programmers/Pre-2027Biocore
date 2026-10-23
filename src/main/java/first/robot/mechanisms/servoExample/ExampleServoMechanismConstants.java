package first.robot.mechanisms.servoExample;

import org.wpilib.hardware.bus.CANPort;

import com.revrobotics.spark.SparkLowLevel.MotorType;
import com.revrobotics.spark.config.SparkBaseConfig.IdleMode;
import com.team4198.lib.mechanisms.Motor;
import com.team4198.lib.mechanisms.ServoMechanismConstants;

public class ExampleServoMechanismConstants {
    
    public static final CANPort CAN_PORT = CANPort.CAN_D0; // TODO: Set CANPort

    public static final int MOTOR_ID = 12; // TODO: Set Motor ID

    public static final MotorType MOTOR_TYPE = MotorType.kBrushless;

    public static final double MOTOR_POSITION_A = 0.32; // TODO: Set Position A

    public static final double MOTOR_POSITION_B = 1.56; // TODO: Set Position B

    public static ServoMechanismConstants CONFIG = new ServoMechanismConstants("Example Servo Mechanism");

    static {
        CONFIG.setLeader(
            new Motor(CAN_PORT, MOTOR_ID, MOTOR_TYPE)
                .idleMode(IdleMode.kBrake)
        );
    }
}
