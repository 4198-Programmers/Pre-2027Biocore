package com.team4198.lib.mechanisms;

import java.util.ArrayList;
import java.util.List;

import org.wpilib.command3.Mechanism;

public abstract class PeriodicMechanism implements Mechanism {

    private static List<PeriodicMechanism> mechanisms = new ArrayList<>();

    protected final String name;

    public PeriodicMechanism(String name) {
        this.name = name;
        mechanisms.add(this);
    }

    @Override
    public String getName() {
        return name;
    }

    /**
     * Method that is called periodically (~20ms)
     */
    public abstract void periodic();

    public static void runPeriodics() {
        for (PeriodicMechanism mechanism : mechanisms) {
            mechanism.periodic();
        }
    }
}