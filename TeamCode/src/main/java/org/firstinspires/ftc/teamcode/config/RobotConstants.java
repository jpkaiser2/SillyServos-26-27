package org.firstinspires.ftc.teamcode.config;

import com.qualcomm.robotcore.hardware.DcMotorSimple;

/** Driver controls and intake. Pedro motor directions and pod offsets live in Constants. */
public final class RobotConstants {
    private RobotConstants() { }

    public static final double MAX_DRIVE_POWER = 1.0;
    public static final double MAX_TURN_POWER = 1.0;

    // Fixed Speed always uses field-centric drive relative to the heading at Play.
    public static final boolean DISTANCE_MODE_FIELD_CENTRIC = true;
    public static final double AIM_KP = 1.0; // Turn power per radian of heading error.
    public static final double MAX_AIM_POWER = 0.35;
    public static final double AIM_TOLERANCE_RADIANS = Math.toRadians(2);

    // Positive power must carry pollen toward the flywheel.
    public static final DcMotorSimple.Direction INTAKE_DIRECTION = DcMotorSimple.Direction.FORWARD;
    public static final double INTAKE_POWER = 1.0;
}
