package first.robot.mechanisms.example;

import org.wpilib.hardware.bus.CANPort;

import com.team4198.lib.mechanisms.SimpleMotorMechanismConfig;
import com.team4198.lib.motor.Motor;

public class ExampleConstants {

    // TODO: Set CANPorts
    public static final CANPort LEADER_CAN_PORT = CANPort.CAN_S0; 
    public static final CANPort FOLLOWER_CAN_PORT = CANPort.CAN_S0;

    // TODO: Set Motor IDs
    public static final int LEADER_MOTOR_ID = 14; 
    public static final int FOLLOWER_MOTOR_ID = 15;

    public static final double MOTOR_SPEED = 0.5;

    public static final SimpleMotorMechanismConfig CONFIG = new SimpleMotorMechanismConfig("Example Mechanism");

    static {
        CONFIG.setLeader(
            Motor.neo550(LEADER_CAN_PORT, LEADER_MOTOR_ID)
                .inverted(true)
                .configure()
        );

        CONFIG.addFollower(
            Motor.neoVortex(FOLLOWER_CAN_PORT, FOLLOWER_MOTOR_ID),
            true
        );
    }
}
