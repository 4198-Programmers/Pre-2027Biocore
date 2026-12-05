package first.robot.mechanisms.vision;

import static org.wpilib.units.Units.Meters;

import java.util.function.Supplier;

import org.wpilib.math.geometry.Pose2d;
import org.wpilib.math.linalg.Matrix;
import org.wpilib.math.numbers.N1;
import org.wpilib.math.numbers.N3;

import com.limelightvision.Limelight;
import com.limelightvision.PoseEstimateConfig;
import com.limelightvision.PoseEstimateType;
import com.team4198.lib.mechanisms.PeriodicMechanism;

import first.robot.utils.FieldConstants;

public class VisionMechanism extends PeriodicMechanism {

    public interface VisionConsumer {
        void accept(Pose2d pose, double timestampSeconds, Matrix<N3, N1> stdDevs);
    }

    private static final String LL = "limelight";

    private final VisionConsumer consumer;

    private final Supplier<Pose2d> poseSupplier;

    private final Limelight camera;

    private boolean useMegaTag2 = true;

    public VisionMechanism(VisionConsumer consumer, Supplier<Pose2d> poseSupplier) {

        super("Vision Mechanism");

        this.consumer = consumer;

        this.poseSupplier = poseSupplier;

        double fieldWidth = FieldConstants.FIELD_WIDTH.in(Meters);
        double fieldLength = FieldConstants.FIELD_LENGTH.in(Meters);

        var mt1 = PoseEstimateConfig.defaultMT1()
            .withFieldBounds(fieldLength, fieldWidth)
            .withFieldBoundsMargin(VisionConstants.FIELD_BOUNDS_MARGIN_METERS);

        var mt2 = PoseEstimateConfig.defaultMT2()
            .withFieldBounds(fieldLength, fieldWidth)
            .withFieldBoundsMargin(VisionConstants.FIELD_BOUNDS_MARGIN_METERS);

        Limelight limelight = new Limelight(LL, VisionConstants.CAMERA_IN_ROBOT);
        limelight.withPoseEstimateConfig_MT1(mt1);
        limelight.withPoseEstimateConfig_MT2(mt2);
        limelight.withTelemetry(true);
        limelight.setPipelineIndex(VisionConstants.TAG_PIPELINE);

        camera = limelight;

        camera.setPipelineIndex(VisionConstants.TAG_PIPELINE);

    }

    @Override
    public void periodic() {

        Pose2d odometry = poseSupplier.get();

        Limelight.setSharedRobotOrientation(odometry.getRotation().getDegrees());

        var type = useMegaTag2 
            ? PoseEstimateType.MT2_WPIBLUE
            : PoseEstimateType.MT1_WPIBLUE;

        for (var estimate : camera.readAcceptedPoseEstimates(type)) {
            consumer.accept(estimate.pose, estimate.timestampSeconds, estimate.stdDevs);
        }
    }

    public void useMegaTag2(boolean useMegaTag2) {
        this.useMegaTag2 = useMegaTag2;
    }
}
