package com.team4198.lib.mechanisms;

import org.wpilib.driverstation.DriverStationErrors;
import org.wpilib.hardware.bus.CANPort;

import com.revrobotics.spark.SparkLowLevel.ControlType;
import com.revrobotics.spark.SparkLowLevel.MotorType;
import com.revrobotics.PersistMode;
import com.revrobotics.RelativeEncoder;
import com.revrobotics.ResetMode;
import com.revrobotics.spark.SparkBase;
import com.revrobotics.spark.SparkClosedLoopController;
import com.revrobotics.spark.SparkFlex;
import com.revrobotics.spark.SparkMax;
import com.revrobotics.spark.config.SparkBaseConfig;
import com.revrobotics.spark.config.SparkFlexConfig;
import com.revrobotics.spark.config.SparkBaseConfig.IdleMode;
import com.revrobotics.spark.config.SparkMaxConfig;

/**
 * <p>
 * Class designed to make the process of writing and teaching FRC programming 
 * easier for the 4198 RoboCats. 
 * <p>
 * Only supports brushless NEO 2.0, NEO 550, and NEO Vortex motors. 
 */
public class Motor {

    /**
     * The kind of motor controller a {@link Motor} is driving.
     * <ul>
     *   <li>{@link #kSparkMax} - REV SPARK MAX (NEO, NEO 2.0, NEO 550)</li>
     *   <li>{@link #kSparkFlex} - REV SPARK Flex (NEO Vortex)</li>
     * </ul>
     */
    public enum ControllerType {
        kSparkMax,
        kSparkFlex
    }

    /**
     * CANPort of the motor; purpose is to differentiate between different CAN buses.
     */
    protected final CANPort canPort;

    /**
     * ID of the motor controller; purpose is to differentiate between different motor controllers.
     */
    protected final int controllerID;

    /**
     * Controller type of the motor; either spark max or spark flex.
     */
    protected final ControllerType controllerType;

    /**
     * The motor controller.
     */
    protected final SparkBase controller;

    /**
     * The config of the motor; used to set things like inversion, pid values, and idle mode.
     */
    protected final SparkBaseConfig config;

    /**
     * The encoder of the motor; used to measure the rotation of the motor in rotations
     */
    protected final RelativeEncoder encoder;

    /**
     * The pid loop controller of the motor; used to control how the motor reaches its desired speed
     */
    protected final SparkClosedLoopController pid;

    /**
     * Creates a new motor object with a {@link SparkMax} object as its controller.
     * 
     * @param spark - {@link SparkMax} motor controller of the motor
     * @param currentLimitAmps - the default current limit  of the motor in amps
     */
    private Motor(SparkMax spark, int currentLimitAmps) {
        
        this.canPort = spark.getCanPort();

        this.controllerID = spark.getDeviceId();

        this.controllerType = ControllerType.kSparkMax;

        this.controller = spark;

        this.config = new SparkMaxConfig()
            .smartCurrentLimit(currentLimitAmps);

        this.encoder = spark.getEncoder();

        this.pid = controller.getClosedLoopController();

    }

    /**
     * Creates a new motor object with a {@link SparkFlex} object as its controller.
     * 
     * @param spark - {@link SparkFlex} motor controller of the motor
     * @param currentLimitAmps - the default current limit of the motor in amps
     */
    private Motor(SparkFlex spark, int currentLimitAmps) {

        this.canPort = spark.getCanPort();

        this.controllerID = spark.getDeviceId();

        this.controllerType = ControllerType.kSparkFlex;

        this.controller = spark;

        this.config = new SparkFlexConfig().smartCurrentLimit(currentLimitAmps);

        this.encoder = spark.getEncoder();

        this.pid = spark.getClosedLoopController();

    }

    /**
     * @param canPort - {@link CANPort} of the motor
     * @param controllerID - ID of the motor controller
     * @return A new NEO 2.0 Motor object with a SparkMax motor controller
     */
    public static Motor NEO_2(CANPort canPort, int controllerID) {
        return new Motor(
            new SparkMax(canPort, controllerID, MotorType.kBrushless), 
            40
        );
    }

    /**
     * @param canPort - {@link CANPort} of the motor
     * @param controllerID - ID of the motor controller
     * @return A new NEO 550 Motor object with a SparkMax motor controller
     */
    public static Motor NEO_550(CANPort canPort, int controllerID) {
        return new Motor(
            new SparkMax(canPort, controllerID, MotorType.kBrushless), 
            20
        );
    }

    /**
     * @param canPort - {@link CANPort} of the motor
     * @param controllerID - ID of the motor controller
     * @return A new NEO Vortex object with a SparkFlex motor controller
     */
    public static Motor NEO_VORTEX(CANPort canPort, int controllerID) {
        return new Motor(
            new SparkFlex(canPort, controllerID, MotorType.kBrushless), 
            60
        );
    }

    /**
     * Applies the motor config. MUST be applied at the end of motor configs.
     */
    public Motor configure() {
        controller.configure(
            config, 
            ResetMode.kResetSafeParameters, 
            PersistMode.kPersistParameters
        );

        return this;
    }

    /**
     * @param pct - the desired percent of the motor speed [-1, 1]
     * @return The motor now set to a speed
     */
    public Motor setPctTo(double pct) {
        controller.setThrottle(pct);
        return this;
    }

    /**
     * @param rpm - the desired velocity of the motor in rotations per minute
     * @return The motor now set to a velocity
     */
    public Motor setVelocityTo(double rpm) {
        pid.setSetpoint(rpm, ControlType.kVelocity);
        return this;
    }

    /**
     * @param rotations - the desired position of the motor in rotations
     * @return The motor now set to a position
     */
    public Motor setPositionTo(double rotations) {
        pid.setSetpoint(rotations, ControlType.kPosition);
        return this;
    }

    /**
     * @return The motor now set to a speed of zero
     */
    public Motor stop() {
        controller.stopMotor();
        return this;
    }

    /**
     * @return The encoder velocity in rotations per minute
     */
    public double getVelocity() {
        return encoder.getVelocity().get();
    }

    /**
     * @return The encoder position in rotations
     */
    public double getPosition() {
        return encoder.getPosition().get();
    }

    /**
     * @return The motor's output current in Amps
     */
    public double getCurrent() {
        return controller.getOutputCurrent().get();
    }

    /**
     * @return The motor controller's bus voltage in Volts
     */
    public double getVoltage() {
        return controller.getBusVoltage().get();
    }

    /**
     * @return The CANPort of the motor
     */
    public CANPort getCanPort() {
        return canPort;
    }

    /**
     * @return The ID of the motor
     */
    public int getID() {
        return controllerID;
    }

    /**
     * @return Which kind of controller this motor uses
     */
    public ControllerType getControllerType() {
        return controllerType;
    }

    /**
     * @return The motor controller
     */
    public SparkBase getController() {
        return controller;
    }

    /**
     * @return The config of the motor
     */
    public SparkBaseConfig getConfig() {
        return config;
    }

    /**
     * @return The encoder of the motor
     */
    public RelativeEncoder getEncoder() {
        return encoder;
    }

    /**
     * @return The pid loop controller of the motor
     */
    public SparkClosedLoopController getPID() {
        return pid;
    }

    /**
     * @return The setpoint of the motor's pid
     */
    public double getSetpoint() {
        return pid.getSetpoint().get();
    }

    /**
     * @return The error of the pid loop (setpoint - measurement)
     */
    public double getError() {

        var controlType = pid.getControlType();

        var stpnt = getSetpoint();

        return switch (controlType) {

            case kPosition -> stpnt - getPosition();

            case kVelocity -> stpnt - getVelocity();

            default -> {
                DriverStationErrors.reportWarning(
                    "getError() method not applicable; control type is not set to kPosition or kVelocity", 
                    false
                );

                yield Double.NaN;
            }
        };
    }

    public Motor currentLimit(int amps) {
        config.smartCurrentLimit(amps);
        return this;
    }

    /**
     * Resets the encoder to a given position.
     * 
     * @param rotations - the amount of rotations to reset the encoder to
     */
    public void resetPositionTo(double rotations) {
        encoder.setPosition(rotations);
    }

    /**
     * Sets the inversion of the motor.
     * @param inverted - whether the motor is inverted or not
     * @return The motor now set to inverted or not inverted
     */
    public Motor inverted(boolean inverted) {
        config.inverted(inverted);
        return this;
    }

    /**
     * Sets the idle mode of the motor.
     * @param idleMode - the idle mode of the motor (kCoast or kBrake)
     * @return The motor now set to the specified idle mode
     */
    public Motor idleMode(IdleMode idleMode) {
        config.idleMode(idleMode);
        return this;
    }

    /**
     * Sets the pid values of the motor.
     * @param p - the proportional value of the pid loop
     * @param i - the integral value of the pid loop
     * @param d - the derivative value of the pid loop
     * @return The motor now set to the specified pid values
     */
    public Motor pid(double p, double i, double d) {
        config.closedLoop.pid(p, i, d);
        return this;
    }

    /**
     * Sets the feed forward values of the motor.
     * @param s - the static feed forward value
     * @param v - the velocity feed forward value
     * @param a - the acceleration feed forward value
     * @return The motor now set to the specified feed forward values
     */
    public Motor feedForward(double s, double v, double a) {
        config.closedLoop.feedForward
            .kS(s)
            .kV(v)
            .kA(a);
        return this;
    }

    /**
     * Sets the static feed forward value of the motor.
     * @param s - the static feed forward value
     * @return The motor now set to the specified static feed forward value
     */
    public Motor kS(double s) {
        config.closedLoop.feedForward.kS(s);
        return this;
    }

    /**
     * Sets the velocity feed forward value of the motor.
     * @param v - the velocity feed forward value
     * @return The motor now set to the specified velocity feed forward value
     */
    public Motor kV(double v) {
        config.closedLoop.feedForward.kV(v);
        return this;
    }

    /**
     * Sets the acceleration feed forward value of the motor.
     * @param a - the acceleration feed forward value
     * @return The motor now set to the specified acceleration feed forward value
     */
    public Motor kA(double a) {
        config.closedLoop.feedForward.kA(a);
        return this;
    }

    /**
     * Sets the output range of the motor.
     * @param min - the minimum output of the motor
     * @param max - the maximum output of the motor
     * @return The motor now set to the specified output range
     */
    public Motor outputRange(double min, double max) {
        config.closedLoop.outputRange(min, max);
        return this;
    }

    /**
     * Sets the forward soft limit of the motor.
     * @param limit - the forward soft limit of the motor
     * @return The motor now set to the specified forward soft limit
     */
    public Motor forwardSoftLimit(double limit) {
        config.softLimit
            .forwardSoftLimitEnabled(true)
            .forwardSoftLimit(limit);
        return this;
    }

    /**
     * Sets the reverse soft limit of the motor.
     * @param limit - the reverse soft limit of the motor
     * @return The motor now set to the specified reverse soft limit
     */
    public Motor reverseSoftLimit(double limit) {
        config.softLimit
            .reverseSoftLimitEnabled(true)
            .reverseSoftLimit(limit);
        return this;
    }

    /**
     * Adds a follower motor to this motor object.
     * 
     * @param follower - the follower motor
     * @param inverted - whether the follower motor is to be inverted
     */
    public void addFollower(Motor follower, boolean inverted) {

        if (!follower.canPort.equals(this.canPort)) {
        throw new IllegalArgumentException(
            "Follower (ID " + follower.controllerID + ") is on " + follower.canPort
            + " but leader (ID " + controllerID + ") is on " + canPort);
    }

    if (follower.controllerID == this.controllerID) {
        throw new IllegalArgumentException("Follower and leader share ID " + controllerID);
    }
        follower.config.follow(controllerID, inverted);
        follower.configure();
    }
}