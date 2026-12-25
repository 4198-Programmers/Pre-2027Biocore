// Copyright (c) 2026 FRC Team 4198 - RoboCats
//
// Use of this source code is governed by the MIT license that can be
// found in the LICENSE file at the root directory of this project.

package com.team4198.lib.mechanisms;

import static org.wpilib.units.Units.RPM;
import static org.wpilib.units.Units.Rotations;
import static org.wpilib.units.Units.Value;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.DoubleSupplier;
import java.util.function.Supplier;

import org.littletonrobotics.junction.Logger;
import org.wpilib.command3.Command;
import org.wpilib.hardware.bus.CANPort;
import org.wpilib.units.Measure;
import org.wpilib.units.measure.Angle;
import org.wpilib.units.measure.AngularVelocity;
import org.wpilib.units.measure.Current;
import org.wpilib.units.measure.Temperature;
import org.wpilib.units.measure.Voltage;

import com.team4198.lib.motor.Motor;
import com.team4198.lib.motor.MotorIO;
import com.team4198.lib.motor.MotorIOInputsAutoLogged;
import com.team4198.lib.motor.MotorIOSpark;

public class SimpleMotorMechanism extends PeriodicMechanism {

    private enum ControlMode {
        STOP,
        PERCENT,
        VELOCITY,
        POSITION
    }

    protected final SimpleMotorMechanismConfig config;

    protected final List<Motor> motors;

    private final List<MotorIO> motorIOs = new ArrayList<>();

    private final List<MotorIOInputsAutoLogged> motorInputs = new ArrayList<>();

    private ControlMode mode = ControlMode.STOP;

    private double targetPct = 0.0;

    private AngularVelocity targetVelocity = RPM.zero();

    private Angle targetPosition = Rotations.zero();

    public SimpleMotorMechanism(SimpleMotorMechanismConfig config) {

        super(Objects.requireNonNull(config, config.getName() + "/config is null").getName());

        this.config = config;

        this.motors = config.getAllMotors();

        for (Motor motor : motors) {

            motorIOs.add(
                Logger.hasReplaySource() 
                    ? new MotorIO() {} 
                    : new MotorIOSpark(motor)
            );

            motorInputs.add(
                new MotorIOInputsAutoLogged()
            );
        }
    }

    private String getMotorName(int index) {
        return getName() + "/" + (index == 0 ? "Leader" : "Follower #" + index);
    }

    @Override
    protected void inputPeriodic() {
        for (int i = 0; i < motorIOs.size(); i++) {
            motorIOs.get(i).updateInputs(motorInputs.get(i));
            Logger.processInputs(getMotorName(i), motorInputs.get(i));
        }
    }

    @Override
    protected void loggingPeriodic() {

        for (int i = 0; i < motors.size(); i++) {

            String classAndMotorName = getName() + "/" + getMotorName(i);

            Logger.recordOutput(
                classAndMotorName + "/position", getPosition(i)
            );

            Logger.recordOutput(
                classAndMotorName + "/velocity", getVelocity(i)
            );

            Logger.recordOutput(
                classAndMotorName + "/current", getCurrent(i)
            );
        }
    }

    @Override
    protected void outputPeriodic() {
        MotorIO leaderIO = motorIOs.get(0);

        switch (mode) {

            case STOP -> leaderIO.stop();

            case PERCENT -> leaderIO.setPctTo(targetPct);

            case VELOCITY -> leaderIO.setVelocityTo(targetVelocity);

            case POSITION -> leaderIO.setPositionTo(targetPosition);
        }
    }

    private void setPctTarget(double pct) {

        mode = ControlMode.PERCENT;

        targetPct = pct;
    }

    private void setVelocityTarget(AngularVelocity vel) {

        mode = ControlMode.VELOCITY;

        targetVelocity = vel;
    }

    private void setPositionTarget(Angle angle) {

        mode = ControlMode.POSITION;

        targetPosition = angle;
    }

    private void halt() {

        mode = ControlMode.STOP;

        targetPct = 0.0;

        targetVelocity = RPM.zero();

        targetPosition = Rotations.zero();
    }

    /**
     * Runs the mechanism's motor(s) at a given percent amount [-1.0, 1.0].
     * 
     * @param pct - percent to run the motor at
     * 
     * @return The command that runs the motor(s) at the given percent speed
     */
    public Command setPctTo(double pct) {
        return run(coroutine -> {
            setPctTarget(pct);
            coroutine.park();
        })
        .whenCanceled(this::halt)
        .named(getName() + "/Run at Percent Command");
    }

    /**
     * Runs the mechanism's motor(s) at a percent that is re-read every loop.
     * 
     * @param pct - supplier of the percent to run the motor at [-1.0, 1.0]
     * 
     * @return The command that runs the motor(s) at the supplied percent
     */
    public Command setPctTo(DoubleSupplier pct) {
        return run(coroutine -> {
            while (true) {
                setPctTarget(pct.getAsDouble());
                coroutine.yield();
            }
        })
        .whenCanceled(this::halt)
        .named(getName() + "/Run at Supplied Percent Command");
    }

    /**
     * Runs the mechanism's motor(s) at a given {@link AngularVelocity}.
     * 
     * @param vel - {@link AngularVelocity}
     * 
     * @return The command that runs the motor(s) at the given {@link AngularVelocity}
     */
    public Command setVelocityTo(AngularVelocity vel) {
        return run(coroutine -> {
            setVelocityTarget(vel);
            coroutine.park();
        })
        .whenCanceled(this::halt)
        .named(getName() + "/Run at Angular Velocity Command");
    }

    /**
     * Runs the mechanism's motor(s) at an {@link AngularVelocity} that is re-read every loop.
     * 
     * @param vel - supplier of the {@link AngularVelocity}
     * 
     * @return The command that runs the motor(s) at the supplier {@link AngularVelocity}
     */
    public Command setVelocityTo(Supplier<AngularVelocity> vel) {
        return run(coroutine -> {
            while (true) {
                setVelocityTarget(vel.get());
                coroutine.yield();
            }
        })
        .whenCanceled(this::halt)
        .named(getName() + "/Run at Supplied Angular Velocity Command");
    }

    /**
     * Runs the mechanism's motor(s) to a certain {@link Angle}.
     * 
     * @param angle - the {@link Angle} to rotate to
     * 
     * @return The command that runs the motor(s) to the given {@link Angle}
     */
    public Command setPositionTo(Angle angle) {
        return run(coroutine -> {
            setPositionTarget(angle);
            coroutine.park();
        })
        .whenCanceled(this::halt)
        .named(getName() + "/To Position Command");
    }

    /**
     * Runs the mechanism's motor(s) to a certain {@link Angle} that is re-read every loop.
     * 
     * @param angle - supplier of the {@link Angle} to rotate to
     * 
     * @return The command that runs the motor(s) to the supplied {@link Angle}
     */
    public Command setPositionTo(Supplier<Angle> angle) {
        return run(coroutine -> {
            while (true) {
                setPositionTarget(angle.get());
                coroutine.yield();
            }
        })
        .whenCanceled(this::halt)
        .named(getName() + "/To Supplied Position Command");
    }

    /**
     * @return The command that stops the motor(s)
     */
    public Command stop() {
        return run(
            coroutine -> halt()
        ).named("Stop Command");
    }

    /**
     * @return The command that resets the encoder position to zero
     */
    public Command zero() {
        return run(coroutine -> motorIOs.get(0).resetPositionTo(Rotations.zero()))
            .named(getName() + "/Zero Command");
    }

    /**
     * @param index - the motor's index
     * 
     * @return The motor's position
     */
    public Angle getPosition(int index) {
        return motorInputs.get(index).position;
    }

    /**
     * @return The leader motor's position
     */
    public Angle getPosition() {
        return getPosition(0);
    }

    /**
     * @param index - the motor's index
     * 
     * @return The motor's velocity
     */
    public AngularVelocity getVelocity(int index) {
        return motorInputs.get(index).velocity;
    }

    /**
     * @return The leader motor's velocity
     */
    public AngularVelocity getVelocity() {
        return getVelocity(0);
    }

    /**
     * @param index - the motor's index
     * 
     * @return The motor's current
     */
    public Current getCurrent(int index) {
        return motorInputs.get(index).current;
    }

    /**
     * @return The leader motor's current
     */
    public Current getCurrent() {
        return getCurrent(0);
    }

    /**
     * @param index - the motor's index
     * 
     * @return The motor's bus voltage
     */
    public Voltage getBusVoltage(int index) {
        return motorInputs.get(index).busVolts;
    }

    /**
     * @return The leader motor's bus voltage
     */
    public Voltage getBusVoltage() {
        return getBusVoltage(0);
    }

    /**
     * @param index - the motor's index
     * 
     * @return The motor's temperature
     */
    public Temperature getTemp(int index) {
        return motorInputs.get(index).temp;
    }

    /**
     * @return The leader motor's temperature
     */
    public Temperature getTemp() {
        return getTemp(0);
    }

    /**
     * @param index - the motor's index
     * 
     * @return The motor's CANPort
     */
    public CANPort getCanPort(int index) {
        return motors.get(index).getCanPort();
    }

    /**
     * @return The leader motor's CANPort
     */
    public CANPort getCanPort() {
        return getCanPort(0);
    }

    /**
     * @param index - the motor's index
     * 
     * @return The motor's id
     */
    public int getID(int index) {
        return motors.get(index).getID();
    }

    /**
     * @return The leader motor's id
     */
    public int getID() {
        return getID(0);
    }

    /**
     * @return The commanded setpoint as an {@link Angle} in position mode or an 
     *         {@link AngularVelocity} in velocity mode; NaN in any other mode
     */
    public Measure<?> getSetpoint() {

        return switch (mode) {
            
            case VELOCITY -> targetVelocity;

            case POSITION -> targetPosition;

            default -> Value.of(Double.NaN);
        };
    }

    /**
     * @return The error of the pid loop (setpoint - measurement); NaN when not in position or 
     *         velocity mode
     */
    public Measure<?> getError() {

        return switch (mode) {

            case VELOCITY -> targetVelocity.minus(getVelocity());

            case POSITION -> targetPosition.minus(getPosition());

            default -> Value.of(Double.NaN);
        };
    }

    /**
     * @param target    - the position to compare against
     * @param tolerance - tolerance on either side of the target
     * 
     * @return True when the position is within +/- the tolerance of the target
     */
    public boolean isNear(Angle target, Angle tolerance) {
        return getPosition().isNear(target, tolerance);
    }

    /**
     * @param target    - the velocity to compare against
     * @param tolerance - tolerance on either side of the target
     * 
     * @return True when the velocity is within +/- the tolerance of the target
     */
    public boolean isNear(AngularVelocity target, AngularVelocity tolerance) {
        return getVelocity().isNear(target, tolerance);
    }




}
