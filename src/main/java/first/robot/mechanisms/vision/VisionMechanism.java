package first.robot.mechanisms.vision;

import static org.wpilib.units.Units.*;

import org.wpilib.math.geometry.Pose2d;
import org.wpilib.math.geometry.Pose3d;
import org.wpilib.telemetry.Telemetry;
import org.wpilib.units.measure.Time;

import com.questnav.PoseFrame;
import com.questnav.QuestNav;
import com.team4198.lib.mechanisms.PeriodicMechanism;

public class VisionMechanism extends PeriodicMechanism {
    
    private QuestNav vr = new QuestNav();

    private VRState lastState = new VRState();

    private VisionMechanismConstants constants;

    public VisionMechanism(VisionMechanismConstants constants) {
        this.constants = constants;

        super(constants.name);
    }

    private void readAllUnreadFrames() {
        for (PoseFrame frame : vr.getAllUnreadPoseFrames()) {
            if (frame.dataTimestamp() > lastState.dataTimestamp.in(Seconds)) {
                lastState.robotPose = frame.questPose3d().plus(constants.VR_POSE.inverse());
                lastState.vrPose = frame.questPose3d();
                lastState.flatRobotPose = lastState.robotPose.toPose2d();
                lastState.dataTimestamp = Seconds.of(frame.dataTimestamp());
            }

            if (vr.isTracking()) {
                // TODO: Uncomment once we get YAGSL working
                // SwerveMechanism.getInstance().getSwerveDrive().addVisionMeasurement(
                //     lastState.flatRobotPose, 
                //     lastState.dataTimestamp, 
                //     constants.STD_DEVS
                // );
            }
        }
    } 

    @Override
    public void inputPeriodic() {
        vr.commandPeriodic();

        lastState.isConnected = vr.isConnected();

        lastState.isTracking = vr.isTracking();
        
        if (lastState.isConnected && lastState.isTracking) {

            readAllUnreadFrames();

            lastState.latency = Seconds.of(vr.getLatency());
        }

        var batteryPercent = vr.getBatteryPercent();

        if (batteryPercent.isPresent()) {

            lastState.batteryPct = batteryPercent.getAsInt() / 100.0;
        }
    }

    @Override
    public void loggingPeriodic() {

        Telemetry.log("VR Connected", lastState.isConnected);

        Telemetry.log("VR Tracking", lastState.isTracking);
        
        Telemetry.log("VR Battery Percent", lastState.batteryPct);
    }

    @Override
    public void outputPeriodic() {}

    public class VRState {

        public Pose3d robotPose = new Pose3d();

        public Pose2d flatRobotPose = new Pose2d();

        public Pose3d vrPose = new Pose3d();

        public Time dataTimestamp = Seconds.of(0);

        public Time latency = Seconds.of(0);

        public boolean isConnected = false;

        public boolean isTracking = false;

        public double batteryPct = 1;
    }
}
