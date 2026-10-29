package com.team4198.lib.region;

import org.wpilib.math.geometry.Translation2d;
import org.wpilib.math.shape.Rectangle2d;

public class Region {

    private Rectangle2d region;

    private Region(Translation2d a, Translation2d b) {
        this.region = new Rectangle2d(a, b);
    }

    public static Region twoPointRegion(Translation2d a, Translation2d b) {
        return new Region(a, b);
    }

    public static Region locationAndDimensionRegion(Translation2d location, Translation2d dimension) {
        return new Region(location, location.plus(dimension));
    }

    public boolean contains(Translation2d point) {
        return region.contains(point);
    }
}
