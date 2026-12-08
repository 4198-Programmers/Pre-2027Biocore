package com.team4198.lib.util;

import static org.wpilib.units.Units.Seconds;

import org.wpilib.driverstation.Alliance;
import org.wpilib.driverstation.MatchState;
import org.wpilib.system.Timer;
import org.wpilib.units.measure.Time;

public class RobotInfo {
    
    /**
     * @return True if the alliance is red
     */
    public static boolean isRedAlliance() {
        return (MatchState.getAlliance().orElse(Alliance.BLUE) == Alliance.RED) 
            ? true 
            : false;
    }

    /**
     * @return True if the alliance is blue
     */
    public static boolean isBlueAlliance() {
        return !isRedAlliance();
    }

    /**
     * @return The match number
     */
    public static int getMatchNumber() {
        return MatchState.getMatchNumber();
    }

    /**
     * @return The time left in the match in seconds
     */
    public static Time getMatchTime() {
        return Seconds.of(Timer.getMatchTime());
    }

    /**
     * @return A clock that only moves forward, for timestamping and expiring data.
     *         Not the match clock: this does not reset or count down
     */
    public static Time getTimestamp() {
        return Seconds.of(Timer.getMonotonicTimestamp());
    }
}