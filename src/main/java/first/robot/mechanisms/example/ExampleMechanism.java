package first.robot.mechanisms.example;

import org.wpilib.telemetry.Telemetry;

import com.team4198.lib.mechanisms.SimpleMotorMechanism;

public class ExampleMechanism extends SimpleMotorMechanism {
    public ExampleMechanism() {
        super(ExampleMechanismConstants.CONFIG);
    }

    @Override
    public void inputPeriodic() {}

    @Override
    public void loggingPeriodic() {
        Telemetry.log("Example Roller Mechanism Motor Speed", getVelocity());
    }

    @Override
    public void outputPeriodic() {}
}
