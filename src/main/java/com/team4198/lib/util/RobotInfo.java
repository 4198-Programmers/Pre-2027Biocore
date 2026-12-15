// Copyright (c) 2026 FRC Team 4198 - RoboCats
//
// Use of this source code is governed by the MIT license that can be
// found in the LICENSE file at the root directory of this project.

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