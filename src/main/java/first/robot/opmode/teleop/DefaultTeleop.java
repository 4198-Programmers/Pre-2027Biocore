package first.robot.opmode.teleop;

import org.wpilib.opmode.Teleop;

import first.robot.Robot;
import first.robot.opmode.teleop.factory.TeleopBase;
import first.robot.opmode.teleop.factory.TeleopUsers;

@Teleop(name = "Default")
public class DefaultTeleop extends TeleopBase {
    
    public DefaultTeleop(Robot robot) {
        super(robot, TeleopUsers.JOEY);
    }

    @Override
    protected void configureBindings() {
        super.configureBindings();
    }
}
