package com.team4198.lib.mechanisms;

import org.wpilib.hardware.bus.CANPort;

import com.revrobotics.spark.SparkLowLevel.ControlType;
import com.revrobotics.spark.SparkLowLevel.MotorType;
import com.revrobotics.PersistMode;
import com.revrobotics.RelativeEncoder;
import com.revrobotics.ResetMode;
import com.revrobotics.spark.SparkClosedLoopController;
import com.revrobotics.spark.SparkMax;
import com.revrobotics.spark.config.SparkBaseConfig.IdleMode;
import com.revrobotics.spark.config.SparkMaxConfig;

/**
 * Class designed to make the process of writing and teaching FRC programming 
 * easier for the 4198 RoboCats.
 */
public class Motor {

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
    protected final MotorType type;

    /**
     * The actual SparkMax of the motor; this is the motor controller.
     */
    protected final SparkMax controller;

    /**
     * The config of the motor; used to set things like inversion, pid values, and idle mode.
     */
    protected final SparkMaxConfig config;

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
     * @param type - {@link MotorType} of the motor (kBrushed or kBrushless)
     */
    public Motor(CANPort canPort, int id, MotorType type) {
        
        this.canPort = canPort;

        this.id = id;

        this.type = type;

        this.controller = new SparkMax(canPort, id, type);

        this.config = new SparkMaxConfig();

        this.encoder = controller.getEncoder();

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
    public Motor setPct(double pct) {
        controller.setThrottle(pct);
        return this;
    }

    /**
     * @param rpm - the desired velocity of the motor in rotations per minute
     * @return The motor now set to a velocity
     */
    public Motor setVelocity(double rpm) {
        pid.setSetpoint(rpm, ControlType.kVelocity);
        return this;
    }

    /**
     * @param rotations - the desired position of the motor in rotations
     * @return The motor now set to a position
     */
    public Motor setPosition(double rotations) {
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
    public MotorType getType() {
        return type;
    }

    /**
     * @return The SparkMax of the motor
     */
    public SparkMax getSparkMax() {
        return controller;
    }

    /**
     * @return The config of the motor
     */
    public SparkMaxConfig getConfig() {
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