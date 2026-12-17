package org.firstinspires.ftc.teamcode.config;

import com.pedropathing.math.Pose;

/** Simple Pollen Auto shoots at START, then follows a straight line to END. */
public final class AutonomousConfig {
    private AutonomousConfig() { }

    // Pedro field coordinates at the odometry reference. Heading zero faces +X.
    public static final Pose START = new Pose(56.7, 9.0, Math.toRadians(0));
    public static final Pose END = new Pose(58.05, 25.69, Math.toRadians(0));

    public static final double FEED_SECONDS = 5.0;
    public static final double PATH_SPEED_INCHES_PER_SECOND = 24.0;
    public static final double DRIVE_TIMEOUT_SECONDS = 12.0;
    public static final double POSITION_TOLERANCE_INCHES = 1.0;
    public static final double HEADING_TOLERANCE_RADIANS = Math.toRadians(3);
    public static final double SETTLED_SPEED_INCHES_PER_SECOND = 1.0;
    public static final double SETTLED_TURN_RADIANS_PER_SECOND = Math.toRadians(5);
}
