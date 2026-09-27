package com.team4198.lib.mechanisms;

import org.wpilib.command3.Command;

public abstract class RollerMechanism extends PeriodicMechanism {
    protected final RollerMechanismConstants constants;

    protected final Motor leader;

    public RollerMechanism(RollerMechanismConstants constants) {

        super(constants.getName());
        
        this.constants = constants;

        this.leader = constants.getLeader();
    }

    public Command runAtPercentCommand(double speed) {
        return run(coroutine -> {
            leader.set(speed);
            coroutine.park();
        })
        .whenCanceled(() -> leader.stop())
        .named(getName() + "Run at Percent Command");
    }

    /**
     * @return The encoder velocity in rotations per minute
     */
    public double getMotorSpeed() {
        return leader.getVelocity();
    }

    /**
     * @return The encoder position in rotations
     */
    public double getMotorPosition() {
        return leader.getPosition();
    }
}
