package first.robot.opmode.teleop.factory;

import java.util.function.DoubleUnaryOperator;

import first.robot.mechanisms.swerve.SwerveConstants;

public record TeleopUser(
    String name,
    DoubleUnaryOperator translationModifier,
    DoubleUnaryOperator rotationModifier,
    double deadband
) {
    public static TeleopUser of(String name) {
        return new TeleopUser(
            name,
            x -> x * SwerveConstants.DEFAULT_TRANSLATION_SCALAR, 
            x -> x * SwerveConstants.DEFAULT_ROTATION_SCALAR, 
            SwerveConstants.DEADBAND
        );
    }

    public TeleopUser withTranslationModifier(DoubleUnaryOperator modifier) {
        return new TeleopUser(name, modifier, rotationModifier, deadband);
    }

    public TeleopUser withRotationModifier(DoubleUnaryOperator modifier) {
        return new TeleopUser(name, translationModifier, modifier, deadband);
    }

    public TeleopUser withDeadband(double db) {
        return new TeleopUser(name, translationModifier, rotationModifier, db);
    }
}