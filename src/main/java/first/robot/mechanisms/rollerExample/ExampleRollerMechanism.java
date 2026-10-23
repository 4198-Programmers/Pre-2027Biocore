package first.robot.mechanisms.rollerExample;

import org.wpilib.telemetry.Telemetry;

import com.team4198.lib.mechanisms.RollerMechanism;

public class ExampleRollerMechanism extends RollerMechanism {
    public ExampleRollerMechanism() {
        super(ExampleRollerMechanismConstants.CONFIG);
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
