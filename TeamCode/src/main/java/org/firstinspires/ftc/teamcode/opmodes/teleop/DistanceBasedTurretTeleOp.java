package org.firstinspires.ftc.teamcode.opmodes.teleop;

import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.util.ElapsedTime;
import com.qualcomm.robotcore.util.Range;

import org.firstinspires.ftc.teamcode.config.FieldConfig;
import org.firstinspires.ftc.teamcode.config.FieldConfig.StartPosition;
import org.firstinspires.ftc.teamcode.config.FieldConfig.Target;
import org.firstinspires.ftc.teamcode.config.RobotConstants;
import org.firstinspires.ftc.teamcode.config.ShooterConfig;
import org.firstinspires.ftc.teamcode.subsystems.ShooterMath;
import org.firstinspires.ftc.teamcode.subsystems.ShooterMath.Shot;

/** Track the selected hive every loop, even before the operator requests spin. */
@TeleOp(name = "Distance-Based Turret TeleOp", group = "Silly Servos")
public final class DistanceBasedTurretTeleOp extends PollenTeleOp {
    private static final double RPM_TOLERANCE_FRACTION = 0.05;
    private static final double RPM_TOLERANCE_MIN = 75;
    private static final double RPM_SETTLE_SECONDS = 0.5;

    private final StartPosition[] starts = StartPosition.values();
    private StartPosition selected = starts[0];
    private boolean previousLeft, previousRight;
    private final ElapsedTime settleTimer = new ElapsedTime();
    private boolean atSpeed;

    @Override
    public void init_loop() {
        // Move once per press. The SDK stops calling init_loop at Play.
        boolean left = gamepad1.dpad_left;
        boolean right = gamepad1.dpad_right;
        int step = 0;
        if (left && !previousLeft) step--;
        if (right && !previousRight) step++;
        selected = starts[(selected.ordinal() + step + starts.length) % starts.length];
        previousLeft = left;
        previousRight = right;
        super.init_loop();
    }

    @Override
    protected Pose startingPose() {
        if (!selected.isMeasured() || !selected.alliance.pollenHive.isMeasured()) return null;
        return selected.toPedroPose();
    }

    @Override
    protected void showSetup() {
        telemetry.addData("G1 D-pad left/right selects start", selected.label);
        if (startingPose() == null) {
            telemetry.addLine("BLOCKED. Measure the selected start and target in FieldConfig.java.");
        } else {
            telemetry.addData("Place robot at X/Y (in), heading (deg)", "%.2f, %.2f, %.1f",
                    selected.xInches, selected.yInches, selected.headingDegrees);
        }
        Target target = selected.alliance.pollenHive;
        telemetry.addData("Hive X/Y/height (in)", "%.2f / %.2f / %.2f",
                target.xInches, target.yInches, target.heightInches);
        telemetry.addData("Fixed launch angle (deg)", "%.1f", Math.toDegrees(ShooterConfig.LAUNCH_ANGLE_RADIANS));
        telemetry.addLine("Hold G1 LB to aim the chassis. Stop driving before shooting.");
    }

    @Override
    protected void updateRobot(Pose pose, Action action, double measuredRpm) {
        Shot shot = ShooterMath.solve(pose, selected.alliance.pollenHive);
        if (gamepad1.left_bumper) aimAtHive(shot);
        else driveWithSticks(RobotConstants.DISTANCE_MODE_FIELD_CENTRIC);

        telemetry.addData("Start", selected.label);
        telemetry.addData("Pose (in, deg)", "%.1f, %.1f, %.1f", pose.x(), pose.y(), Math.toDegrees(pose.heading()));
        if (shot != null) {
            telemetry.addData("Exit to hive (in)", "%.1f", shot.distanceMeters / FieldConfig.METERS_PER_INCH);
            telemetry.addData("Calculated RPM", "%.0f", shot.wheelRpm);
            telemetry.addData("Aim error (deg)", "%.1f", Math.toDegrees(shot.headingErrorRadians));
        } else {
            telemetry.addLine("No valid shot. Check distance, geometry and maximum RPM.");
        }

        if (!action.spinsFlywheel() || shot == null) {
            atSpeed = false;
            turret.stop();
            return;
        }

        turret.spin(shot.wheelRpm);
        boolean ready = rpmSettled(shot.wheelRpm, measuredRpm);
        turret.setGateOpen(action == Action.SHOOT && ready);
        telemetry.addData("Flywheel", ready ? "At speed" : "Waiting for RPM");
    }

    private void aimAtHive(Shot shot) {
        double turn = 0;
        if (shot != null && Math.abs(shot.headingErrorRadians) > RobotConstants.AIM_TOLERANCE_RADIANS) {
            turn = Range.clip(RobotConstants.AIM_KP * shot.headingErrorRadians,
                    -RobotConstants.MAX_AIM_POWER, RobotConstants.MAX_AIM_POWER);
        }
        drive.setDrivePowers(0, 0, turn, false);
    }

    private boolean rpmSettled(double target, double measured) {
        double tolerance = Math.max(RPM_TOLERANCE_MIN, target * RPM_TOLERANCE_FRACTION);
        boolean inRange = Double.isFinite(measured) && Math.abs(measured - target) <= tolerance;
        if (inRange && !atSpeed) settleTimer.reset();
        atSpeed = inRange;
        return atSpeed && settleTimer.seconds() >= RPM_SETTLE_SECONDS;
    }
}
