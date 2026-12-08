package first.robot.mechanisms.vision;

import static org.wpilib.units.Units.Meters;
import static org.wpilib.units.Units.Radians;

import org.wpilib.math.geometry.Pose3d;
import org.wpilib.math.geometry.Rotation3d;
import org.wpilib.math.geometry.Translation3d;

public class VisionConstants {
    
    public static final String CAMERA_NAME = "limelight";
    
    public static final int DETECTOR_PIPELINE = 1;

    // TODO: Set pose
    public static final Pose3d CAMERA_POSE_ROBOT_SPACE = new Pose3d(
        new Translation3d(
            Meters.of(0),
            Meters.of(0),
            Meters.of(0)
        ),
        new Rotation3d(
            Radians.of(0),
            Radians.of(0),
            Radians.of(0)
        )
    );

    public static final double MIN_CONFIDENCE = 0.6;
}
