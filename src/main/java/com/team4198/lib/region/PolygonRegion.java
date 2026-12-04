package com.team4198.lib.region;

import java.util.List;

import org.wpilib.math.geometry.Translation2d;

public class PolygonRegion implements Region {

    private final List<Translation2d> vertices;

    private PolygonRegion(List<Translation2d> vertices) {
        if (vertices.size() < 3) {
            throw new IllegalArgumentException(
                    "A polygon region must have at least 3 vertices!");
        }

        this.vertices = List.copyOf(vertices);
    }

    /**
     * @param vertices - vertices that make up the polygon
     * 
     * @return A {@link PolygonRegion} from a list of vertices (points)
     */
    public static PolygonRegion fromVerticies(List<Translation2d> vertices) {
        return new PolygonRegion(vertices);
    }

    /**
     * Implementation of ray casting algorithm. Does not account for infinite
     * polygons or a point on a boundary so please don't break it. If possible, use
     * circles and rectangles instead.
     * 
     * @return True if the region contains the point
     */
    @Override
    public boolean contains(Translation2d point) {

        boolean inside = false;

        double x = point.getX();
        double y = point.getY();

        for (int i = 0, j = vertices.size() - 1; i < vertices.size(); j = i++) {
            Translation2d a = vertices.get(i);
            Translation2d b = vertices.get(j);

            double xi = a.getX();
            double yi = a.getY();

            double xj = b.getX();
            double yj = b.getY();

            boolean intersects = ((yi > y) != (yj > y)) && (x < (xj - xi) * (y - yi) / (yj - yi) + xi);

            if (intersects)
                inside = !inside;
        }

        return inside;
    }

}