package first.robot.utils;

import static org.wpilib.units.Units.Meters;

import org.wpilib.fields.Fields;
import org.wpilib.math.geometry.Translation2d;
import org.wpilib.units.measure.Distance;

import com.team4198.lib.region.RectangleRegion;

public class FieldConstants {
    public static final Fields FIELD = Fields.FRC_2026_REBUILT_WELDED; // TODO: Update to 2027
    
    public static final Distance FIELD_WIDTH = Meters.of(FIELD.width);
    public static final Distance FIELD_LENGTH = Meters.of(FIELD.length);

    public static final RectangleRegion BLUE_HALF = RectangleRegion.fromLocationAndDimension(
        new Translation2d(Meters.of(0), Meters.of(0)), 
        new Translation2d(FIELD_WIDTH, FIELD_LENGTH.div(2))
    );

    public static final RectangleRegion RED_HALF = RectangleRegion.fromLocationAndDimension(
        new Translation2d(Meters.of(0), FIELD_LENGTH.div(2)),
        new Translation2d(FIELD_WIDTH, FIELD_LENGTH.div(2))
    );
}