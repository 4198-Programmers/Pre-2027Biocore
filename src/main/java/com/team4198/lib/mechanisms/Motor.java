package com.team4198.lib.mechanisms;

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
 * Only supports NEO, NEO 2.0, NEO 550, and NEO Vortex motors. 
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
     * Controller type of the motor; either spark max or spark flex.
     */
    protected final ControllerType controllerType;

    /**
     * CANPort of the motor; purpose is to differentiate between different CAN buses.
     */
    protected final CANPort canPort;

    /**
     * ID of the motor; purpose is to differentiate between different motors.
     */
    protected final int id;

    /**
     * Type of the motor, either brushed or brushless (typically brushless).
     */
    protected final MotorType motorType;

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
     * Motor object that simplifies the process of editing a motor. You can
     * easily edit the config of the motor by using the methods below.
     * 
     * @param canPort - {@link CANPort} of the motor
     * @param id - ID of the CAN motor
     * @param motorType - {@link MotorType} of the motor (kBrushed or kBrushless)
     * @param controllerType - {@link ControllerType} (kSparkMax or kSparkFlex)
     */
    public Motor(CANPort canPort, int id, MotorType motorType, ControllerType controllerType) {
        
        this.canPort = canPort;

        this.id = id;

        this.motorType = motorType;

        this.controllerType = controllerType;

        switch (controllerType) {

            case kSparkMax -> {
                SparkMax max = new SparkMax(canPort, id, motorType);
                this.controller = max;
                this.config = new SparkMaxConfig();
                this.encoder = max.getEncoder();
            }

            case kSparkFlex -> {
                SparkFlex flex = new SparkFlex(canPort, id, motorType);
                this.controller = flex;
                this.config = new SparkFlexConfig();
                this.encoder = flex.getEncoder();
            }

            default -> throw new IllegalArgumentException("Unsupported controller type: " + controllerType);
        }

        this.pid = controller.getClosedLoopController();

        configure();


    }

    /**
     * Applies the motor config.
     */
    public void configure() {
        controller.configure(
            config, 
            ResetMode.kNoResetSafeParameters, 
            PersistMode.kPersistParameters
        );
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
        return id;
    }

    /**
     * @return The type of the motor (kBrushed or kBrushless)
     */
    public MotorType getMotorType() {
        return motorType;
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

            default -> throw new IllegalStateException(
                "Only ControlType.kPosition and ControlType.kVelocity are supported."
            );
        };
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
        configure();
        return this;
    }

    /**
     * Sets the idle mode of the motor.
     * @param idleMode - the idle mode of the motor (kCoast or kBrake)
     * @return The motor now set to the specified idle mode
     */
    public Motor idleMode(IdleMode idleMode) {
        config.idleMode(idleMode);
        configure();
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
        configure();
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
        configure();
        return this;
    }

    /**
     * Sets the static feed forward value of the motor.
     * @param s - the static feed forward value
     * @return The motor now set to the specified static feed forward value
     */
    public Motor kS(double s) {
        config.closedLoop.feedForward.kS(s);
        configure();
        return this;
    }

    /**
     * Sets the velocity feed forward value of the motor.
     * @param v - the velocity feed forward value
     * @return The motor now set to the specified velocity feed forward value
     */
    public Motor kV(double v) {
        config.closedLoop.feedForward.kV(v);
        configure();
        return this;
    }

    /**
     * Sets the acceleration feed forward value of the motor.
     * @param a - the acceleration feed forward value
     * @return The motor now set to the specified acceleration feed forward value
     */
    public Motor kA(double a) {
        config.closedLoop.feedForward.kA(a);
        configure();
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
        configure();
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
        configure();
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
        configure();
        return this;
    }

    /**
     * Adds a follower motor to this motor object.
     * 
     * @param follower - the follower motor
     * @param inverted - whether the follower motor is to be inverted
     */
    public void addFollower(Motor follower, boolean inverted) {
        follower.config.follow(id, inverted);
        follower.configure();
    }
}