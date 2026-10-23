package first.robot.mechanisms.rollerExample;

import org.wpilib.hardware.bus.CANPort;

import com.revrobotics.spark.SparkLowLevel.MotorType;
import com.team4198.lib.mechanisms.Motor;
import com.team4198.lib.mechanisms.RollerMechanismConstants;

public class ExampleRollerMechanismConstants {

    public static final CANPort CAN_PORT = CANPort.CAN_D1; // TODO: Set CANPort

    public static final int MOTOR_ID = 14; // TODO: Set Motor ID

    public static final MotorType MOTOR_TYPE = MotorType.kBrushless;

    public static final double MOTOR_SPEED = 0.5;

    public static final RollerMechanismConstants CONFIG = new RollerMechanismConstants("Example Roller Mechanism");

    static {
        CONFIG.setLeader(
            new Motor(CAN_PORT, MOTOR_ID, MOTOR_TYPE)
                .inverted(true)
        );
    }
}
