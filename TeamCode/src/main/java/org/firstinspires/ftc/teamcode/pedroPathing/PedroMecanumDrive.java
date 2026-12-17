package org.firstinspires.ftc.teamcode.pedroPathing;

import com.pedropathing.follower.Follower;
import com.pedropathing.follower.ManualDrive;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.hardware.HardwareMap;

/** Manual Pedro drive. Forward, left and counterclockwise are positive. */
public final class PedroMecanumDrive {
    private final Follower follower;

    public PedroMecanumDrive(HardwareMap hardwareMap) {
        follower = Constants.createManual(hardwareMap);
    }

    public void start(Pose pose) {
        follower.setPose(pose);
        follower.manual(0, 0, 0);
    }

    public void setDrivePowers(double forward, double strafe, double turn, boolean fieldCentric) {
        if (fieldCentric) {
            follower.manual(ManualDrive.fieldCentric(forward, strafe, turn, follower.pose().heading()));
        } else {
            follower.manual(forward, strafe, turn);
        }
    }

    public Pose update() {
        follower.update();
        return follower.pose();
    }

    public void stop() {
        follower.stop();
        follower.drivetrain.stop();
    }
}
