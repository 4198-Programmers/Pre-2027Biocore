package com.team4198.lib.mechanisms;

import org.wpilib.command3.Command;
import org.wpilib.hardware.bus.CANPort;

import com.revrobotics.spark.SparkLowLevel.ControlType;
import com.revrobotics.spark.SparkLowLevel.MotorType;

public abstract class SimpleMotorMechanism extends PeriodicMechanism {
    
    protected final SimpleMotorMechanismConstants constants;

    protected final Motor leader;

    public SimpleMotorMechanism(SimpleMotorMechanismConstants constants) {

        super(constants.getName());
        
        this.constants = constants;

        this.leader = constants.getLeader();
    }

    /**
     * Runs the mechanism's motor(s) at a given percent amount [-1.0, 1.0].
     * 
     * @param pct - percent to run the motor at
     * 
     * @return The command that runs the motor(s) at the given percent speed
     */
    public Command setPct(double pct) {
        return run(coroutine -> {
            leader.setPct(pct);
            coroutine.park();
        })
        .whenCanceled(() -> leader.stop())
        .named(getName() + "Run at Percent Command");
    }

    /**
     * Runs the mechanism's motor(s) at a given rpm amount [0, max rpm].
     * 
     * @param rpm - rpm to run the motor at
     * 
     * @return The command that runs the motor(s) at the given rpm
     */
    public Command setRPM(double rpm) {
        return run(coroutine -> {
            leader.setVelocity(rpm);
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
    public Command setPosition(double rotations) {
        return run(coroutine -> {
            leader.setPosition(rotations);
            coroutine.park();
        })
        .whenCanceled(() -> leader.stop())
        .named(getName() + "To Position Command");
    }

    /**
     * @return The command that stops the motor(s)
     */
    public Command stop() {
        return setPct(0);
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
     * @param type - {@link ControlType} of the motor
     * 
     * @return The error of the pid loop (setpoint - measurement)
     */
    public double getError(ControlType type) {

        double stpnt = getSetpoint();

        switch (type) {

            case kPosition -> {
                return stpnt - getPosition();
            }

            case kVelocity -> {
                return stpnt - getVelocity();
            }

            default -> {
                throw new IllegalArgumentException(
                    "Must input either ControlType.kPosition or ControlType.kVelocity to use this method. Other control types are not supported."
                );
            }
        }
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
        return leader.getType();
    }
}
