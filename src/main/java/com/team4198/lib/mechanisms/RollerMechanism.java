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

    /**
     * Runs the roller at a given percent amount [-1.0, 1.0].
     * @param pct - percent to run the motor at
     * 
     * @return The command that runs the roller at the given percent speed
     */
    public Command runAtPercentCommand(double pct) {
        return run(coroutine -> {
            leader.setPct(pct);
            coroutine.park();
        })
        .whenCanceled(() -> leader.stop())
        .named(getName() + "Run at Percent Command");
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
