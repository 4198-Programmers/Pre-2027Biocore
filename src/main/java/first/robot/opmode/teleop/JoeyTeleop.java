package first.robot.opmode.teleop;

import org.wpilib.opmode.Teleop;

import first.robot.Robot;
import first.robot.opmode.teleop.factory.TeleopBase;
import first.robot.opmode.teleop.factory.TeleopUsers;

@Teleop(name = "Joey")
public class JoeyTeleop extends TeleopBase {

    public JoeyTeleop(Robot robot) {
        super(robot, TeleopUsers.JOEY);
    }

    @Override
    protected void configureBindings() {
        super.configureBindings();
        driver.a().whileTrue(robot.swerve.entrench());
    }
}
