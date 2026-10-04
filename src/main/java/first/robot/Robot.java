// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package first.robot;

import org.wpilib.framework.OpModeRobot;

import com.team4198.lib.mechanisms.PeriodicMechanism;

import first.robot.mechanisms.LED.LEDMechanism;

public class Robot extends OpModeRobot {

  private final RobotContainer container = RobotContainer.getInstance();

  public final LEDMechanism leds = new LEDMechanism();

  private String opMode;

  public Robot() {
    opMode = super.getOpMode();
  }

  /** This method is called once when the Driver Station connects */
  @Override
  public void driverStationConnected() {}

  /** Function called periodically every loop, regardless of enabled state or OpMode selection. */
  @Override
  public void robotPeriodic() {
    if (!super.getOpMode().equals(opMode)) {
      container.configureBindings(super.getOpMode());
      opMode = super.getOpMode();
    }

    PeriodicMechanism.runAllInputPeriodics();

    PeriodicMechanism.runAllLoggingPeriodics();

    PeriodicMechanism.runAllOutputPeriodics();
  }

  /** Function called once when the robot becomes disabled. */
  @Override
  public void disabledInit() {}

  /** Function called periodically while the robot is disabled. */
  @Override
  public void disabledPeriodic() {
    leds.strobeRed();
  }

  /** Function called once when the robot exits disabled state. */
  @Override
  public void disabledExit() {
    leds.stop();
  }

  /** This method is called periodically when no opmode is selected */
  @Override
  public void nonePeriodic() {}

  
}
