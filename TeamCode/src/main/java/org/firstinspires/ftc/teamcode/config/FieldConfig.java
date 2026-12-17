package org.firstinspires.ftc.teamcode.config;

import com.pedropathing.math.Pose;

/**
 * Official Pedro field frame: bottom-left = (0, 0), +X right, +Y up in the
 * BIOBUZZ field diagram. Field center = (70.75, 70.75) inches. Headings are counterclockwise
 * from +X (right). Positions/heights are inches; start headings are degrees.
 * https://pedropathing.com/docs/pathing/reference/coordinates
 */
public final class FieldConfig {
    public static final double METERS_PER_INCH = 0.0254;
    // The BIOBUZZ diagram is 141.5 inches wide; the docs' generic +72 example is nominal.
    public static final double FIELD_SIZE_INCHES = 141.5;
    public static final double FIELD_CENTER_INCHES = FIELD_SIZE_INCHES / 2;
    private static final double UNMEASURED = Double.NaN;

    // BIOBUZZ TU07, pp. 68-70, Figures 9-8 through 9-11. Nominal opening-center aim
    // points, with the hives in the match-start orientation (Figure 10-2, p. 81).
    // Both game pieces score in the SAME upward-facing cell for their alliance.
    private static final double HIVE_X_OFFSET_INCHES = 25.5 / 2;
    private static final double HIVE_UP_AIM_HEIGHT_INCHES = (53.5 + 65.6) / 2;
    private static final double HIVE_TILT_RADIANS = Math.toRadians(30);
    // Undo the tilt at the opening plane: r = y*cos(tilt) + (height-pivot)*sin(tilt).
    // r is half the level hive's 42.91-inch outside span, NOT half the 18.84-inch gap.
    private static final double HIVE_UP_Y_OFFSET_INCHES = (42.91 / 2
            - (HIVE_UP_AIM_HEIGHT_INCHES - 43.95) * Math.sin(HIVE_TILT_RADIANS))
            / Math.cos(HIVE_TILT_RADIANS);

    private FieldConfig() { }

    public static boolean isFinite(Pose pose) {
        return pose != null && Double.isFinite(pose.x()) && Double.isFinite(pose.y())
                && Double.isFinite(pose.heading());
    }

    /** Signed shortest turn in radians, in the interval [-pi, pi). */
    public static double wrapToPi(double angle) {
        double wrapped = (angle + Math.PI) % (2 * Math.PI);
        if (wrapped < 0) wrapped += 2 * Math.PI;
        return wrapped - Math.PI;
    }

    // Targets stay fixed even if a hive tips during play.
    public enum Alliance {
        RED(new Target(FIELD_CENTER_INCHES - HIVE_X_OFFSET_INCHES,
                FIELD_CENTER_INCHES - HIVE_UP_Y_OFFSET_INCHES, HIVE_UP_AIM_HEIGHT_INCHES)),
        BLUE(new Target(FIELD_CENTER_INCHES + HIVE_X_OFFSET_INCHES,
                FIELD_CENTER_INCHES + HIVE_UP_Y_OFFSET_INCHES, HIVE_UP_AIM_HEIGHT_INCHES));

        public final Target pollenHive;

        Alliance(Target pollenHive) {
            this.pollenHive = pollenHive;
        }
    }

    public enum StartPosition {
        // Measure at the odometry reference point before using distance mode.
        // Arguments: label, alliance, x inches, y inches, heading degrees.
        // Left/right are named from that alliance's view into the field.
        RED_RIGHT("Red Right", Alliance.RED, UNMEASURED, UNMEASURED, UNMEASURED),
        RED_LEFT("Red Left", Alliance.RED, UNMEASURED, UNMEASURED, UNMEASURED),
        BLUE_RIGHT("Blue Right", Alliance.BLUE, UNMEASURED, UNMEASURED, UNMEASURED),
        BLUE_LEFT("Blue Left", Alliance.BLUE, UNMEASURED, UNMEASURED, UNMEASURED);

        public final String label;
        public final Alliance alliance;
        public final double xInches;
        public final double yInches;
        public final double headingDegrees;

        StartPosition(String label, Alliance alliance, double xInches, double yInches,
                      double headingDegrees) {
            this.label = label;
            this.alliance = alliance;
            this.xInches = xInches;
            this.yInches = yInches;
            this.headingDegrees = headingDegrees;
        }

        public boolean isMeasured() {
            return Double.isFinite(xInches) && Double.isFinite(yInches)
                    && Double.isFinite(headingDegrees);
        }

        public Pose toPedroPose() {
            return new Pose(xInches, yInches, Math.toRadians(headingDegrees));
        }
    }

    public static final class Target {
        public final double xInches;
        public final double yInches;
        public final double heightInches;

        public Target(double xInches, double yInches, double heightInches) {
            this.xInches = xInches;
            this.yInches = yInches;
            this.heightInches = heightInches;
        }

        public boolean isMeasured() {
            return Double.isFinite(xInches) && Double.isFinite(yInches)
                    && Double.isFinite(heightInches) && heightInches >= 0;
        }
    }
}
