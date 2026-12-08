package first.robot.mechanisms.vision;

import static org.wpilib.units.Units.Degrees;

import org.wpilib.units.measure.Angle;

import com.limelightvision.DetectorTarget;
import com.limelightvision.Limelight;
import com.team4198.lib.mechanisms.PeriodicMechanism;
import com.team4198.lib.vision.objectDetection.GamePieceRegistry;
import com.team4198.lib.vision.objectDetection.TrackedGamePiece;

public class VisionMechanism extends PeriodicMechanism {
    
    private final Limelight camera;

    private final GamePieceRegistry registry;

    public VisionMechanism(GamePieceRegistry registry) {
        super("Vision Mechanism");
        camera = new Limelight(VisionConstants.CAMERA_NAME, VisionConstants.CAMERA_POSE_ROBOT_SPACE);
        camera.withTelemetry(true);
        camera.setPipelineIndex(VisionConstants.DETECTOR_PIPELINE);

        this.registry = registry;
    }

    @Override
    public void periodic() {

        registry.clear();

        if (!camera.hasTarget()) {
            return;
        }

        var results = camera.getLatestResults();

        if (results == null || results.detectorTargets == null) {
            return;
        }

        for (DetectorTarget target : results.detectorTargets) {
            
            if (target.confidence < VisionConstants.MIN_CONFIDENCE) {
                continue;
            }

            Angle tx = Degrees.of(target.txDegrees);
            Angle ty = Degrees.of(target.tyDegrees);
            double ta = target.targetAreaPercent;

            registry.register(
                new TrackedGamePiece(tx, ty, ta)
            );
        }
    }
}
