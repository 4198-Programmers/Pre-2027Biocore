// Copyright (c) 2026 FRC Team 4198 - RoboCats
//
// Use of this source code is governed by the MIT license that can be
// found in the LICENSE file at the root directory of this project.

package com.team4198.lib.motor;

import static org.wpilib.units.Units.Amps;
import static org.wpilib.units.Units.Celsius;
import static org.wpilib.units.Units.RPM;
import static org.wpilib.units.Units.Rotations;
import static org.wpilib.units.Units.Value;
import static org.wpilib.units.Units.Volts;

import org.wpilib.driverstation.DriverStationErrors;
import org.wpilib.hardware.bus.CANPort;
import org.wpilib.units.Measure;
import org.wpilib.units.measure.Angle;
import org.wpilib.units.measure.AngularVelocity;
import org.wpilib.units.measure.Current;
import org.wpilib.units.measure.Temperature;
import org.wpilib.units.measure.Voltage;

import com.revrobotics.PersistMode;
import com.revrobotics.REVLibError;
import com.revrobotics.RelativeEncoder;
import com.revrobotics.ResetMode;
import com.revrobotics.spark.SparkBase;
import com.revrobotics.spark.SparkClosedLoopController;
import com.revrobotics.spark.SparkFlex;
import com.revrobotics.spark.SparkLowLevel.ControlType;
import com.revrobotics.spark.SparkLowLevel.MotorType;
import com.revrobotics.spark.SparkMax;
import com.revrobotics.spark.config.SparkBaseConfig;
import com.revrobotics.spark.config.SparkBaseConfig.IdleMode;
import com.revrobotics.spark.config.SparkFlexConfig;
import com.revrobotics.spark.config.SparkMaxConfig;

/**
 * A thin wrapper around REV brushless motors and their controllers, built to make
 * writing and teaching FRC code easier for the 4198 RoboCats.
 *
 * <p>Motors are created through a staged builder: choose a factory method ({@link #neo}, 
 * {@link #neo2}, {@link #neo550}, or {@link #neoVortex}), chain any settings you need on the 
 * returned {@link Unconfigured} object, and finish with {@link Unconfigured#configure()} to get a 
 * usable {@code Motor}.
 *
 * <p>Only brushless motors are supported, and each must be paired with the controller below. The 
 * factory methods create the correct controller for you.
 *
 * <ul>
 *   <li>NEO uses a SparkMax</li>
 *   <li>NEO 2.0 uses a SparkMax</li>
 *   <li>NEO 550 uses a SparkMax</li>
 *   <li>NEO Vortex uses a SparkFlex</li>
 * </ul>
 */
public final class Motor {

    private static final Current NEO_DEFAULT_CURRENT_LIMIT = Amps.of(50);

    private static final Current NEO_2_DEFAULT_CURRENT_LIMIT = Amps.of(40);

    private static final Current NEO_550_DEFAULT_CURRENT_LIMIT = Amps.of(20);

    private static final Current NEO_VORTEX_DEFAULT_CURRENT_LIMIT = Amps.of(60);

    private static final AngularVelocity NEO_FREE_RPM = RPM.of(5676);

    private static final AngularVelocity NEO_2_FREE_RPM = RPM.of(5676);

    private static final AngularVelocity NEO_550_FREE_RPM = RPM.of(11000);

    private static final AngularVelocity NEO_VORTEX_FREE_RPM = RPM.of(6784);

    /**
     * CANPort of the motor; purpose is to differentiate between different CAN buses.
     */
    private final CANPort canPort;

    /**
     * ID of the motor controller; purpose is to differentiate between different motor controllers.
     */
    private final int controllerID;

    /**
     * The motor controller.
     */
    private final SparkBase controller;

    /**
     * The encoder of the motor; used to measure the rotation of the motor in rotations
     */
    private final RelativeEncoder encoder;

    /**
     * The max rpm of the motor with no resistance
     */
    private final AngularVelocity freeSpinRPM;

    /**
     * The pid loop controller of the motor; controls how the motor reaches its desired speed
     */
    private final SparkClosedLoopController pid;

    private Motor(Unconfigured builder) {

        this.canPort = builder.controller.getCanPort();

        this.controllerID = builder.controller.getDeviceId();

        this.controller = builder.controller;

        this.encoder = builder.encoder;

        this.pid = builder.controller.getClosedLoopController();

        this.freeSpinRPM = builder.freeSpinRPM;

    }

    public static Unconfigured neo(CANPort canPort, int controllerID) {

        var spark = new SparkMax(canPort, controllerID, MotorType.kBrushless);

        return new Unconfigured(
            spark, 
            new SparkMaxConfig()
                .smartCurrentLimit((int) NEO_DEFAULT_CURRENT_LIMIT.in(Amps)), 
            spark.getEncoder(), 
            NEO_FREE_RPM
        );
    }

    /**
     * @param canPort - {@link CANPort} of the motor controller
     * @param controllerID - the id of the motor controller
     * 
     * @return An unconfigured NEO 2.0 Motor object with a SparkMax motor controller.
     */
    public static Unconfigured neo2(CANPort canPort, int controllerID) {

        var spark = new SparkMax(canPort, controllerID, MotorType.kBrushless);

        return new Unconfigured(
            spark, 
            new SparkMaxConfig()
                .smartCurrentLimit((int) NEO_2_DEFAULT_CURRENT_LIMIT.in(Amps)),
            spark.getEncoder(),
            NEO_2_FREE_RPM
        );
    }

    /**
     * @param canPort - {@link CANPort} of the motor controller
     * @param controllerID - the id of the motor controller
     * 
     * @return An unconfigured NEO 550 Motor object with a SparkMax motor controller.
     */
    public static Unconfigured neo550(CANPort canPort, int controllerID) {

        var spark = new SparkMax(canPort, controllerID, MotorType.kBrushless);

        return new Unconfigured(
            spark, 
            new SparkMaxConfig()
                .smartCurrentLimit((int) NEO_550_DEFAULT_CURRENT_LIMIT.in(Amps)),
            spark.getEncoder(),
            NEO_550_FREE_RPM
        );
    }

    /**
     * @param canPort - {@link CANPort} of the motor controller
     * @param controllerID - the id of the motor controller
     * 
     * @return An unconfigured NEO Vortex Motor object with a SparkFlex motor controller.
     */
    public static Unconfigured neoVortex(CANPort canPort, int controllerID) {

        var spark = new SparkFlex(canPort, controllerID, MotorType.kBrushless);

        return new Unconfigured(
            spark, 
            new SparkFlexConfig()
                .smartCurrentLimit((int) NEO_VORTEX_DEFAULT_CURRENT_LIMIT.in(Amps)),
            spark.getEncoder(),
            NEO_VORTEX_FREE_RPM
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
     * @param vel - the desired {@link AngularVelocity} of the motor
     * @return The motor now set to an angular velocity
     */
    public Motor setVelocityTo(AngularVelocity vel) {
        pid.setSetpoint(vel.in(RPM), ControlType.kVelocity);
        return this;
    }

    /**
     * @param angle - the desired {@link Angle} of the motor
     * @return The motor now set to a position
     */
    public Motor setPositionTo(Angle angle) {
        pid.setSetpoint(angle.in(Rotations), ControlType.kPosition);
        return this;
    }

    /**
     * Resets the encoder to a given {@link Angle}.
     * 
     * @param angle - the {@link Angle} to reset the encoder to
     */
    public void resetPositionTo(Angle angle) {
        encoder.setPosition(angle.in(Rotations));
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
    public AngularVelocity getVelocity() {
        return RPM.of(encoder.getVelocity().get());
    }

    /**
     * @return The encoder position
     */
    public Angle getPosition() {
        return Rotations.of(encoder.getPosition().get());
    }

    /**
     * @return The motor's output current in a {@link Current} unit
     */
    public Current getCurrent() {
        return Amps.of(controller.getOutputCurrent().get());
    }

    /**
     * @return The motor controller's bus voltage in a {@link Voltage} unit
     */
    public Voltage getBusVoltage() {
        return Volts.of(controller.getBusVoltage().get());
    }

    /**
     * @return The motor temperature in a {@link Temperature} unit
     */
    public Temperature getTemp() {
        return Celsius.of(controller.getMotorTemperature().get());
    }

    /**
     * @return The setpoint of the motor's pid in either an angle or angular velocity
     */
    public Measure<?> getSetpoint() {

        double setpoint = pid.getSetpoint().get();

        var controlType = pid.getControlType();

        return switch (controlType) {

            case ControlType.kVelocity -> RPM.of(setpoint);

            case ControlType.kPosition -> Rotations.of(setpoint);

            default -> {
                DriverStationErrors.reportWarning(
                    "getSetpoint() method not applicable; control type is not set to kPosition or kVelocity", 
                    false
                );

                yield Value.of(Double.NaN);
            }
        };
    }

    /**
     * Digram depiction:
     * 
     * <pre>
     * <-false-|---------------true---------------|-false->
     * <-------|--tolerance--|target|--tolerance--|------->
     * </pre>
     * 
     * @param target - the target you want to check
     * @param tolerance - the tolerance on either side of the target
     * 
     * @return True if the motor is near the target and within the tolerance
     */
    public boolean isNear(Angle target, Angle tolerance) {
        return getPosition().isNear(target, tolerance);
    }

    /**
     * Digram depiction:
     * 
     * <pre>
     * <-false-|---------------true---------------|-false->
     * <-------|--tolerance--|target|--tolerance--|------->
     * </pre>
     * 
     * @param target - the target you want to check
     * @param tolerance - the tolerance on either side of the target
     * 
     * @return True if the motor is near the target and within the tolerance
     */
    public boolean isNear(AngularVelocity target, AngularVelocity tolerance) {
        return getVelocity().isNear(target, tolerance);
    }

    /**
     * @return The error of the pid loop (setpoint - measurement), as an {@link Angle} in position 
     *         mode or an {@link AngularVelocity} in velocity mode
     */
    public Measure<?> getError() {
        
        var controlType = pid.getControlType();

        var stpnt = pid.getSetpoint().get();

        return switch (controlType) {

            case kPosition -> Rotations.of(stpnt).minus(getPosition());

            case kVelocity -> RPM.of(stpnt).minus(getVelocity());

            default -> {
                DriverStationErrors.reportWarning(
                    "getError() method not applicable; control type is not set to kPosition or kVelocity", 
                    false
                );

                yield Value.of(Double.NaN);
            }
        };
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
     * @return The maximum angular velocity of the motor
     */
    public AngularVelocity getMaxVelocity() {
        return freeSpinRPM;
    }

    public static final class Unconfigured {

        private final SparkBase controller;

        private final SparkBaseConfig config;

        private final RelativeEncoder encoder;

        private final AngularVelocity freeSpinRPM;

        private Unconfigured(
            SparkBase controller, 
            SparkBaseConfig config, 
            RelativeEncoder encoder, 
            AngularVelocity freeSpinRPM
        ) {

            this.controller = controller;

            this.config = config;

            this.encoder = encoder;

            this.freeSpinRPM = freeSpinRPM;
        }

        /**
         * Sets the amp limit of the motor. Amps must be greater than 0.
         * @param amps - the amp limit of the motor
         * @return The motor now set with a new amp limit
         */
        public Unconfigured currentLimit(int amps) {
            if (amps <= 0) {
                throw new IllegalArgumentException(
                    "Current limit must be greater than zero; currently set to " + amps + " amps"
                );
            }
            config.smartCurrentLimit(amps);
            return this;
        }

        /**
         * Sets the inversion of the motor.
         * @param inverted - whether the motor is inverted or not
         * @return The motor now set to inverted or not inverted
         */
        public Unconfigured inverted(boolean inverted) {
            config.inverted(inverted);
            return this;
        }

        /**
         * Sets the idle mode of the motor.
         * @param idleMode - the idle mode of the motor (kCoast or kBrake)
         * @return The motor now set to the specified idle mode
         */
        public Unconfigured idleMode(IdleMode idleMode) {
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
        public Unconfigured pid(double p, double i, double d) {
            config.closedLoop.pid(p, i, d);
            return this;
        }

        /**
         * Sets the feed forward values of the motor.
         * @param s - the static feed forward value 
         *            (volts)
         * @param v - the velocity feed forward value 
         *            (volts per rotation per second)
         * @param a - the acceleration feed forward value 
         *            (volts per rotation per second per second)
         * @return The motor now set to the specified feed forward values
         */
        public Unconfigured feedForward(double s, double v, double a) {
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
        public Unconfigured kS(double s) {
            config.closedLoop.feedForward.kS(s);
            return this;
        }

        /**
         * Sets the velocity feed forward value of the motor.
         * @param v - the velocity feed forward value
         * @return The motor now set to the specified velocity feed forward value
         */
        public Unconfigured kV(double v) {
            config.closedLoop.feedForward.kV(v);
            return this;
        }

        /**
         * Sets the acceleration feed forward value of the motor.
         * @param a - the acceleration feed forward value
         * @return The motor now set to the specified acceleration feed forward value
         */
        public Unconfigured kA(double a) {
            config.closedLoop.feedForward.kA(a);
            return this;
        }

        /**
         * Sets the output range of the motor.
         * @param min - the minimum output of the motor
         * @param max - the maximum output of the motor
         * @return The motor now set to the specified output range
         */
        public Unconfigured outputRange(double min, double max) {
            config.closedLoop.outputRange(min, max);
            return this;
        }

        /**
         * Sets the forward soft limit of the motor.
         * @param limit - the forward soft limit of the motor
         * @return The motor now set to the specified forward soft limit
         */
        public Unconfigured forwardSoftLimit(double limit) {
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
        public Unconfigured reverseSoftLimit(double limit) {
            config.softLimit
                .reverseSoftLimitEnabled(true)
                .reverseSoftLimit(limit);
            return this;
        }

        /**
         * Makes this motor follow another motor's output.
         * <p>
         * The leader must already be configured, which the type system enforces, since a 
         * {@link Motor} only exists after {@code configure()}. Both motors must be on the same CAN 
         * bus. This motor keeps its own current limit and other settings; only its output tracks 
         * the leader.
         * <p>
         * Do not also call {@link #inverted(boolean)} on a follower. Use the
         * {@code inverted} parameter here to set its direction relative to the leader.
         *
         * @param leader   - the already-configured motor to follow
         * @param inverted - true if this motor should spin opposite to the leader
         * @return This builder, for chaining
         * @throws IllegalArgumentException if the motors are on different CAN buses or share the 
         *                                  same ID
         */
        public Unconfigured follow(Motor leader, boolean inverted) {
            if (!controller.getCanPort().equals(leader.canPort)) {
                throw new IllegalArgumentException(
                    "Follower and leader are on different CAN buses; they must share a CAN bus to follow each other"
                );
            }

            if (controller.getDeviceId() == leader.controllerID) {
                throw new IllegalArgumentException(
                    "Follower and leader share ID " + leader.controllerID + "; they must have unique IDs to follow each other"
                );
            }

            config.follow(leader.controllerID, inverted);

            return this;
        }

        /**
         * Makes this motor follow another motor's output.
         * <p>
         * The leader must already be configured, which the type system enforces, since a 
         * {@link Motor} only exists after {@code configure()}. Both motors must be on the same CAN 
         * bus. This motor keeps its own current limit and other settings; only its output tracks 
         * the leader.
         * <p>
         * Do not also call {@link #inverted(boolean)} on a follower.
         *
         * @param leader   - the already-configured motor to follow
         * @return This builder, for chaining
         * @throws IllegalArgumentException if the motors are on different CAN buses or share the 
         *                                  same ID
         */
        public Unconfigured follow(Motor leader) {
            if (!controller.getCanPort().equals(leader.canPort)) {
                throw new IllegalArgumentException(
                    "Follower and leader are on different CAN buses; they must share a CAN bus to follow each other"
                );
            }

            if (controller.getDeviceId() == leader.controllerID) {
                throw new IllegalArgumentException(
                    "Follower and leader share ID " + leader.controllerID + "; they must have unique IDs to follow each other"
                );
            }

            config.follow(leader.controllerID);

            return this;
        }

        /**
         * Configures the {@link Unconfigured} motor stage and returns a configured 
         * {@link Motor} object. Do note that this step must be done last in the configuration 
         * process.
         * 
         * @return A {@link Motor} object now configured from the {@link Unconfigured} stage
         */
        public Motor configure() {
            var error = controller.configure(
                config, 
                ResetMode.kResetSafeParameters, 
                PersistMode.kNoPersistParameters
            );

            if (error != REVLibError.kOk) {
                DriverStationErrors.reportError(
                    "Motor " + controller.getDeviceId() + " config failed: " + error, 
                    false
                );
            }

            return new Motor(this);
        }
    }
}