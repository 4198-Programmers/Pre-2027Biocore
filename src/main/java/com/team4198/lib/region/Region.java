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