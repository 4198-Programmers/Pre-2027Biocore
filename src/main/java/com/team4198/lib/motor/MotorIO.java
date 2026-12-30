package com.team4198.lib.motor;

import static org.wpilib.units.Units.Amps;
import static org.wpilib.units.Units.Celsius;
import static org.wpilib.units.Units.RPM;
import static org.wpilib.units.Units.Rotations;
import static org.wpilib.units.Units.Volts;

import org.littletonrobotics.junction.AutoLog;
import org.wpilib.units.measure.Angle;
import org.wpilib.units.measure.AngularVelocity;
import org.wpilib.units.measure.Current;
import org.wpilib.units.measure.Temperature;
import org.wpilib.units.measure.Voltage;

public interface MotorIO {
    
    @AutoLog
    public static class MotorIOInputs {

        public Angle position = Rotations.zero();

        public AngularVelocity velocity = RPM.zero();

        public Current current = Amps.zero();

        public Voltage busVolts = Volts.zero();

        public Temperature temp = Celsius.zero();

    }

    default void updateInputs(MotorIOInputs inputs) {}

    default void setPctTo(double pct) {}

    default void setVelocityTo(AngularVelocity vel) {}

    default void setPositionTo(Angle angle) {}

    default void resetPositionTo(Angle angle) {}

    default void stop() {}
}
