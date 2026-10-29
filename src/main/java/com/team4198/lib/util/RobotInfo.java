package com.team4198.lib.util;

import org.wpilib.driverstation.Alliance;
import org.wpilib.driverstation.MatchState;

public class RobotInfo {
    

    public static boolean isRedAlliance() {
        return (MatchState.getAlliance().orElse(Alliance.BLUE) == Alliance.RED) 
            ? true 
            : false;
    }

    public static boolean isBlueAlliance() {
        return !isRedAlliance();
    }

    public static int getMatchNumber() {
        return MatchState.getMatchNumber();
    }
}