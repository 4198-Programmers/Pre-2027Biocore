package first.robot.mechanisms.swerve;

public class SwerveMechanism{
    SwerveMechanism INSTANCE = new SwerveMechanism();

    public SwerveMechanism() {}

    public SwerveMechanism getInstance() {
        if (INSTANCE == null) {
            INSTANCE = new SwerveMechanism();
        }
        return INSTANCE;
    }


}
