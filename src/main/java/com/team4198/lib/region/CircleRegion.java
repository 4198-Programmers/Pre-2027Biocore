// Copyright (c) 2026 FRC Team 4198 - RoboCats
//
// Use of this source code is governed by the MIT license that can be
// found in the LICENSE file at the root directory of this project.

package com.team4198.lib.region;

import org.wpilib.math.geometry.Translation2d;
import org.wpilib.units.measure.Distance;

public class CircleRegion implements Region {

    private final Translation2d center;
    private final Distance radius;

    private CircleRegion(Translation2d center, Distance radius) {
        if (radius.baseUnitMagnitude() < 0) {
            throw new IllegalArgumentException("Radius in a circle region cannot be negative!");
        }

        this.center = center;
        this.radius = radius;
    }

    /**
     * @param center - center of the circle
     * @param radius - the radius of the circle
     * @return A {@link CircleRegion} made from a location and a radius
     */
    public static CircleRegion fromCenterAndRadius(Translation2d center, Distance radius) {
        return new CircleRegion(center, radius);
    }

    /**
     * @return True if the region contains the point
     */
    @Override
    public boolean contains(Translation2d point) {
        return center.getDistance(point) <= radius.baseUnitMagnitude();
    }
}