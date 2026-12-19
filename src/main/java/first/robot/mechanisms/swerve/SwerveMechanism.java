package first.robot.mechanisms.swerve;

import static org.wpilib.units.Units.Milliseconds;

import java.io.File;
import java.util.function.Supplier;

import org.littletonrobotics.junction.Logger;
import org.wpilib.command3.Command;
import org.wpilib.math.geometry.Pose2d;
import org.wpilib.math.geometry.Rotation2d;
import org.wpilib.math.kinematics.ChassisVelocities;
import org.wpilib.smartdashboard.Field2d;
import org.wpilib.system.Filesystem;
import org.wpilib.units.measure.Time;

import com.team4198.lib.mechanisms.PeriodicMechanism;
import com.team4198.lib.util.RobotInfo;

import swervelib.commands3.SwerveParser;
import yams.commands3.config.SmartMotorControllerConfig;
import yams.commands3.config.SwerveDriveConfig;
import yams.commands3.swerve.SwerveDrive;
import yams.core.telemetry.SwerveDriveTelemetryConfig;
import yams.core.telemetry.enums.TelemetryVerbosity;

public class SwerveMechanism extends PeriodicMechanism {

    public static final Time SIMULATION_PERIOD = Milliseconds.of(1);

    private final SwerveDrive drive;

    public SwerveMechanism() {

        super("Swerve Mechanism");

        var directory = new File(Filesystem.getDeployDirectory(), "swerve/base");

        var cfg = new SwerveDriveConfig()
            .withStartingPose(new Pose2d(3, 3, Rotation2d.ZERO))
            .withMechanism(this)
            .withTranslationController(SwerveConstants.TRANSLATION_PID)
            // YAMS stops any module asked for less than 0.1 m/s (its default module velocity deadband), so a weak
            // rotation gain leaves a heading error it can never close. At kP = 3 that dead zone is under 4.5 degrees,
            // inside driveToPose's 5 degree tolerance.
            .withRotationController(SwerveConstants.ROTATION_PID)
            .withTelemetry("swerve", new SwerveDriveTelemetryConfig(TelemetryVerbosity.HIGH));

        var motorConfig = new SmartMotorControllerConfig(this).withSimulationPeriod(SIMULATION_PERIOD);

        drive = SwerveParser.createSwerveDrive(directory, cfg, motorConfig);
    }

    @Override
    protected void inputPeriodic() {}

    @Override
    protected void loggingPeriodic() {

        drive.updateTelemetry();

        Logger.recordOutput("Swerve/Pose", getPose());
        
        Logger.recordOutput("Swerve/Heading", getHeading());
    }

    @Override
    public void outputPeriodic() {}

    public void simIterate() {
        drive.simIterate();
    }

    public SwerveDrive getDrive() {
        return drive;
    }

    public Field2d getField2d() {
        return drive.getField2d();
    }

    public Pose2d getPose() {
        return drive.getPose();
    }

    public void drive(ChassisVelocities vel) {
        drive.setFieldRelativeChassisSpeeds(vel);
    }

    public Command driveCommand(Supplier<ChassisVelocities> vel) {
        return run(
            coroutine -> {
                while (true) {
                    drive(vel.get());
                    coroutine.yield();
                }
            }
        ).named("Drive Field Relative");
    }

    public Command entrench() {
        return run(
            coroutine -> {
                while (true) {
                    drive.lockPose();
                    coroutine.yield();
                }
            }
        ).named("Entrench");
    }

    public Command zeroGyro() {
        return run(
            coroutine -> {
                if (RobotInfo.isRedAlliance()) {
                    // Face blue alliance
                    drive.resetOdometry(new Pose2d(getPose().getTranslation(), Rotation2d.k180deg));
                } else {
                    // Face red alliance
                    drive.zeroOdometryHeading();
                }
            }
        ).named("Zero Gyro");
    }

    public Rotation2d getHeading() {
        return drive.getGyroRotation3d().toRotation2d();
    }
}
