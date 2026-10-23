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

    /**
     * Reads hardware inputs and updates the mechanism's state. This method is 
     * called once per loop iteration.
     */
    public abstract void inputPeriodic();

    /**
     * Logs the mechanism's state (use for debugging). This method is called 
     * once per loop iteration.
     */
    public abstract void loggingPeriodic();

    /**
     * Writes outputs to hardware based on the mechanism's state. This method is 
     * called once per loop iteration.
     */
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