package com.team4198.lib.mechanisms;

import java.util.Objects;
import java.util.function.DoubleSupplier;

import org.wpilib.command3.Command;
import org.wpilib.hardware.bus.CANPort;
import org.wpilib.telemetry.Telemetry;

import com.revrobotics.spark.SparkLowLevel.MotorType;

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

        for (var f : constants.getFollowers()) {
            leader.addFollower(f.motor(), f.inverted());
        }
    }

    /**
     * Logs position, velocity and current of the leader motor.
     */
    @Override
    public void loggingPeriodic() {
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
        .named(getName() + "Run at Percent Command");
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
        .named(getName() + "Run at Supplied Percent Command");
    }

    /**
     * Runs the mechanism's motor(s) at a given rpm amount [0, max rpm].
     * 
     * @param rpm - rpm to run the motor at
     * 
     * @return The command that runs the motor(s) at the given rpm
     */
    public Command setVelocityTo(double rpm) {
        return run(coroutine -> {
            leader.setVelocityTo(rpm);
            coroutine.park();
        })
        .whenCanceled(() -> leader.stop())
        .named(getName() + "Run at RPM Command");
    }

    /**
     * Runs the mechanism's motor(s) to a certain position measured in rotations.
     * 
     * @param rotations - amount of rotations to rotate to
     * 
     * @return The command that runs the motor(s) to the given position
     */
    public Command setPositionTo(double rotations) {
        return run(coroutine -> {
            leader.setPositionTo(rotations);
            coroutine.park();
        })
        .whenCanceled(() -> leader.stop())
        .named(getName() + "To Position Command");
    }

    /**
     * @return The command that stops the motor(s)
     */
    public Command stop() {
        return setPctTo(0);
    }

    /**
     * @return The command that resets the encoder position to zero
     */
    public Command zero() {
        return run(coroutine -> leader.resetPositionTo(0))
            .named(getName() + "Zero Command");
    }

    /**
     * @return The encoder position in rotations
     */
    public double getPosition() {
        return leader.getPosition();
    }

    /**
     * @return The encoder velocity in rotations per minute
     */
    public double getVelocity() {
        return leader.getVelocity();
    }

    /**
     * @return The setpoint of the motor's pid
     */
    public double getSetpoint() {
        return leader.getSetpoint();
    }

    /**
     * @return The error of the pid loop (setpoint - measurement)
     */
    public double getError() {
        return leader.getError();
    }

    /**
     * @param tolerance - tolerance on either side of the setpoint
     * 
     * @return True when the measurement is at the setpoint within +/- the tolerance
     */
    public boolean atSetpoint(double tolerance) {
        return Math.abs(getError()) <= tolerance;
    }

    /**
     * @return The motor's output current in Amps
     */
    public double getCurrent() {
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

    /**
     * @return The type of the motor (kBrushed or kBrushless)
     */
    public MotorType getType() {
        return leader.getMotorType();
    }
}
