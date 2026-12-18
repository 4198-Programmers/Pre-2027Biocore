package first.robot.opmode.teleop.factory;

import java.util.List;

public class TeleopUsers {

    private TeleopUsers() {}

    public static final TeleopUser DEFAULT = TeleopUser.of("Default");

    public static final TeleopUser JOEY = TeleopUser.of("Joey")
        .withTranslationModifier(x -> x * Math.abs(x) * 0.85)
        .withRotationModifier(x -> x * x * x);

    public static final List<TeleopUser> ALL_USERS = List.of(DEFAULT, JOEY);
}
