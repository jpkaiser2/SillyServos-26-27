# Field coordinates and starting poses

## Configure a distance-mode start

1. Pick the pose where the robot will be **when TeleOp Play is pressed**. Measure the odometry reference point from the left wall for X and from the audience wall for Y. Use inches. Left/right start labels are from each alliance's view into the field.
2. Measure the chassis heading counterclockwise from +X. Facing right is 0°, up is 90°, left is 180° and down is 270°.
3. In [FieldConfig.java](../TeamCode/src/main/java/org/firstinspires/ftc/teamcode/config/FieldConfig.java), replace the three `UNMEASURED` entries on that `StartPosition` row with X, Y and heading in degrees. For example, a hypothetical robot at X = 12 inches, Y = 36 inches, facing +Y would use the following row.

```java
RED_RIGHT("Red Right", Alliance.RED, 12.0, 36.0, 90.0),
```

4. Rebuild and deploy. During INIT, use G1 D-pad left/right to select the matching row. Check the displayed X, Y, heading and hive before Play. Starts you do not use can stay unmeasured.

The chosen start selects the alliance. Both red starts aim at the same red hive and both blue starts aim at the same blue hive. The target stays fixed in field coordinates. The TeleOp sets the pose at Play and does not inherit the end of autonomous.

**Simple Pollen Auto** has separate `START` and `END` poses in [AutonomousConfig.java](../TeamCode/src/main/java/org/firstinspires/ftc/teamcode/config/AutonomousConfig.java). Both use the same field axes. Pedro's `Pose` constructor expects radians, so enter headings with `Math.toRadians(degrees)`. Fixed Speed uses a local origin and needs no field measurements.

## Nominal hive targets

| Alliance | X (in) | Y (in) | Height above tiles (in) |
| --- | ---: | ---: | ---: |
| Red | 58.00 | 54.9826 | 59.55 |
| Blue | 83.50 | 86.5174 | 59.55 |

The aim point is halfway between the top and bottom of the opening, on its width
centerline. These targets assume the initial orientation in Figure 10-2 (p. 81)
of `BIOBUZZ_Competition_Manual_TU07.pdf`. Red's upward-facing cell is toward
the audience (-Y), and blue's is away from the audience (+Y). The software
continues aiming at these same points after a hive tips.

## Field frame

The [Pedro BIOBUZZ diagram](https://pedropathing.com/docs/fieldcoordinates-light.png)
places the origin at bottom left, +X right and +Y away from the audience. Red is on the left and blue on the right.
The diagram labels the field as 141.5 inches square, with center `(70.75, 70.75)`.
`FIELD_SIZE_INCHES` and `FIELD_CENTER_INCHES` record that convention explicitly.

The [Pedro FTC conversion example](https://pedropathing.com/docs/pathing/reference/coordinates#converting-ftc-coordinates)
uses a nominal 72-inch center offset, and the manual describes the field as approximately
144 inches square (p. 62). For this project's BIOBUZZ diagram frame, convert centered FTC
coordinates using `pedroX = ftcY + 70.75`, `pedroY = 70.75 - ftcX`, and
`pedroHeading = ftcHeading - pi/2` in radians. The scale stays in inches.
Measure robot starts and autonomous destinations in this same frame. Coordinates
previously entered using a 72-inch center offset need 1.25 inches subtracted from both X
and Y. No conversion is applied to starts already entered in Pedro coordinates.

## Dimension derivation

The project uses dimensions from the BIOBUZZ TU07 manual, Figures 9-8 through 9-11, pp. 68–70.

| Dimension | Inches / degrees |
| --- | ---: |
| Red-to-blue hive center spacing | 25.5 in |
| Level hive outside span | 42.91 in |
| Pivot height | 43.95 in |
| Stable tilt | 30 degrees |
| Raised opening bottom / top height | 53.5 / 65.6 in |

The structure is centered on the field (Section 9.6). Each hive is therefore 12.75
inches to either side of field center. The aim height is `(53.5 + 65.6) / 2 = 59.55`.

To derive the horizontal distance `d` from the pivot to the raised opening center,
use the outer opening plane at half the level hive span, `r = 42.91 / 2`. Inverting
the 30-degree rotation gives the following offset.

```text
heightAbovePivot = 59.55 - 43.95 = 15.60
r = d*cos(30 degrees) + heightAbovePivot*sin(30 degrees)
d = (21.455 - 15.60*sin(30 degrees)) / cos(30 degrees)
  = 15.7674358516 inches

red  = (70.75 - 12.75, 70.75 - d, 59.55)
blue = (70.75 + 12.75, 70.75 + d, 59.55)
```

The 18.84-inch gap between cells does not measure the opening-center separation.
`FieldConfig` calculates the offset at full precision. Verify the opening centers
on the assembled field before calibrating the launcher. To override one target with
measurements, edit that alliance's `new Target(xInches, yInches, heightInches)`
in `FieldConfig.Alliance`. Measure height from the tiles.
