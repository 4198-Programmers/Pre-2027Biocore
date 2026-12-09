// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package first.robot;

import static org.wpilib.units.Units.Seconds;

import org.wpilib.command3.Scheduler;
import org.wpilib.command3.button.CommandXboxController;
import org.wpilib.driverstation.DriverStationDisplay;
import org.wpilib.framework.OpModeRobot;
import org.wpilib.system.Notifier;

import com.team4198.lib.mechanisms.PeriodicMechanism;
import com.team4198.lib.vision.objectDetection.GamePieceRegistry;

import first.robot.mechanisms.example.ExampleMechanism;
import first.robot.mechanisms.swerve.SwerveMechanism;
import first.robot.mechanisms.vision.VisionMechanism;

public class Robot extends OpModeRobot {

	// The robot's controllers are defined here...
	public final CommandXboxController driver = new CommandXboxController(0);
	public final CommandXboxController operator = new CommandXboxController(1);

	// The robot's mechanisms are defined here...
	public final ExampleMechanism example = new ExampleMechanism();
	public final SwerveMechanism swerve = new SwerveMechanism();

	public final GamePieceRegistry registry = new GamePieceRegistry();
	public final VisionMechanism vision = new VisionMechanism(registry);

	private final Notifier simulationNotifier = new Notifier(swerve::simIterate);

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

	@Override
	public void simulationInit() {
		simulationNotifier.setName("Swerve Simulation");
		simulationNotifier.startPeriodic(SwerveMechanism.SIMULATION_PERIOD.in(Seconds));
	}
}
