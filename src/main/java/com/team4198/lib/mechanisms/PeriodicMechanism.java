package com.team4198.lib.mechanisms;

import java.util.ArrayList;
import java.util.List;

import org.wpilib.command3.Mechanism;

public abstract class PeriodicMechanism implements Mechanism {

    public static List<PeriodicMechanism> mechanisms = new ArrayList<>();

    protected final String name;

    public PeriodicMechanism(String name) {
        this.name = name;
        mechanisms.add(this);
    }

    @Override
    public String getName() {
        return name;
    }

    public abstract void inputPeriodic();

    public abstract void loggingPeriodic();

    public abstract void outputPeriodic();

    public static void runAllInputPeriodics() {
        for (PeriodicMechanism mechanism : mechanisms) {
            mechanism.inputPeriodic();
        }
    }

    public static void runAllLoggingPeriodics() {
        for (PeriodicMechanism mechanism : mechanisms) {
            mechanism.loggingPeriodic();
        }
    }

    public static void runAllOutputPeriodics() {
        for (PeriodicMechanism mechanism : mechanisms) {
            mechanism.outputPeriodic();
        }
    }
}