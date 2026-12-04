// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package first.robot;

import org.wpilib.command3.Scheduler;
import org.wpilib.command3.button.CommandXboxController;
import org.wpilib.driverstation.DriverStationDisplay;
import org.wpilib.framework.OpModeRobot;

import com.team4198.lib.mechanisms.PeriodicMechanism;

import first.robot.mechanisms.example.ExampleMechanism;

public class Robot extends OpModeRobot {

	// The robot's controllers are defined here...
	private final CommandXboxController driver = new CommandXboxController(0);
	private final CommandXboxController operator = new CommandXboxController(1);

	public final ExampleMechanism example = new ExampleMechanism();

	public Robot() {}

	/** This method is called once when the Driver Station connects */
	@Override
	public void driverStationConnected() {
		DriverStationDisplay.addKeyedLine(
			"connected",
			"Driver Station has connected."
		);
	}

	/** This method is called periodically when no opmode is selected */
	@Override
	public void nonePeriodic() {}

	/** This method is called periodically when an opmode is selected */
	@Override
	public void robotPeriodic() {

		PeriodicMechanism.runPeriodics();

		Scheduler.getDefault().run();
	}
}
