package first.robot.mechanisms.vision;

import org.wpilib.math.geometry.Pose3d;
import org.wpilib.math.geometry.Rotation3d;

public class VisionConstants {

    public static final Pose3d CAMERA_IN_ROBOT = new Pose3d(
        0.0, 0.0, 0.0,
        new Rotation3d(
            Math.toRadians(0.0), 
            Math.toRadians(0.0), 
            Math.toRadians(0.0)
        )
    );
    public static final String CAMERA_NAME = "William";
}
