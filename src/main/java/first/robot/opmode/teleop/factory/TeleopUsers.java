package first.robot.opmode.teleop.factory;

public class TeleopUsers {

    private TeleopUsers() {}

    public static final TeleopUser DEFAULT = TeleopUser.of("Default")
        .withDefaultBindings(
            (robot, driver, operator) -> {
                // No default bindings until we add mechanisms
            }
        );

    public static final TeleopUser JOEY = DEFAULT.copyWithNewName("Joey")
        .withTranslationModifier(x -> x * Math.abs(x) * 0.85)
        .withRotationModifier(x -> x * x * x)
        .addAdditionalBindings(
            (robot, driver, operator) -> {

                // Configure Joey bindings here...
                driver.a().whileTrue(robot.swerve.entrench());
                driver.y().onTrue(robot.swerve.zeroGyro());

            }
        );
}
