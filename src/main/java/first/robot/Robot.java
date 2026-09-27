// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package first.robot;

import org.wpilib.framework.OpModeRobot;

import com.team4198.lib.mechanisms.PeriodicMechanism;

public class Robot extends OpModeRobot {

  private final RobotContainer container = RobotContainer.getInstance();

  private String opMode;

  public Robot() {
    opMode = super.getOpMode();
  }

  /** This method is called once when the Driver Station connects */
  @Override
  public void driverStationConnected() {}

  /** This method is called periodically when no opmode is selected */
  @Override
  public void nonePeriodic() {}

  /** This method is called periodically when an opmode is selected */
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
}
