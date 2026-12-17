package org.firstinspires.ftc.teamcode.subsystems;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.teamcode.config.HardwareNames;
import org.firstinspires.ftc.teamcode.config.RobotConstants;

/** One motor drives the intake and both transfer paths together. */
public final class IntakeTransfer {
    private final DcMotor intake;

    public IntakeTransfer(HardwareMap hardwareMap) {
        intake = hardwareMap.get(DcMotor.class, HardwareNames.INTAKE_MOTOR);

        intake.setDirection(RobotConstants.INTAKE_DIRECTION);
        intake.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        intake.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        stop();
    }

    public void forward() {
        intake.setPower(RobotConstants.INTAKE_POWER);
    }

    public void reverse() {
        intake.setPower(-RobotConstants.INTAKE_POWER);
    }

    public void stop() {
        intake.setPower(0);
    }
}
