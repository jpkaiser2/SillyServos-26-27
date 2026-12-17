package org.firstinspires.ftc.teamcode.subsystems;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.config.HardwareNames;

import static org.firstinspires.ftc.teamcode.config.ShooterConfig.*;

/** Owns the pollen flywheel and blocking gate. The chassis provides horizontal aim. */
public final class Turret {
    private static final double TICKS_PER_SECOND_PER_RPM =
            TICKS_PER_MOTOR_REV / WHEEL_REVS_PER_MOTOR_REV / 60.0;

    private final DcMotorEx flywheel;
    private final Servo gate;
    private final ElapsedTime gateTimer = new ElapsedTime();
    private double commandedRpm;
    private boolean gateOpen;

    public Turret(HardwareMap hardwareMap) {
        if (!positive(MAX_WHEEL_RPM) || !positive(TICKS_PER_MOTOR_REV)
                || !positive(WHEEL_REVS_PER_MOTOR_REV) || !positive(MAX_WHEEL_RPM * TICKS_PER_SECOND_PER_RPM)) {
            throw new IllegalArgumentException("Check flywheel RPM, gearing and encoder resolution in ShooterConfig.");
        }
        if (!Double.isFinite(GATE_TRAVEL_SECONDS) || GATE_TRAVEL_SECONDS < 0
                || !Double.isFinite(FIXED_SPIN_UP_SECONDS) || FIXED_SPIN_UP_SECONDS < 0) {
            throw new IllegalArgumentException("Gate travel and spin-up times must be finite and nonnegative.");
        }
        if (!validPosition(GATE_CLOSED_POSITION) || !validPosition(GATE_OPEN_POSITION)) {
            throw new IllegalArgumentException("Gate positions must be between 0 and 1.");
        }

        flywheel = hardwareMap.get(DcMotorEx.class, HardwareNames.POLLEN_FLYWHEEL);
        flywheel.setPower(0);
        flywheel.setDirection(MOTOR_DIRECTION);
        flywheel.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
        flywheel.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        gate = hardwareMap.get(Servo.class, HardwareNames.POLLEN_GATE);
        stop();
    }

    /** Only positive, achievable wheel speeds are accepted. Use stop() to shut down. */
    public void spin(double wheelRpm) {
        if (!positive(wheelRpm) || wheelRpm > MAX_WHEEL_RPM) {
            stop();
            throw new IllegalArgumentException("Invalid pollen wheel RPM " + wheelRpm);
        }
        commandedRpm = wheelRpm;
        flywheel.setVelocity(wheelRpm * TICKS_PER_SECOND_PER_RPM);
    }

    public double getCommandedRpm() {
        return commandedRpm;
    }

    public double getMeasuredRpm() {
        return flywheel.getVelocity() / TICKS_PER_SECOND_PER_RPM;
    }

    public void setGateOpen(boolean open) {
        boolean canOpen = open && commandedRpm > 0;
        gate.setPosition(canOpen ? GATE_OPEN_POSITION : GATE_CLOSED_POSITION);
        if (canOpen && !gateOpen) gateTimer.reset();
        gateOpen = canOpen;
    }

    public boolean isGateOpen() {
        return gateOpen;
    }

    /** Gate travel is timed. The servo has no position feedback. */
    public boolean canFeed() {
        return commandedRpm > 0 && gateOpen && gateTimer.seconds() >= GATE_TRAVEL_SECONDS;
    }

    /** Fixed Speed TeleOp deliberately leaves an open gate in place during its close delay. */
    public void stopFlywheel() {
        commandedRpm = 0;
        flywheel.setVelocity(0);
        flywheel.setPower(0);
    }

    public void stop() {
        setGateOpen(false);
        stopFlywheel();
    }

    private static boolean positive(double value) {
        return Double.isFinite(value) && value > 0;
    }

    private static boolean validPosition(double position) {
        return position >= 0 && position <= 1;
    }
}
