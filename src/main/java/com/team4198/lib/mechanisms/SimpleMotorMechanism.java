// Copyright (c) 2026 FRC Team 4198 - RoboCats
//
// Use of this source code is governed by the MIT license that can be
// found in the LICENSE file at the root directory of this project.

package com.team4198.lib.mechanisms;

import static org.wpilib.units.Units.RPM;
import static org.wpilib.units.Units.Rotations;
import static org.wpilib.units.Units.Value;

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

import com.team4198.lib.motor.Motor;
import com.team4198.lib.motor.MotorIO;
import com.team4198.lib.motor.MotorIOInputsAutoLogged;
import com.team4198.lib.motor.MotorIOSpark;

public abstract class SimpleMotorMechanism extends PeriodicMechanism {

    private enum ControlMode {
        STOP,
        PERCENT,
        VELOCITY,
        POSITION
    }
    
    protected final SimpleMotorMechanismConstants constants;

    protected final Motor leader;

    private final MotorIO io;

    private final MotorIOInputsAutoLogged inputs = new MotorIOInputsAutoLogged();

    private ControlMode mode = ControlMode.STOP;

    private double targetPct = 0.0;
    
    private AngularVelocity targetVelocity = RPM.zero();

    private Angle targetPosition = Rotations.zero();

    public SimpleMotorMechanism(SimpleMotorMechanismConstants constants) {

        super(Objects.requireNonNull(constants, "constants").getName());

        this.constants = constants;

        this.leader = Objects.requireNonNull(
            constants.getLeader(),
            constants.getName() + " has no leader motor"
        );

        this.io = Logger.hasReplaySource() ? new MotorIO() {} : new MotorIOSpark(leader);
    }

    @Override
    protected void inputPeriodic() {

        io.updateInputs(inputs);

        Logger.processInputs(getName(), inputs);
    }

    @Override
    protected void loggingPeriodic() {

        Logger.recordOutput(getName() + "/position", getPosition());

        Logger.recordOutput(getName() + "/velocity", getVelocity());

        Logger.recordOutput(getName() + "/current", getCurrent());

        Logger.recordOutput(getName() + "/mode", mode);

        Logger.recordOutput(getName() + "/targetPercent", targetPct);

        Logger.recordOutput(getName() + "/targetVelocity", targetVelocity);

        Logger.recordOutput(getName() + "/targetPosition", targetPosition);
    }

    @Override
    protected void outputPeriodic() {
        switch (mode) {

            case PERCENT -> io.setPctTo(targetPct);

            case VELOCITY -> io.setVelocityTo(targetVelocity);

            case POSITION -> io.setPositionTo(targetPosition);

            case STOP -> io.stop();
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
        return run(coroutine -> io.resetPositionTo(Rotations.zero()))
            .named(getName() + "/Zero Command");
    }

    /**
     * @return The encoder position in rotations
     */
    public Angle getPosition() {
        return inputs.position;
    }

    /**
     * @return The encoder velocity in rotations per minute
     */
    public AngularVelocity getVelocity() {
        return inputs.velocity;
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
     * @return The error of the pid loop (setpoint - measurement); NaN when not in
     *         position or velocity mode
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

    /**
     * @return The motor's output current in Amps
     */
    public Current getCurrent() {
        return inputs.current;
    }

    /**
     * @return The CANPort of the motor
     */
    public CANPort getCanPort() {
        return leader.getCanPort();
    }

    /**
     * @return The ID of the motor
     */
    public int getID() {
        return leader.getID();
    }
}
