package first.robot.opmode.teleop.factory;

public class TeleopUsers {

    private TeleopUsers() {}

    public static final TeleopUser DEFAULT = TeleopUser.of("Default")
        .withDefaultBindings(
            (robot, driver, operator) -> {
                // Configure default bindings here...
            }
        );

    public static final TeleopUser JOEY = DEFAULT.copyWithNewName("Joey")
        .withTranslationModifier(x -> x * Math.abs(x) * 0.85)
        .withRotationModifier(x -> x * x * x)
        .addAdditionalBindings(
            (robot, driver, operator) -> {
                // Configure Joey bindings here...
            }
        );
}
