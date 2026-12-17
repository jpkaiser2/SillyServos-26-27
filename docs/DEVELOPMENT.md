# Working on Silly Servos

Open [the team Java package](../TeamCode/src/main/java/org/firstinspires/ftc/teamcode) in Android Studio. The fastest way to learn the program is to follow a single button press through [PollenTeleOp](../TeamCode/src/main/java/org/firstinspires/ftc/teamcode/opmodes/teleop/PollenTeleOp.java) and [FixedSpeedTeleOp](../TeamCode/src/main/java/org/firstinspires/ftc/teamcode/opmodes/teleop/FixedSpeedTeleOp.java).

## Follow a shot

1. **INIT** creates one `Turret`, one `IntakeTransfer` and one `PedroMecanumDrive`. The turret closes the gate, and the intake stops. `init_loop()` refreshes setup information until Play. Distance mode also handles start selection here.
2. **Play** calls `startingPose()`. Fixed Speed supplies a local zero. Distance mode supplies a measured pose or returns `null` to block the start. The common loop stops on a missing or nonfinite pose.
3. **Each loop** updates Pedro, reads the pose, translates G2 into one `Action` and reads the flywheel encoder. X wins over every other command. RT and RB + LB both request `SHOOT`.
4. **The selected mode** runs `updateRobot`. It sets drive commands, decides how fast to spin and commands the gate. Fixed Speed checks elapsed time. [DistanceBasedTurretTeleOp](../TeamCode/src/main/java/org/firstinspires/ftc/teamcode/opmodes/teleop/DistanceBasedTurretTeleOp.java) uses [ShooterMath.solve](../TeamCode/src/main/java/org/firstinspires/ftc/teamcode/subsystems/ShooterMath.java) and checks measured RPM. An unreachable shot returns `null` and stops the turret.
5. **The common loop** feeds only while `SHOOT` is held and `Turret.canFeed()` confirms a positive command and enough elapsed gate travel time. `COLLECT` runs the same motor independently. The loop then publishes telemetry.
6. **Stop** shuts down the intake, flywheel and drive and closes the gate. `stopFlywheel()` alone leaves the gate where it is for the fixed-speed delay. Use `stop()` for a full shutdown.

## Find the right file

| Change | Edit |
| --- | --- |
| Device names or ports | [HardwareNames](../TeamCode/src/main/java/org/firstinspires/ftc/teamcode/config/HardwareNames.java) for names. Set ports in the Robot Controller configuration. |
| Drive limits, intake direction and power, distance-mode field-centric setting or aim gain | [RobotConstants](../TeamCode/src/main/java/org/firstinspires/ftc/teamcode/config/RobotConstants.java) |
| Wheel directions, Pinpoint calibration or path follower | [Pedro Constants](../TeamCode/src/main/java/org/firstinspires/ftc/teamcode/pedroPathing/Constants.java) and [Pedro setup](PEDRO_SETUP.md) |
| Start selector entries and alliance hive coordinates | [FieldConfig](../TeamCode/src/main/java/org/firstinspires/ftc/teamcode/config/FieldConfig.java) and [field measurement guide](FIELD_COORDINATES.md) |
| Encoder, RPM limit, gate, spin-up time or launcher geometry | [ShooterConfig](../TeamCode/src/main/java/org/firstinspires/ftc/teamcode/config/ShooterConfig.java) and [shooter guide](SHOOTERS.md) |
| Motor velocity and gate commands | [Turret](../TeamCode/src/main/java/org/firstinspires/ftc/teamcode/subsystems/Turret.java) |
| Shared intake and transfer motor | [IntakeTransfer](../TeamCode/src/main/java/org/firstinspires/ftc/teamcode/subsystems/IntakeTransfer.java) |
| Fixed gate-close delay or distance RPM tolerance | Constants at the top of the corresponding TeleOp |
| Autonomous start, end, feed duration, speed and tolerances | [AutonomousConfig](../TeamCode/src/main/java/org/firstinspires/ftc/teamcode/config/AutonomousConfig.java) |
| Autonomous sequence or abort conditions | [SimplePollenAuto](../TeamCode/src/main/java/org/firstinspires/ftc/teamcode/opmodes/auto/SimplePollenAuto.java) |

## Extend the robot

**Change a button.** For example, to add another shoot button to both modes, edit the `SHOOT` condition in `Action.from` below the X override. The existing spin-up and feed checks will apply. Update `showControls()` and the [driver table](../README.md#driver-controls). Mode-specific G1 actions belong in that mode's `updateRobot`.

**Add a TeleOp with the same hardware.** Create a public class in `opmodes/teleop` that extends `PollenTeleOp`. Give it a unique `@TeleOp` name in the `Silly Servos` group. Implement `showSetup()`, `startingPose()` and `updateRobot(...)`. A mode that needs a pre-Play selector can override `init_loop()` and call `super.init_loop()` after processing input. Use elapsed time for waits so the loop can still drive, reverse and stop.

**Change auto.** For a different straight route, edit `START` and `END`. To change the sequence, read `buildRoutine()` from top to bottom. Ivy runs commands in order while `runOpMode()` updates Pedro and checks `runningProblem()`. When adding a drive leg, change `targetPose` and reset `motionTimer` as the leg begins. Keep scheduler cancellation and hardware shutdown in `finally`.

**Add a mechanism.** Give it a name in `HardwareNames` and one class in `subsystems` that owns hardware setup, commands and shutdown. Initialize it in the modes that use it and call its shutdown method on Stop. Keep field geometry in inches, Pedro headings in radians and projectile calculations in meters.

## Verify a change

Run `./gradlew :TeamCode:assembleDebug` from the repository root. After deploying, check the affected mode's INIT display and controls. For shooter changes, start empty and verify spin alone, collect alone, combined shoot, reverse and Stop. Check both TeleOps when changing shared hardware. For route changes, compare the displayed coordinates with the field and verify the starting aim before running auto.

The SDK app, examples and utilities live under `FtcRobotController`. The [Pedro procedures](../TeamCode/src/main/java/org/firstinspires/ftc/teamcode/pedroPathing/procedures/README.md) are imported tuning code with local fixes. Normal calibration changes go in `pedroPathing/Constants.java`. Gradle generates files under `build/` and `.gradle/`.
