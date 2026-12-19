// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package first.robot;

import static org.wpilib.units.Units.Seconds;

import org.littletonrobotics.junction.LoggedOpModeRobot;
import org.littletonrobotics.junction.Logger;
import org.littletonrobotics.junction.networktables.NT4Publisher;
import org.littletonrobotics.junction.wpilog.WPILOGWriter;
import org.wpilib.command3.Scheduler;
import org.wpilib.driverstation.DriverStationDisplay;
import org.wpilib.system.Notifier;

import com.team4198.lib.mechanisms.PeriodicMechanism;

import first.robot.mechanisms.example.ExampleMechanism;
import first.robot.mechanisms.swerve.SwerveMechanism;

public class Robot extends LoggedOpModeRobot {

	// The robot's mechanisms are defined here...
	public final ExampleMechanism example = new ExampleMechanism();
	public final SwerveMechanism swerve = new SwerveMechanism();

	private final Notifier simulationNotifier = new Notifier(swerve::simIterate);

	public Robot() {

		// Advantage Kit stuff
		Logger.recordMetadata("Robot", "AlphaBot");
		Logger.addDataReceiver(new WPILOGWriter());
		Logger.addDataReceiver(new NT4Publisher());
		Logger.start();
	}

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

		PeriodicMechanism.runInputs();

		Scheduler.getDefault().run();

		PeriodicMechanism.runLogging();

		PeriodicMechanism.runOutputs();
	}

	@Override
	public void simulationInit() {
		simulationNotifier.setName("Swerve Simulation");
		simulationNotifier.startPeriodic(SwerveMechanism.SIMULATION_PERIOD.in(Seconds));
	}
}
