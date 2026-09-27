package first.robot.mechanisms.example;

import com.team4198.lib.mechanisms.RollerMechanism;

public class ExampleMechanism extends RollerMechanism {
    public ExampleMechanism() {
        super(ExampleMechanismConstants.CONFIG);
    }

    @Override
    public void inputPeriodic() {}

    @Override
    public void loggingPeriodic() {}

    @Override
    public void outputPeriodic() {}
}
