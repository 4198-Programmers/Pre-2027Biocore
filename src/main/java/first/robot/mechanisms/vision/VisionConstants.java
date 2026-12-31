package first.robot.mechanisms.vision;

import static org.wpilib.units.Units.Degrees;
import static org.wpilib.units.Units.Inches;

import org.wpilib.math.geometry.Pose3d;
import org.wpilib.math.geometry.Rotation3d;

public class VisionConstants {

    /* Must match the nickname you give the camera in the Limelight web UI */
    public static final String CAMERA_NAME = "limelight";

    public static final int TAG_PIPELINE = 0;

    // Camera mount pose in ROBOT space. TODO: measure this on the real robot.
    // Right-handed NWU: X forward, Y left, Z up, meters.
    // Rotation3d(roll, pitch, yaw) in radians. Positive pitch tilts the camera DOWN
    // (right-hand rule about the left-pointing Y axis). A camera angled up has negative pitch.
    public static final Pose3d CAMERA_IN_ROBOT = new Pose3d(
        Inches.of(0), Inches.of(0), Inches.of(0),
        new Rotation3d(
            Degrees.of(0),
            Degrees.of(0),
            Degrees.of(0)
        )
    );

    // Extra room outside the field walls before a pose estimate is rejected.
    public static final double FIELD_BOUNDS_MARGIN_METERS = 0.5;
}