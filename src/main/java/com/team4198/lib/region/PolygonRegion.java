// Copyright (c) 2026 FRC Team 4198 - RoboCats
//
// Use of this source code is governed by the MIT license that can be
// found in the LICENSE file at the root directory of this project.

package com.team4198.lib.region;

import org.wpilib.math.geometry.Translation2d;

import com.team2052.lib.geometry.Polygon;

public class PolygonRegion implements Region {

    private final Polygon polygon;

    private PolygonRegion(Polygon polygon) {
        this.polygon = polygon;
    }

    /**
     * @param vertices - vertices that make up the polygon
     * 
     * @return A {@link PolygonRegion} from a list of vertices (points)
     */
    public static PolygonRegion fromVertices(Translation2d... vertices) {
        return new PolygonRegion(new Polygon(vertices));
    }

    @Override
    public boolean contains(Translation2d point) {
        return polygon.isPointInPolygon(point);
    }

}