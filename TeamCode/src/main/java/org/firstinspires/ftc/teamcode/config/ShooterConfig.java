package org.firstinspires.ftc.teamcode.config;

import com.qualcomm.robotcore.hardware.DcMotorSimple;

/** Fixed-angle pollen launcher. See docs/SHOOTERS.md for measurements and calibration. */
public final class ShooterConfig {
    private ShooterConfig() { }

    // The encoder measures motor output shaft revolutions before any external gearing.
    public static final DcMotorSimple.Direction MOTOR_DIRECTION = DcMotorSimple.Direction.REVERSE;
    public static final double TICKS_PER_MOTOR_REV = 28.0;
    public static final double WHEEL_REVS_PER_MOTOR_REV = 1.0;
    public static final double MAX_WHEEL_RPM = 3700.0;

    public static final double GATE_CLOSED_POSITION = 0.0;
    public static final double GATE_OPEN_POSITION = 1.0;
    public static final double GATE_TRAVEL_SECONDS = 1.0;
    public static final double FIXED_SPIN_UP_SECONDS = 1.5;

    // Distance mode only. Replace the example geometry with measurements at the ball exit.
    public static final double LAUNCH_HEIGHT_METERS = 0.4;
    public static final double WHEEL_DIAMETER_METERS = 0.096;
    public static final double LAUNCH_ANGLE_RADIANS = Math.toRadians(70);
    public static final double RPM_CORRECTION = 1.0;

    // Relative to the odometry reference, positive forward, left and counterclockwise.
    public static final double FORWARD_OFFSET_METERS = 0.0;
    public static final double LEFT_OFFSET_METERS = 0.0;
    public static final double HEADING_OFFSET_RADIANS = 0.0;
}
