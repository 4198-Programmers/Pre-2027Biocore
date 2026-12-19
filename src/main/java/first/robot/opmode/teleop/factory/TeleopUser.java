package first.robot.opmode.teleop.factory;

import java.util.function.DoubleUnaryOperator;

import org.wpilib.command3.button.CommandXboxController;

import first.robot.Robot;
import first.robot.mechanisms.swerve.SwerveConstants;

public record TeleopUser(
    String name,
    DoubleUnaryOperator translationModifier,
    DoubleUnaryOperator rotationModifier,
    double deadband,
    Bindings bindings
) {

    @FunctionalInterface
    public interface Bindings {
        void configure(Robot robot, CommandXboxController driver, CommandXboxController operator);

        default Bindings andThen(Bindings next) {
            return (robot, driver, operator) -> {
                this.configure(robot, driver, operator);
                next.configure(robot, driver, operator);
            };
        }
    }

    /**
     * @param name - the name of the user
     * 
     * @return A new teleoperated user
     */
    public static TeleopUser of(String name) {
        return new TeleopUser(
            name,
            x -> x * SwerveConstants.DEFAULT_TRANSLATION_SCALAR, 
            x -> x * SwerveConstants.DEFAULT_ROTATION_SCALAR, 
            SwerveConstants.DEADBAND,
            (robot, driver, operator) -> {}
        );
    }
    
    /** 
     * Returns a copy of the {@link TeleopUser} with a new name 
     */
    public TeleopUser copyWithNewName(String name) {
        return new TeleopUser(name, translationModifier, rotationModifier, deadband, bindings);
    }

    /**
     *  Sets a modifier on the translation of the swerve drive (Ex. cubed input) 
     */
    public TeleopUser withTranslationModifier(DoubleUnaryOperator modifier) {
        return new TeleopUser(name, modifier, rotationModifier, deadband, bindings);
    }

    /** 
     * Sets a modifier on the rotation of the swerve drive (Ex. squared input) 
     */
    public TeleopUser withRotationModifier(DoubleUnaryOperator modifier) {
        return new TeleopUser(name, translationModifier, modifier, deadband, bindings);
    }

    /** 
     * Sets the deadband of the drive controls 
     */
    public TeleopUser withDeadband(double deadband) {
        return new TeleopUser(name, translationModifier, rotationModifier, deadband, bindings);
    }

    /**
     * Method to set the default bindings for a user.
     * 
     * @param bindings - default bindings to set
     * 
     * @return User with default bindings
     */
    public TeleopUser withDefaultBindings(Bindings bindings) {
        return new TeleopUser(name, translationModifier, rotationModifier, deadband, bindings);
    }

    /**
     * Adds extra bindings on top of the existing default bindings.
     * 
     * @param extra - extra bindings to add
     * 
     * @return User with updated bindings
     */
    public TeleopUser addAdditionalBindings(Bindings extra) {
        return withDefaultBindings(bindings.andThen(extra));
    }
}