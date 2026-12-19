package com.team4198.lib.motor;

import org.wpilib.units.measure.Angle;
import org.wpilib.units.measure.AngularVelocity;

public class MotorIOSpark implements MotorIO {
    
    private final Motor motor;

    public MotorIOSpark(Motor motor) {
        this.motor = motor;
    }

    @Override
    public void updateInputs(MotorIOInputs inputs) {
        inputs.position = motor.getPosition();
        inputs.velocity = motor.getVelocity();
        inputs.current = motor.getCurrent();
        inputs.busVolts = motor.getBusVoltage();
        inputs.temp = motor.getTemp();
    }

    @Override
    public void setPctTo(double pct) {
        motor.setPctTo(pct);
    }

    @Override
    public void setVelocityTo(AngularVelocity vel) {
        motor.setVelocityTo(vel);
    }

    @Override
    public void setPositionTo(Angle angle) {
        motor.setPositionTo(angle);
    }

    @Override
    public void resetPositionTo(Angle angle) {
        motor.resetPositionTo(angle);
    }

    @Override
    public void stop() {
        motor.stop();
    }
}
