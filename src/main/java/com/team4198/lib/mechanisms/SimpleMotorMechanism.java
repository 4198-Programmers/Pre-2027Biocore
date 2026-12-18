// Copyright (c) 2026 FRC Team 4198 - RoboCats
//
// Use of this source code is governed by the MIT license that can be
// found in the LICENSE file at the root directory of this project.

package com.team4198.lib.mechanisms;

import java.util.Objects;
import java.util.function.DoubleSupplier;
import java.util.function.Supplier;

import org.wpilib.command3.Command;
import org.wpilib.hardware.bus.CANPort;
import org.wpilib.telemetry.Telemetry;
import org.wpilib.units.Measure;
import org.wpilib.units.measure.Angle;
import org.wpilib.units.measure.AngularVelocity;
import org.wpilib.units.measure.Current;

import com.team4198.lib.motor.Motor;

public abstract class SimpleMotorMechanism extends PeriodicMechanism {
    
    protected final SimpleMotorMechanismConstants constants;

    protected final Motor leader;

    public SimpleMotorMechanism(SimpleMotorMechanismConstants constants) {

        super(Objects.requireNonNull(constants, "constants").getName());

        this.constants = constants;

        this.leader = Objects.requireNonNull(
            constants.getLeader(),
            constants.getName() + " has no leader motor"
        );
    }

    /**
     * Logs position, velocity and current of the leader motor.
     */
    @Override
    public void periodic() {
        Telemetry.log(getName() + "/position", getPosition());
        Telemetry.log(getName() + "/velocity", getVelocity());
        Telemetry.log(getName() + "/current", getCurrent());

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
            leader.setPctTo(pct);
            coroutine.park();
        })
        .whenCanceled(leader::stop)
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
                leader.setPctTo(pct.getAsDouble());
                coroutine.yield();
            }
        })
        .whenCanceled(leader::stop)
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
            leader.setVelocityTo(vel);
            coroutine.park();
        })
        .whenCanceled(leader::stop)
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
                leader.setVelocityTo(vel.get());
                coroutine.yield();
            }
        })
        .whenCanceled(leader::stop)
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
            leader.setPositionTo(angle);
            coroutine.park();
        })
        .whenCanceled(leader::stop)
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
                leader.setPositionTo(angle.get());
                coroutine.yield();
            }
        })
        .whenCanceled(leader::stop)
        .named(getName() + "/To Supplied Position Command");
    }

    /**
     * @return The command that stops the motor(s)
     */
    public Command stop() {
        return run(
            coroutine -> {
                leader.stop();
            }
        ).named("Stop Command");
    }

    /**
     * @return The command that resets the encoder position to zero
     */
    public Command zero() {
        return run(coroutine -> leader.resetPositionTo(0))
            .named(getName() + "/Zero Command");
    }

    /**
     * @return The encoder position in rotations
     */
    public Angle getPosition() {
        return leader.getPosition();
    }

    /**
     * @return The encoder velocity in rotations per minute
     */
    public AngularVelocity getVelocity() {
        return leader.getVelocity();
    }

    /**
     * @return The setpoint of the motor's pid
     */
    public Measure<?> getSetpoint() {
        return leader.getSetpoint();
    }

    /**
     * @return The error of the pid loop (setpoint - measurement)
     */
    public Measure<?> getError() {
        return leader.getError();
    }

    /**
     * @param target    - the position to compare against
     * @param tolerance - tolerance on either side of the target
     * 
     * @return True when the position is within +/- the tolerance of the target
     */
    public boolean isNear(Angle target, Angle tolerance) {
        return leader.isNear(target, tolerance);
    }

    /**
     * @param target    - the velocity to compare against
     * @param tolerance - tolerance on either side of the target
     * 
     * @return True when the velocity is within +/- the tolerance of the target
     */
    public boolean isNear(AngularVelocity target, AngularVelocity tolerance) {
        return leader.isNear(target, tolerance);
    }

    /**
     * @return The motor's output current in Amps
     */
    public Current getCurrent() {
        return leader.getCurrent();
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
