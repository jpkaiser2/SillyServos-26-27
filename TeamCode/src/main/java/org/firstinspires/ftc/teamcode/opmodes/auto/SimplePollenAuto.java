package org.firstinspires.ftc.teamcode.opmodes.auto;

import com.pedropathing.follower.Follower;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;
import com.pedropathing.math.Pose;
import com.pedropathing.math.Velocity;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.config.FieldConfig;
import org.firstinspires.ftc.teamcode.pedroPathing.Constants;
import org.firstinspires.ftc.teamcode.subsystems.IntakeTransfer;
import org.firstinspires.ftc.teamcode.subsystems.Turret;

import static com.pedropathing.api.Paths.line;
import static com.pedropathing.ivy.commands.Commands.instant;
import static com.pedropathing.ivy.commands.Commands.waitMs;
import static com.pedropathing.ivy.commands.Commands.waitUntil;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;
import static com.pedropathing.ivy.pedro.PedroCommands.hold;
import static org.firstinspires.ftc.teamcode.config.AutonomousConfig.*;
import static org.firstinspires.ftc.teamcode.config.ShooterConfig.FIXED_SPIN_UP_SECONDS;
import static org.firstinspires.ftc.teamcode.config.ShooterConfig.GATE_TRAVEL_SECONDS;
import static org.firstinspires.ftc.teamcode.config.ShooterConfig.MAX_WHEEL_RPM;

// Ivy sequence: hold start -> spin up -> open gate -> feed -> stop shooter -> drive.
@Autonomous(name = "Simple Pollen Auto", group = "Silly Servos")
public final class SimplePollenAuto extends LinearOpMode {
    private Follower follower;
    private Turret pollen;
    private IntakeTransfer intakeTransfer;
    private Pose targetPose;
    private Command routine;
    private final ElapsedTime motionTimer = new ElapsedTime();
    private final ElapsedTime phaseTimer = new ElapsedTime();
    private String phase = "Waiting for Play";
    private boolean shootingActive;

    @Override
    public void runOpMode() {
        Scheduler.reset();
        try {
            pollen = new Turret(hardwareMap);
            intakeTransfer = new IntakeTransfer(hardwareMap);
            if (!FieldConfig.isFinite(START) || !FieldConfig.isFinite(END) || Constants.foresightConfig == null) {
                telemetry.addLine("Check START and END in AutonomousConfig and the Foresight settings in Constants.");
                telemetry.update();
                waitForStart();
                return;
            }

            follower = Constants.createAutonomous(hardwareMap);
            follower.setPose(START);
            telemetry.addData("Start/shooting XY / heading", "%.2f, %.2f / %.1f deg",
                    START.x(), START.y(), Math.toDegrees(START.heading()));
            telemetry.addData("Destination XY / heading", "%.2f, %.2f / %.1f deg",
                    END.x(), END.y(), Math.toDegrees(END.heading()));
            telemetry.addData("Pollen RPM", "%.0f", MAX_WHEEL_RPM);
            telemetry.addData("Sequence", "Spin %.1f s, open gate %.1f s, feed %.1f s, stop shooter, drive",
                    FIXED_SPIN_UP_SECONDS, GATE_TRAVEL_SECONDS, FEED_SECONDS);
            telemetry.addLine("Place robot at configured start; check the straight route is clear.");
            telemetry.update();
            waitForStart();
            if (isStopRequested()) return;

            // The configured start must match the physical robot at Play.
            follower.setPose(START);
            follower.update();
            targetPose = START;
            routine = buildRoutine();
            shootingActive = false;
            motionTimer.reset();
            setPhase("Holding starting position");
            Scheduler.schedule(routine);
            while (opModeIsActive() && Scheduler.isScheduled(routine)) {
                follower.update();
                String fault = runningProblem();
                if (fault != null) {
                    setPhase("Stopped: " + fault);
                    Scheduler.cancel(routine);
                    stopOutputs();
                    report();
                    return;
                }
                Scheduler.execute();
                report();
                idle();
            }
        } finally {
            // Cancel command callbacks before shutting down hardware, including on exceptions/Stop.
            try {
                if (routine != null) Scheduler.cancel(routine);
                Scheduler.reset();
            } finally {
                stopOutputs();
            }
        }
    }

    private Command buildRoutine() {
        return sequential(
                hold(follower, START),
                waitUntil(this::atTargetPose),
                instant(this::startShooting),
                waitMs(FIXED_SPIN_UP_SECONDS * 1000),
                instant(() -> {
                    setPhase("Opening gate");
                    pollen.setGateOpen(true);
                }),
                waitUntil(pollen::canFeed),
                instant(() -> {
                    setPhase("Launching pollen");
                    intakeTransfer.forward();
                }),
                waitMs(FEED_SECONDS * 1000),
                instant(this::finishShooting),
                driveToEnd(),
                hold(follower, END),
                waitUntil(this::atTargetPose),
                instant(() -> {
                    stopOutputs();
                    setPhase("Finished shooting and driving");
                })
        );
    }

    private void startShooting() {
        shootingActive = true;
        setPhase("Spinning up");
        intakeTransfer.stop();
        pollen.setGateOpen(false);
        pollen.spin(MAX_WHEEL_RPM);
    }

    private void finishShooting() {
        intakeTransfer.stop();
        pollen.stop();
        shootingActive = false;
        targetPose = END;
        motionTimer.reset();
        setPhase("Driving after shooting");
    }

    private Command driveToEnd() {
        // With identical XY, hold(END) alone handles any heading change.
        if (Math.hypot(END.x() - START.x(), END.y() - START.y()) < 1e-6) return Command.NOOP;
        return follow(follower, line(START, END).linear(START, END)
                .with(Constants.foresightConfig.maxVelocityConstraint.at(PATH_SPEED_INCHES_PER_SECOND)))
                .until(this::atTargetPose);
    }

    private boolean validOdometry(Pose pose, Velocity velocity) {
        return FieldConfig.isFinite(pose) && velocity != null
                && Double.isFinite(velocity.linSpeed()) && Double.isFinite(velocity.omega);
    }

    private boolean atTargetPose() {
        Pose pose = follower.pose();
        Velocity velocity = follower.velocity();
        return validOdometry(pose, velocity)
                && positionError(pose) <= POSITION_TOLERANCE_INCHES
                && headingError(pose) <= HEADING_TOLERANCE_RADIANS
                && velocity.linSpeed() <= SETTLED_SPEED_INCHES_PER_SECOND
                && Math.abs(velocity.omega) <= SETTLED_TURN_RADIANS_PER_SECOND;
    }

    private String runningProblem() {
        Pose pose = follower.pose();
        Velocity velocity = follower.velocity();
        if (!validOdometry(pose, velocity)) return "invalid odometry";
        // Time initial settling and the post-shot drive separately from the shooting delays.
        if (!shootingActive && motionTimer.seconds() >= DRIVE_TIMEOUT_SECONDS) {
            return "target pose timeout after " + DRIVE_TIMEOUT_SECONDS + " s";
        }
        if (shootingActive && (positionError(pose) > 2 * POSITION_TOLERANCE_INCHES
                || headingError(pose) > 2 * HEADING_TOLERANCE_RADIANS)) {
            return "lost shooting position/heading";
        }
        return null;
    }

    private void setPhase(String phase) {
        this.phase = phase;
        phaseTimer.reset();
    }

    private double positionError(Pose pose) {
        return Math.hypot(pose.x() - targetPose.x(), pose.y() - targetPose.y());
    }

    private double headingError(Pose pose) {
        return Math.abs(FieldConfig.wrapToPi(pose.heading() - targetPose.heading()));
    }

    private void report() {
        telemetry.addData("Simple Pollen Auto", phase);
        telemetry.addData("Phase seconds", "%.1f", phaseTimer.seconds());
        telemetry.addData("Pollen RPM commanded / measured", "%.0f / %.0f",
                pollen.getCommandedRpm(), pollen.getMeasuredRpm());
        telemetry.addData("Gate", pollen.isGateOpen() ? "Open" : "Closed");
        telemetry.update();
    }

    private void stopOutputs() {
        if (intakeTransfer != null) intakeTransfer.stop();
        if (pollen != null) pollen.stop();
        if (follower != null) {
            follower.stop();
            follower.drivetrain.stop();
        }
    }
}
