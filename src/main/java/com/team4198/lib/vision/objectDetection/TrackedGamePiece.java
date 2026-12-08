package com.team4198.lib.vision.objectDetection;

import org.wpilib.units.measure.Angle;

public class TrackedGamePiece {

    /* The yaw to the target from the cameras perspective */
    private Angle tx;

    /* The pitch to the target from the cameras perspective */
    private Angle ty;

    /* The percent of the screen covered by the object: (pixels covered by target) / (total pixels) */
    private double ta;

    /**
     * Creates an object representing a game piece using the yaw, pitch, and camera area from the limelight as its location.
     * 
     * @param tx - the yaw to the target from the cameras perspective
     * @param ty - the pitch to the target from the cameras perspective
     * @param ta - the percent of the screen covered by the object: (pixels covered by target) / (total pixels)
     */
    public TrackedGamePiece(Angle tx, Angle ty, double ta) {

        this.tx = tx;

        this.ty = ty;

        this.ta = ta;
    }

    /**
     * @return The yaw to the target from the cameras perspective
     */
    public Angle getYawToTarget() {
        return tx;
    }

    /**
     * @return The pitch to the target from the cameras perspective
     */
    public Angle getPitchToTarget() {
        return ty;
    }

    /**
     * @return The percent of the screen covered by the object: (pixels covered by target) / (total pixels)
     */
    public double getArea() {
        return ta;
    }
}
