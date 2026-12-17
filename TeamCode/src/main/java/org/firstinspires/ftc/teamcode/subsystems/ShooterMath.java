package org.firstinspires.ftc.teamcode.subsystems;

import com.pedropathing.math.Pose;

import org.firstinspires.ftc.teamcode.config.FieldConfig;
import org.firstinspires.ftc.teamcode.config.FieldConfig.Target;

import static org.firstinspires.ftc.teamcode.config.FieldConfig.METERS_PER_INCH;
import static org.firstinspires.ftc.teamcode.config.ShooterConfig.*;

/** Stationary, fixed-angle projectile model. See docs/SHOOTERS.md for the equations. */
public final class ShooterMath {
    private static final double GRAVITY = 9.81; // m/s²

    private ShooterMath() { }

    public static final class Shot {
        public final double distanceMeters;
        public final double headingErrorRadians;
        public final double wheelRpm;

        private Shot(double distanceMeters, double headingErrorRadians, double wheelRpm) {
            this.distanceMeters = distanceMeters;
            this.headingErrorRadians = headingErrorRadians;
            this.wheelRpm = wheelRpm;
        }
    }

    /** Takes Pedro field inches and radians. Returns null if the shot cannot be made. */
    public static Shot solve(Pose robot, Target target) {
        if (!FieldConfig.isFinite(robot) || target == null || !target.isMeasured()) return null;

        // Rotate the ball exit's offset into the field frame, then measure from the exit.
        double heading = robot.heading();
        double cos = Math.cos(heading);
        double sin = Math.sin(heading);
        double exitX = FORWARD_OFFSET_METERS * cos - LEFT_OFFSET_METERS * sin;
        double exitY = FORWARD_OFFSET_METERS * sin + LEFT_OFFSET_METERS * cos;
        double dx = (target.xInches - robot.x()) * METERS_PER_INCH - exitX;
        double dy = (target.yInches - robot.y()) * METERS_PER_INCH - exitY;
        double distance = Math.hypot(dx, dy);
        double height = target.heightInches * METERS_PER_INCH - LAUNCH_HEIGHT_METERS;

        double angle = LAUNCH_ANGLE_RADIANS;
        if (distance < 1e-6 || angle <= 0 || angle >= Math.PI / 2
                || WHEEL_DIAMETER_METERS <= 0 || RPM_CORRECTION <= 0) return null;

        // Gravity can only bring the ball below the straight line out of the launcher.
        double drop = distance * Math.tan(angle) - height;
        if (drop <= 0) return null;
        double flightTime = Math.sqrt(2 * drop / GRAVITY);
        double speed = distance / (Math.cos(angle) * flightTime);
        double rpm = 60 * RPM_CORRECTION * speed / (Math.PI * WHEEL_DIAMETER_METERS);
        double error = FieldConfig.wrapToPi(Math.atan2(dy, dx) - heading - HEADING_OFFSET_RADIANS);
        if (!Double.isFinite(error) || !Double.isFinite(rpm) || rpm <= 0 || rpm > MAX_WHEEL_RPM) {
            return null;
        }
        return new Shot(distance, error, rpm);
    }
}
