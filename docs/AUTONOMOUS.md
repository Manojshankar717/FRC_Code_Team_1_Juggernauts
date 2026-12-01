# Autonomous routines

The robot's autonomous routines are built in **PathPlanner** and stored in `src/main/deploy/pathplanner/`. They are copied to the roboRIO on every deploy and listed in the "Auto Mode" chooser on the dashboard.

## How it works

1. **Paths** (`paths/*.path`) describe where the robot drives: waypoints, speed limits and the final heading.
2. **Autos** (`autos/*.auto`) chain paths and **named commands** into a routine.
3. **Named commands** are registered in `RobotContainer` with `NamedCommands.registerCommand("Name", command)`. The name in the `.auto` file must match exactly.
4. `CommandSwerveDrivetrain` configures PathPlanner's `AutoBuilder` and flips paths for the red alliance automatically, so one path works from both sides of the field.

Robot settings PathPlanner uses (`settings.json`): 0.762 m × 0.762 m frame, 68 kg, holonomic (swerve), default limits 3.0 m/s and 3.0 m/s².

## Paths

| Path | From (x, y) | To (x, y) | Max speed | What it does |
|---|---|---|---|---|
| `BluePath` | (6.5, 4.0) | (5.5, 4.0) | 3.0 m/s | Drives 1 m straight in −x, toward the blue reef |
| `RedPath` | (5.5, 4.0) | (6.5, 4.0) | 1.0 m/s | Drives 1 m straight back in +x, slowly |

Both end with the robot at 0° heading. Coordinates are in meters, in PathPlanner's blue-origin field frame.

## Autos

| Auto | Steps | Notes |
|---|---|---|
| `Blue1` | BluePath | Leave the starting line (mobility points) |
| `Blue2` | BluePath → `AutoScoreCoralLowCommand` | Drive up and release a coral (gripper out for 2 s) |
| `Blue3` | BluePath → `AutoScoreLevel3` → RedPath | **Does not score:** `AutoScoreLevel3` is not registered (see below) |
| `Red1` | RedPath | Slow 1 m drive |

Registered named commands (in `RobotContainer`): `AutoScoreCoralLowCommand`, `AutoLoadCoral`, `AutoAimReefLeft`.

## Known issues

- **`Blue3` skips its scoring step.** The `AutoScoreLevel3` registration is commented out in `RobotContainer`, and PathPlanner treats an unregistered name as "do nothing". The robot drives forward, waits for nothing, and drives back. Either register the command again or remove it from the auto.
- **`Tests.path` is in the wrong folder.** It sits in `pathplanner/` instead of `pathplanner/paths/` and uses an older file format, so PathPlanner ignores it. Delete it or re-create it in the PathPlanner app.
- **`AutoAimReefLeft` may never finish** (minimum strafe speed). If you add it to an auto, add a timeout. See `CODE_REVIEW.md`, item 8.

## Making a new auto

1. Open the project folder in the PathPlanner app (it reads `src/main/deploy/pathplanner/` directly).
2. Draw the path, set the speed limits, and name it clearly, for example `Center-to-ReefG`.
3. Create an auto, add the path, and add named commands where the robot should act.
4. If you need a new action, register it in `RobotContainer` **before** using its name in the app.
5. Deploy, select the auto on the dashboard, and test it on the practice field at reduced speed first.

## Checklist before every match

- [ ] The right auto is selected in "Auto Mode", and it matches the starting position.
- [ ] The robot is placed exactly where the path starts (position and heading).
- [ ] The alliance color is correct in the Driver Station (paths flip based on it).
