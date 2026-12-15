// Copyright (c) 2026 FRC Team 4198 - RoboCats
//
// Use of this source code is governed by the MIT license that can be
// found in the LICENSE file at the root directory of this project.

package com.team4198.lib.region;

import org.wpilib.math.geometry.Translation2d;
import org.wpilib.math.shape.Rectangle2d;

public class RectangleRegion implements Region {

    private final Rectangle2d region;

    private RectangleRegion(Translation2d a, Translation2d b) {
        this.region = new Rectangle2d(a, b);
    }

    /**
     * <p>
     * Statically returns a rectangular region with two diagonal points: a and b.
     * </p>
     * 
     * <p>
     * 'A' indicates the first point and 'B' indicates the second.
     * </p>
     * 
     * <pre>
     *     +----------B
     *     |          |
     *     |  Region  |
     *     |          |
     *     A----------+
     * </pre>
     * 
     * @param a - the first point
     * @param b - the second point
     * 
     * @return A region defined by two points
     */
    public static RectangleRegion fromTwoPoints(Translation2d a, Translation2d b) {
        return new RectangleRegion(a, b);
    }

    /**
     * <p>
     * Statically returns a region with a location at the bottom-left
     * corner of a rectangle and a dimension extending up and right.
     * </p>
     *
     * <p>
     * 'L' indicates the location and 'D' indicates the dimension.
     * </p>
     * 
     * <pre>
     *          D.x
     *     +----------+
     *     |          |
     *     |  Region  | D.y
     *     |          |
     *     L----------+
     * </pre>
     *
     * @param location  the bottom-left corner of the region
     * @param dimension the width and height of the region
     * 
     * @return A region defined by a location and dimension
     */
    public static RectangleRegion fromLocationAndDimension(Translation2d location, Translation2d dimension) {
        return new RectangleRegion(location, location.plus(dimension));
    }

    /**
     * @param point - the point to check
     * 
     * @return True if the region contains the point
     */
    @Override
    public boolean contains(Translation2d point) {
        return region.contains(point);
    }
}