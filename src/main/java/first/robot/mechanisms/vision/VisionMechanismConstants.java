package first.robot.mechanisms.vision;

import org.wpilib.math.geometry.Transform3d;
import org.wpilib.math.linalg.Matrix;
import org.wpilib.math.linalg.VecBuilder;
import org.wpilib.math.numbers.N1;
import org.wpilib.math.numbers.N3;

public class VisionMechanismConstants {

    public final Transform3d VR_POSE = new Transform3d(); // TODO: Set the position of the quest relative to the robot

    public final String name = "Vision Mechanism";

    public final Matrix<N3, N1> STD_DEVS = VecBuilder.fill(
        0.02, // X position trust (20 mm)
        0.02, // Y position trust (20 mm)
        0.0872665 // Rotation trust (5 degrees)
    );
}
