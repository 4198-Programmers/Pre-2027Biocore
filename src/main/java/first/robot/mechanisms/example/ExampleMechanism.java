package first.robot.mechanisms.example;

import org.wpilib.telemetry.Telemetry;

import com.team4198.lib.mechanisms.RollerMechanism;

public class ExampleMechanism extends RollerMechanism {
    public ExampleMechanism() {
        super(ExampleMechanismConstants.CONFIG);
    }

    @Override
    public void inputPeriodic() {}

    @Override
    public void loggingPeriodic() {
        Telemetry.log("Example Mechanism Motor Speed", getMotorSpeed());
    }

    @Override
    public void outputPeriodic() {}
}
