# Pedro drive and odometry

All three programs use [Constants.java](../TeamCode/src/main/java/org/firstinspires/ftc/teamcode/pedroPathing/Constants.java) for motor directions and Pinpoint calibration. The repository includes values for the team's robot. Verify them after hardware changes. The names come from [HardwareNames.java](../TeamCode/src/main/java/org/firstinspires/ftc/teamcode/config/HardwareNames.java).

| Section in Constants | What it sets | Where it matters |
| --- | --- | --- |
| `drivetrainConfig` | Motor assignments, directions and manual brake mode | All driving |
| `localizerConfig` | Pinpoint device, pod type, directions, offsets and units | Heading and position in all programs |
| `foresightConfig` | Path following and position holding | Simple Pollen Auto |

[PedroMecanumDrive.java](../TeamCode/src/main/java/org/firstinspires/ftc/teamcode/pedroPathing/PedroMecanumDrive.java) wraps the manual follower. Forward, left and counterclockwise commands are positive. Fixed Speed sets a local zero pose at Play. Distance mode uses the selected field pose, so stick-forward corresponds to field +X when field-centric driving is enabled. Auto uses its own start from `AutonomousConfig`.

## Check the current calibration

1. Verify the four drive motor names and `pinpoint` on the Robot Controller. Keep the robot still while Pinpoint initializes.
2. In Fixed Speed, use small stick inputs to check forward, strafe and turn. Rotate the robot and confirm stick-forward stays aligned with the original direction.
3. In Distance mode, select a [measured start](FIELD_COORDINATES.md). Without spinning the launcher, compare pose telemetry with a measured translation. At heading 0°, moving forward increases X and moving left increases Y. Turning counterclockwise increases heading, allowing for angle wrap.
4. Rotate in place about the odometry reference. If X/Y drift substantially, verify pod offsets, directions and units before calibrating shots.

## Retune after hardware changes

[Tuning.java](../TeamCode/src/main/java/org/firstinspires/ftc/teamcode/pedroPathing/Tuning.java) registers three AutoTune procedures. The [procedure notes](../TeamCode/src/main/java/org/firstinspires/ftc/teamcode/pedroPathing/procedures/README.md) record their upstream source and local modifications.

1. Deploy the app, join the robot's Wi-Fi and open the [AutoTune interface](http://192.168.43.1:10158) on a standard Control Hub network. Follow the browser and Driver Station prompts.
2. Run **Mecanum Tuner**. Each motor spins separately. Confirm both its location and direction. Transfer the directions to `drivetrainConfig`. Keep the `HardwareNames` references and `manualBrakeMode` setting when applying generated code.
3. Run **Pinpoint Tuner**. Follow the push and rotation prompts. Apply the measured pod type, directions, offsets and any custom scalar to `localizerConfig`. Keep the name reference, global distance and offset units in inches. Rebuild, deploy and repeat the drive checks.
4. For autonomous, provide room for the robot to accelerate, coast, turn and brake. Run **Foresight Tuner** after applying the first two calibrations. Its deceleration test speed must be below both measured maximum speeds. Apply the generated `foresightConfig`, rebuild and deploy.

Stop ends manual observations when prompted. During a Foresight measurement, Stop cancels the run. These procedures configure driving. Measure the field start and [launcher geometry](SHOOTERS.md) separately.

The project pins Pedro RevHub 3.0.2, AutoTune 1.0.3 and Ivy 1.1.1 in [build.dependencies.gradle](../build.dependencies.gradle). Pedro's [Mecanum](https://pedropathing.com/docs/pathing/tuning/drivetrain/mecanum), [Pinpoint](https://pedropathing.com/docs/pathing/tuning/localization/pinpoint) and [Foresight](https://pedropathing.com/docs/pathing/tuning/foresight) guides cover the physical procedures.
