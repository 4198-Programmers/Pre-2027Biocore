package com.team4198.lib.util;

public class RobotMath {
    /**
     * @param value - the value to round
     * @param decimals - number of trailing zeros
     * 
     * @return Rounded value to a specified number of decimals
     * 
     * @throws IllegalArgumentException if decimals < 0
     */
    public static double round(double value, int decimals) {
        
        if (decimals < 0) {
            throw new IllegalArgumentException("decimals must be >= 0");
        }

        return Math.round(value * Math.pow(10, decimals)) / Math.pow(10, decimals);
    }
}