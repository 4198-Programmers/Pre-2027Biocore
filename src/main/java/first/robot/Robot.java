// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package first.robot;

import org.littletonrobotics.junction.LogFileUtil;
import org.littletonrobotics.junction.LoggedOpModeRobot;
import org.littletonrobotics.junction.Logger;
import org.littletonrobotics.junction.networktables.NT4Publisher;
import org.littletonrobotics.junction.wpilog.WPILOGReader;
import org.littletonrobotics.junction.wpilog.WPILOGWriter;
import org.wpilib.command3.Scheduler;
import org.wpilib.driverstation.DriverStationDisplay;

import com.team4198.lib.mechanisms.PeriodicMechanism;

import first.robot.mechanisms.example.ExampleMechanism;

public class Robot extends LoggedOpModeRobot {

	private static final boolean REPLAY_MODE = false;

	// The robot's mechanisms are defined here...
	public final ExampleMechanism example;

	public Robot() {

		// This records the git hash (custom key for each commit) of the code every deploy
		Logger.recordMetadata("GitSHA", BuildConstants.GIT_SHA);

		Logger.recordMetadata("ProjectName", "Pre-2027Biocore"); // Set a metadata value

		Logger.addDataReceiver(new NT4Publisher()); // Publish data to NetworkTables

		if (isReal()) {
			// If the robot is actually running
			Logger.addDataReceiver(new WPILOGWriter()); // Log to a USB stick ("/U/logs")
			Logger.setVendorLogDirectory("/home/systemcore/logs/"); // Capture vendor logs
		} else if (REPLAY_MODE) {
			// If the robot is running in replay mode
			setUseTiming(false); // Run as fast as possible
			String logPath = LogFileUtil.findReplayLog(); // Pull the replay log from AdvantageScope (or prompt the user)
			Logger.setReplaySource(new WPILOGReader(logPath)); // Read replay log
			Logger.addDataReceiver(new WPILOGWriter(LogFileUtil.addPathSuffix(logPath, "_sim")).withNoCompression()); // Save outputs to a new log
		} else {
			// If the robot is running in simulation mode
			Logger.addDataReceiver(new WPILOGWriter("logs/sim"));
		}

		Logger.start(); // Start logging! No more data receivers, replay sources, or metadata values may be added.

		example = new ExampleMechanism();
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
	public void simulationStart() {}
}
