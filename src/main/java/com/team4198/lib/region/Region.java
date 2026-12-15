// Copyright (c) 2026 FRC Team 4198 - RoboCats
//
// Use of this source code is governed by the MIT license that can be
// found in the LICENSE file at the root directory of this project.

package com.team4198.lib.region;

import org.wpilib.math.geometry.Translation2d;

public interface Region {
    /**
     * @param point - the point to check
     * 
     * @return True if the region contains the point
     */
    boolean contains(Translation2d point);
}