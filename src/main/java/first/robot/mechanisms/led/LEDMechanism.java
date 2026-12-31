package first.robot.mechanisms.led;

import org.wpilib.drivers.motor.Spark;

/**
 * This mechanism is for using our robot's LED lights. The LED lights are 
 * controlled by a REV Robotics Blinkin LED controller. To set different 
 * patterns/colors, see 
 * https://docs.revrobotics.com/rev-crossover-products/blinkin/gs/patterns
 */
public class LEDMechanism {

    private final Spark blinkin = new Spark(LEDConstants.BLINKIN_PWM_PORT);

    public LEDMechanism() {}

    /**
     * Sets the pattern of the LED lights.
     * 
     * @param pattern - the pattern/color of the lights between [-1.0, 1.0]
     */
    public void setPattern(double pattern) {
        if (1 < pattern * pattern) {
            throw new IllegalArgumentException("Pattern must be between [-1.0, 1.0]");
        }

        blinkin.setThrottle(pattern);
    }

    /**
     * Sets the pattern to black (off).
     */
    public void stop() {
        setPattern(0.99);
    }

    public void strobeRed() {
        setPattern(-0.11);
    }
}
