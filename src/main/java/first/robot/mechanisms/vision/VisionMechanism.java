package first.robot.mechanisms.vision;

import java.util.function.Supplier;

import org.wpilib.math.geometry.Pose2d;
import org.wpilib.math.linalg.Matrix;
import org.wpilib.math.numbers.N1;
import org.wpilib.math.numbers.N3;

import com.team4198.lib.mechanisms.PeriodicMechanism;

public class VisionMechanism extends PeriodicMechanism {

    public interface VisionConsumer {
        void accept(Pose2d pose, double timestampSeconds, Matrix<N3, N1> stdDevs);
        void accept(Pose2d pose, double timestampSeconds);
    }

    private final VisionConsumer consumer;

    private final Supplier<Pose2d> poseSupplier;

    public VisionMechanism(VisionConsumer consumer, Supplier<Pose2d> poseSupplier) {

        super("Vision Mechanism");

        this.consumer = consumer;

        this.poseSupplier = poseSupplier;

    }

    @Override
    public void periodic() {

        for (var camera : VisionConstants.CAMERAS) {

            camera.update();

            if (camera.getPoseEstimate().isEmpty()) continue;

            consumer.accept(
                camera.getPoseEstimate().get().estimatedPose.toPose2d(), 
                camera.getPoseEstimate().get().timestampSeconds
            );
        }

    }
}
