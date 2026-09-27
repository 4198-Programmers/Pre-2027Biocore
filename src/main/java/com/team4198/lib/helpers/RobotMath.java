package com.team4198.lib.helpers;

public class RobotMath {
    /**
     * Rounds a value to the amount of decimals specified.
     *
     * @param value    - the value to round
     * @param decimals - number of trailing zeros
     * @return Rounded value
     * @throws IllegalArgumentException if decimals < 0
     */
    public static double round(double value, int decimals) {
        if (decimals < 0) {
            throw new IllegalArgumentException("decimals must be >= 0");
        }

        return Math.round(value * Math.pow(10, decimals)) / Math.pow(10, decimals);
    }
}