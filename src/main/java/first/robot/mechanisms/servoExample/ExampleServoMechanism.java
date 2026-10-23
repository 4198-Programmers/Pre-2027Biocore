package first.robot.mechanisms.servoExample;

import org.wpilib.telemetry.Telemetry;

import com.team4198.lib.mechanisms.ServoMechanism;

public class ExampleServoMechanism extends ServoMechanism {
    public ExampleServoMechanism() {
        super(ExampleServoMechanismConstants.CONFIG);
    }

    @Override
    public void inputPeriodic() {}

    @Override
    public void loggingPeriodic() {
        Telemetry.log("Example Servo Mechanism Motor Position", getPosition());
    }

    @Override
    public void outputPeriodic() {}
}
