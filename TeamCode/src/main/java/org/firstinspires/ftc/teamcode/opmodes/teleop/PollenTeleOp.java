package org.firstinspires.ftc.teamcode.opmodes.teleop;

import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.util.Range;

import org.firstinspires.ftc.teamcode.config.FieldConfig;
import org.firstinspires.ftc.teamcode.config.RobotConstants;
import org.firstinspires.ftc.teamcode.pedroPathing.PedroMecanumDrive;
import org.firstinspires.ftc.teamcode.subsystems.IntakeTransfer;
import org.firstinspires.ftc.teamcode.subsystems.Turret;

/** Shared match controls. Each mode chooses its starting pose, drive, RPM and gate policy. */
public abstract class PollenTeleOp extends OpMode {
    protected PedroMecanumDrive drive;
    protected Turret turret;
    private IntakeTransfer intake;
    private boolean running;

    protected enum Action {
        IDLE, COLLECT, SPIN, SHOOT, REVERSE;

        static Action from(Gamepad pad) {
            if (pad.x) return REVERSE;
            if (pad.right_trigger > 0.1 || (pad.right_bumper && pad.left_bumper)) return SHOOT;
            if (pad.right_bumper) return SPIN;
            if (pad.left_bumper) return COLLECT;
            return IDLE;
        }

        boolean spinsFlywheel() {
            return this == SPIN || this == SHOOT;
        }
    }

    protected abstract void showSetup();

    /** Return null to block Play when the field setup is incomplete. */
    protected abstract Pose startingPose();

    /** Set drive powers, flywheel and gate. The common loop handles the shared intake. */
    protected abstract void updateRobot(Pose pose, Action action, double measuredRpm);

    @Override
    public final void init() {
        turret = new Turret(hardwareMap);
        intake = new IntakeTransfer(hardwareMap);
        drive = new PedroMecanumDrive(hardwareMap);
        showSetup();
        showControls();
    }

    @Override
    public void init_loop() {
        showSetup();
        showControls();
    }

    @Override
    public final void start() {
        Pose start = startingPose();
        if (!FieldConfig.isFinite(start)) {
            showSetup();
            abort("Check the selected start and target in FieldConfig.");
            return;
        }
        drive.start(start);
        running = true;
    }

    @Override
    public final void loop() {
        if (!running) return;
        Pose pose = drive.update();
        if (!FieldConfig.isFinite(pose)) {
            abort("Invalid odometry. Check Pinpoint and re-INIT.");
            return;
        }

        Action action = Action.from(gamepad2);
        double measuredRpm = turret.getMeasuredRpm();
        updateRobot(pose, action, measuredRpm);

        boolean feeding = action == Action.SHOOT && turret.canFeed();
        if (action == Action.REVERSE) {
            intake.reverse();
            telemetry.addLine("Reversing intake");
        } else if (action == Action.COLLECT || feeding) {
            intake.forward();
            telemetry.addLine(feeding ? "Feeding pollen" : "Collecting pollen");
        } else {
            intake.stop();
            telemetry.addLine("Intake stopped");
        }

        telemetry.addData("Commanded / measured RPM", "%.0f / %.0f", turret.getCommandedRpm(), measuredRpm);
        telemetry.addData("Pollen gate", turret.isGateOpen() ? "Open" : "Closed");
        if (action == Action.SHOOT && turret.isGateOpen() && !feeding) telemetry.addLine("Opening gate");
        showControls();
    }

    protected final void driveWithSticks(boolean fieldCentric) {
        double driveLimit = RobotConstants.MAX_DRIVE_POWER;
        double turnLimit = RobotConstants.MAX_TURN_POWER;
        drive.setDrivePowers(
                Range.clip(-gamepad1.left_stick_y, -driveLimit, driveLimit),
                Range.clip(-gamepad1.left_stick_x, -driveLimit, driveLimit),
                Range.clip(-gamepad1.right_stick_x, -turnLimit, turnLimit),
                fieldCentric);
    }

    private void showControls() {
        telemetry.addLine("G1 left stick drives and strafes, right stick turns");
        telemetry.addLine("G2 RB spins | LB collects | RT or RB + LB shoots | X reverses");
        telemetry.update();
    }

    private void abort(String reason) {
        stop();
        telemetry.addData("Stopped", reason);
        telemetry.update();
        requestOpModeStop();
    }

    @Override
    public final void stop() {
        running = false;
        if (intake != null) intake.stop();
        if (turret != null) turret.stop();
        if (drive != null) drive.stop();
    }
}
