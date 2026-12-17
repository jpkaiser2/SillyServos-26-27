package org.firstinspires.ftc.teamcode.opmodes.teleop;

import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.config.ShooterConfig;

/** Manual aim, timed spin-up and a delayed gate close after releasing spin. */
@TeleOp(name = "Fixed Speed TeleOp", group = "Silly Servos")
public final class FixedSpeedTeleOp extends PollenTeleOp {
    private static final double CLOSE_DELAY_SECONDS = 5.0;
    private final ElapsedTime spinTimer = new ElapsedTime();
    private final ElapsedTime closeTimer = new ElapsedTime();

    @Override
    protected void showSetup() {
        telemetry.addLine("Face field-forward before Play. Aim manually on either alliance.");
        telemetry.addData("Fixed wheel RPM", "%.0f", ShooterConfig.MAX_WHEEL_RPM);
        telemetry.addData("Shoot", "Spin %.1f s, then allow %.1f s for the gate",
                ShooterConfig.FIXED_SPIN_UP_SECONDS, ShooterConfig.GATE_TRAVEL_SECONDS);
        telemetry.addData("Gate closes", "%.1f s after spin stops, including X", CLOSE_DELAY_SECONDS);
    }

    @Override
    protected Pose startingPose() {
        return Pose.zero();
    }

    @Override
    protected void updateRobot(Pose pose, Action action, double measuredRpm) {
        driveWithSticks(true);
        boolean wasSpinning = turret.getCommandedRpm() > 0;
        if (action.spinsFlywheel()) {
            if (!wasSpinning) {
                // A restart during the close delay must go through both waits again.
                turret.setGateOpen(false);
                spinTimer.reset();
            }
            turret.spin(ShooterConfig.MAX_WHEEL_RPM);
            if (action == Action.SHOOT) {
                if (spinTimer.seconds() >= ShooterConfig.FIXED_SPIN_UP_SECONDS) turret.setGateOpen(true);
                else telemetry.addLine("Spinning up");
            }
            return;
        }

        // Start the delay once, including when reverse interrupts a shot.
        if (wasSpinning) closeTimer.reset();
        turret.stopFlywheel();
        if (turret.isGateOpen()) {
            double remaining = CLOSE_DELAY_SECONDS - closeTimer.seconds();
            if (remaining <= 0) turret.setGateOpen(false);
            else telemetry.addData("Gate closes in (s)", "%.1f", remaining);
        }
    }
}
