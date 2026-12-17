# Silly Servos FTC robot

The robot drives on four mecanum wheels, tracks its position with Pinpoint, and launches pollen through a fixed-angle flywheel. The **whole robot turns to aim**. A servo gates the launcher. One motor runs the intake and both transfer paths together.

## Choose a program

Select an OpMode in **Silly Servos** on the Driver Station. INIT configures the hardware. Play establishes the starting pose.

| Driver Station name | What it does | Before Play |
| --- | --- | --- |
| [Fixed Speed TeleOp](TeamCode/src/main/java/org/firstinspires/ftc/teamcode/opmodes/teleop/FixedSpeedTeleOp.java) | Manual aim at 3700 wheel RPM | Face the robot in the direction that should count as stick-forward. Works on either alliance. |
| [Distance-Based Turret TeleOp](TeamCode/src/main/java/org/firstinspires/ftc/teamcode/opmodes/teleop/DistanceBasedTurretTeleOp.java) | Computes RPM from the distance to the selected hive. Optional chassis aim. | Use G1 D-pad left/right to select the measured start. Match the displayed position and heading. |
| [Simple Pollen Auto](TeamCode/src/main/java/org/firstinspires/ftc/teamcode/opmodes/auto/SimplePollenAuto.java) | Shoots at the start, then drives to the end pose | Check the configured start, launcher aim, end pose and clear route. |

**Distance mode needs setup.** All four starts in [FieldConfig.java](TeamCode/src/main/java/org/firstinspires/ftc/teamcode/config/FieldConfig.java) are unmeasured. Fill in the one you will use, verify its hive, and [calibrate the launcher](docs/SHOOTERS.md). INIT reports a blocked setup if the selected start or target is missing. Play then stops the program. The other two modes use independent starting poses.

## Driver controls

G1 is the driver's gamepad. G2 is the operator's. Hold buttons for as long as you want the action.

| Control | Both TeleOps |
| --- | --- |
| G1 left stick | Drive and strafe |
| G1 right stick X | Turn |
| G2 LB alone | Collect immediately |
| G2 RB alone | Spin the flywheel without feeding |
| G2 RT or RB + LB | Spin up, open the gate when ready, then feed |
| G2 X | Override all G2 commands, stop the flywheel and reverse the intake |
| Release all G2 controls | Stop the flywheel and intake |
| Driver Station Stop | Stop all motors and close the gate immediately |

**Fixed Speed** uses field-centric driving relative to the heading at Play. Aim with the right stick. Spin-up takes 1.5 seconds from the start of spin. A shoot request then opens the gate and waits 1 second before feeding. The timer determines readiness even if measured RPM is low.

Once open, the gate stays open while spinning. It closes **5 seconds after the spin command ends**, including when X reverses. LB alone can collect during that delay. Restarting spin closes the gate and restarts both waits.

**Distance-Based Turret** uses the [field axes](docs/FIELD_COORDINATES.md) by default. Hold **G1 LB** to stop translation and turn toward the hive. If the shot is invalid, LB holds drive commands at zero. Release it to drive again. This mode resets to the selected start at Play, even after autonomous.

Stop moving and aim before shooting. Hold RB until the flywheel is at speed, then add LB or RT. RPM must stay within 5% or 75 RPM of the command, whichever is larger, for 0.5 seconds. The gate then needs 1 second to clear. Losing speed, releasing the shoot request, reversing or losing the shot closes the gate immediately. Aim and robot motion are up to the driver.

## Simple Pollen Auto

[AutonomousConfig.java](TeamCode/src/main/java/org/firstinspires/ftc/teamcode/config/AutonomousConfig.java) defines the route in Pedro inches and radians. The current start is **(56.7, 9.0) at 0°** and the end is **(58.05, 25.69) at 0°**. Both refer to the robot's odometry reference point. This routine uses the configured heading and fixed RPM with no hive selection or auto-aim.

**Verify the launch direction before running auto.** From this start the nominal red hive is at a bearing of about 88.4°. The configured 0° heading faces +X. If the launcher fires straight forward as the current geometry assumes, that heading will miss the red hive. Check the actual mounting angle and intended target before changing the route.

1. Hold the starting pose. Wait until position error is at most 1 inch, heading error at most 3°, speed at most 1 in/s and turn rate at most 5°/s.
2. Spin at 3700 RPM for 1.5 seconds with the gate closed. Open the gate and wait 1 second.
3. Feed for 5 seconds while holding the start. Stop the intake and flywheel and close the gate.
4. Drive straight to the end at a configured limit of 24 in/s, interpolating heading. Settle there using the same limits and stop.

Initial settling and the final drive each have a 12-second timeout. During shooting, position error above 2 inches or heading error above 6° aborts the routine. Invalid odometry or Driver Station Stop shuts down outputs. Feed duration is timed. There is no ball counter or measured-RPM interlock in auto.

## Build and run

1. Open the repository root in Android Studio, sync Gradle and select the `TeamCode` module. For a command-line build, run `./gradlew :TeamCode:assembleDebug` from the root with the Android SDK and a compatible JDK configured.
2. Match the Robot Controller configuration to [HardwareNames.java](TeamCode/src/main/java/org/firstinspires/ftc/teamcode/config/HardwareNames.java). Names are case-sensitive. Select the installed motor types and ports.
3. Install TeamCode on the Robot Controller. Rebuild and deploy again after editing Java settings.
4. Check [drive direction and odometry](docs/PEDRO_SETUP.md), then verify [encoder RPM and gate travel](docs/SHOOTERS.md). Start with Fixed Speed for manual driving. Confirm field measurements before relying on distance mode or autonomous.

| Hardware | Configuration names |
| --- | --- |
| Front and rear drive motors | `leftFront`, `rightFront`, `leftBack`, `rightBack` |
| goBILDA Pinpoint | `pinpoint` |
| Flywheel motor with encoder | `flywheelPollen` |
| Positional gate servo | `gatePollen` |
| Shared intake and transfer motor | `intake` |

## Working on the code

Start with the [contributor guide](docs/DEVELOPMENT.md) for the loop order, which file owns each setting, and how to add a control or a new mode. Team code lives in [TeamCode](TeamCode/src/main/java/org/firstinspires/ftc/teamcode). The FTC controller app and SDK examples live in `FtcRobotController`.
