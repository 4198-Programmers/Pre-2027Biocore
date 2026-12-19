// Copyright (c) 2026 FRC Team 4198 - RoboCats
//
// Use of this source code is governed by the MIT license that can be
// found in the LICENSE file at the root directory of this project.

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
     * Reads hardware (or replay log) every ~20ms
     */
    protected abstract void inputPeriodic();

    /**
     * Records robot data every ~20ms
     */
    protected abstract void loggingPeriodic();

    /**
     * Pushes setpoints to hardware every ~20ms
     */
    protected abstract void outputPeriodic();

    /**
     * Runs the {@code inputPeriodic()} method of all mechanisms
     */
    public static void runInputs() {
        for (var mechanism : mechanisms) {
            mechanism.inputPeriodic();
        }
    }

    /**
     * Runs the {@code loggingPeriodic()} method of all mechanisms
     */
    public static void runLogging() {
        for (var mechanism : mechanisms) {
            mechanism.loggingPeriodic();
        }
    }

    /**
     * Runs the {@code outputPeriodic()} method of all mechanisms
     */
    public static void runOutputs() {
        for (var mechanism : mechanisms) {
            mechanism.outputPeriodic();
        }
    }
}