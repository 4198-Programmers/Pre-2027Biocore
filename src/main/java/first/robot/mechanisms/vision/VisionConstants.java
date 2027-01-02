package first.robot.mechanisms.vision;

import static org.wpilib.units.Units.Degrees;
import static org.wpilib.units.Units.Inches;

import java.util.List;

import org.wpilib.math.geometry.Rotation3d;
import org.wpilib.math.geometry.Transform3d;

import com.team4198.lib.vision.Camera;

public class VisionConstants {

    // TODO: Set the camera positions
    public static final List<Camera> CAMERAS = List.of(

        new Camera("William", new Transform3d(
            Inches.of(0), Inches.of(0), Inches.of(0),
            new Rotation3d(
                Degrees.of(0),
                Degrees.of(0),
                Degrees.of(0)
            )
        )),

        new Camera("Kennedy", new Transform3d(
            Inches.of(0), Inches.of(0), Inches.of(0),
            new Rotation3d(
                Degrees.of(0),
                Degrees.of(0),
                Degrees.of(0)
            )
        )),

        new Camera("Laurie", new Transform3d(
            Inches.of(0), Inches.of(0), Inches.of(0),
            new Rotation3d(
                Degrees.of(0),
                Degrees.of(0),
                Degrees.of(0)
            )
        ))
    );
}
