package first.robot.mechanisms.vision;

import java.util.function.Supplier;

import org.photonvision.PhotonCamera;
import org.wpilib.math.geometry.Pose2d;
import org.wpilib.math.linalg.Matrix;
import org.wpilib.math.numbers.N1;
import org.wpilib.math.numbers.N3;

import com.team4198.lib.mechanisms.PeriodicMechanism;

public class VisionMechanism extends PeriodicMechanism {

    public interface VisionConsumer {
        void accept(Pose2d pose, double timestampSeconds, Matrix<N3, N1> stdDevs);
    }

    private final VisionConsumer consumer;

    private final Supplier<Pose2d> poseSupplier;

    private final PhotonCamera camera;

    public VisionMechanism(VisionConsumer consumer, Supplier<Pose2d> poseSupplier) {

        super("Vision Mechanism");

        this.consumer = consumer;

        this.camera = new PhotonCamera(VisionConstants.CAMERA_NAME);

        this.poseSupplier = poseSupplier;

    }

    @Override
    public void periodic() {}
}
