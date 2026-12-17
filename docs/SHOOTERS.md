# Set up the pollen launcher

The [driver guide](../README.md#driver-controls) covers buttons and timing. All three programs use [Turret.java](../TeamCode/src/main/java/org/firstinspires/ftc/teamcode/subsystems/Turret.java) for the motor and blocking gate. Only Distance-Based Turret TeleOp uses [ShooterMath.java](../TeamCode/src/main/java/org/firstinspires/ftc/teamcode/subsystems/ShooterMath.java) to choose RPM.

## Start with the hardware

Edit [ShooterConfig.java](../TeamCode/src/main/java/org/firstinspires/ftc/teamcode/config/ShooterConfig.java), rebuild and redeploy. Settings come from source. The robot does not load a saved calibration profile.

| Setting | Current value | How to verify |
| --- | --- | --- |
| `MOTOR_DIRECTION` | `REVERSE` | A positive speed should launch toward the target. |
| `TICKS_PER_MOTOR_REV` | 28 | Use the encoder count for one motor output shaft turn, including the internal gearbox. |
| `WHEEL_REVS_PER_MOTOR_REV` | 1 | Count wheel turns per motor output turn. Two wheel turns for one output turn means 2. |
| `MAX_WHEEL_RPM` | 3700 | Confirm measured wheel RPM can reach and hold the command. This is also the fixed speed in TeleOp and auto. |
| `GATE_CLOSED_POSITION` / `GATE_OPEN_POSITION` | 0.0 / 1.0 | Verify closed blocks pollen and open clears the path without binding. |
| `GATE_TRAVEL_SECONDS` | 1.0 | Allow the gate to clear before feeding. All three modes use this delay. |
| `FIXED_SPIN_UP_SECONDS` | 1.5 | Check the time to reach speed in Fixed Speed and auto. |

With the launcher empty, check that INIT closes the gate. In Fixed Speed, hold G2 RB and compare commanded and measured RPM. Add G2 LB to check gate travel and feed direction. Press Stop and verify the gate closes. The flywheel is set to coast when power ends.

The motor controller takes encoder ticks per second. With the current settings, 3700 wheel RPM commands about 1727 ticks/s. If the displayed RPM looks correct but actual wheel speed is wrong, check the gearing and encoder count. The same conversion is used in both directions.

```text
ticksPerSecond = wheelRPM × ticksPerMotorRev / (60 × wheelRevsPerMotorRev)
```

## Measure the distance-mode geometry

The current values are **starting estimates**. Measure with the launcher at its fixed physical angle. The chassis turns to aim horizontally. There is no angle servo.

| Setting | Current value | Measurement |
| --- | --- | --- |
| `LAUNCH_HEIGHT_METERS` | 0.400 m | Floor to the ball center at release |
| `WHEEL_DIAMETER_METERS` | 0.096 m | Effective diameter at the contact surface |
| `LAUNCH_ANGLE_RADIANS` | 70° converted with `Math.toRadians` | Initial ball direction above horizontal |
| `FORWARD_OFFSET_METERS` / `LEFT_OFFSET_METERS` | 0 / 0 m | From the odometry reference to the exit. Forward and left are positive. |
| `HEADING_OFFSET_RADIANS` | 0 rad | Counterclockwise angle from robot forward to the firing direction |
| `RPM_CORRECTION` | 1.0 | Empirical wheel speed multiplier for pollen |

1. Verify [Pinpoint](PEDRO_SETUP.md) and the [selected start and hive](FIELD_COORDINATES.md). Measure the horizontal exit-to-hive distance at a stationary shooting position. Compare it with the Driver Station reading before adjusting speed.
2. Aim manually. Check that the indicated heading error approaches zero when the launcher points at the hive. A consistent angular error suggests a mounting or starting heading issue.
3. Record calculated RPM, measured RPM and shot outcome from the same stationary pose. If measured RPM fails to track the command, address motor configuration, gearing or encoder feedback first.
4. With repeatable RPM, adjust `RPM_CORRECTION` in small steps and redeploy. For a known successful wheel speed at that pose, use `newCorrection = oldCorrection × successfulMeasuredRPM / oldCalculatedRPM`. Verify at several distances. A correction that only works at one distance can indicate a geometry error.

## How the calculation works

The solver rotates the forward and left offsets by the robot heading, then measures horizontal distance `d` from the exit to the hive. It converts field inches to meters. The height difference `h` is hive height above the floor minus launch height. With fixed launch angle `θ`, the ball drops below its initial line of travel under gravity.

```text
drop       = d × tan(θ) − h
flightTime = sqrt(2 × drop / 9.81)
ballSpeed  = d / (cos(θ) × flightTime)
wheelRPM   = 60 × RPM_CORRECTION × ballSpeed / (π × WHEEL_DIAMETER_METERS)
```

For example, with the estimates above, a hive height of 59.55 inches and a horizontal distance of 75 inches give approximately **1210 wheel RPM**. This is a model prediction. Drag, slip and robot motion are outside the model. For an elevated target, the required RPM can also rise sharply as the robot gets very close.

## Troubleshooting

| Symptom | What to check |
| --- | --- |
| INIT shows BLOCKED | Enter the selected start and check its target in `FieldConfig`. Match the displayed pose at Play. |
| No valid shot | Check launch angle, height and distance. Zero distance, nonpositive drop or required RPM above the limit prevents shooting. Move to a reachable position. LB alone still collects. |
| Waiting for RPM | Check encoder readings against commanded RPM. A deviation beyond the larger of 75 RPM or 5% restarts the 0.5-second wait. |
| Gate opens but feed pauses | The 1-second gate timer restarts after a loss of RPM readiness. Keep the shoot command held and check speed under load. |
| RPM changes when turning in place | A nonzero exit offset moves the launch point as the chassis rotates. Large unexpected changes can also indicate incorrect pod offsets. |
