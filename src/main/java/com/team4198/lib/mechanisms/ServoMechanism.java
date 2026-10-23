package com.team4198.lib.mechanisms;

import org.wpilib.command3.Command;

public abstract class ServoMechanism extends PeriodicMechanism {
    
    protected final ServoMechanismConstants constants;

    protected final Motor leader;

    public ServoMechanism(ServoMechanismConstants constants) {

        super(constants.getName());

        this.constants = constants;

        this.leader = constants.getLeader();
    }

    public Command toPositionCommand(double rotations) {
        return run(coroutine -> {
            leader.setPosition(rotations);
            coroutine.park();
        })
        .whenCanceled(() -> leader.stop())
        .named(getName() + "To Position Command");
    }

    /**
     * @return The encoder velocity in rotations per minute
     */
    public double getVelocity() {
        return leader.getVelocity();
    }

    /**
     * @return The encoder position in rotations
     */
    public double getPosition() {
        return leader.getPosition();
    }
}
