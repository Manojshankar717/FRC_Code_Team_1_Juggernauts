# 8. Vision alignment

## What it does on the field

When the driver holds X or B at the reef, the robot slides sideways until the gripper lines up with the left or right branch. Good alignment is the difference between scoring every cycle and missing by two inches.

## How our code does it

Files: `subsystems/VisionSubsystem.java`, `commands/AimAtTagCommandLeft.java`, `AimAtTagCommandRight.java`, `AutoAimReefLeft.java`

1. **See the tag.** PhotonVision on the "FrontCenter" camera reports the best visible AprilTag. `periodic()` stores it.
2. **Measure the error.** `getYaw()` is the tag's left/right angle in the image, in degrees.
3. **Compute a speed.** `strafePID.calculate(yaw, offset)` with kP 0.05, plus a feedforward term, plus a **minimum speed of 0.1**.
4. **Drive.** `swerve.drive(0, strafeSpeed, 0)`: sideways only, robot-centric.
5. **Stop** when the button is released or the tag is lost.

This is **"servo to the image"**: the robot reacts to where the tag appears in the camera, with no idea where it is on the field.

## Why it works, and where it runs out

**Yaw is an angle, not a distance.** At 1 m from the tag, 1° of yaw is about 1.7 cm sideways; at 2 m it's about 3.5 cm. The same yaw error means different distances depending on how far away the robot is, so a single kP is too strong up close or too weak far away.

**Only one axis is controlled.** The robot strafes, but the driver still controls distance and rotation. If the robot is rotated 5°, centering the tag in the image doesn't center the gripper on the branch.

**The minimum speed means it never settles.** A floor of 0.1 overcomes friction, but it also means the command keeps nudging back and forth and never reports done (CODE_REVIEW item 8).

**The better model: pose-based alignment.** Instead of steering by the image, use the tags to estimate the robot's **field position (pose)**, fuse that with wheel odometry, and drive to a known target pose: x, y and heading of the scoring spot, which you can compute from the field layout. Every axis is controlled, the units are meters, and the robot can start aligning before it even sees the tag.

## How elite teams do it

| Team | Approach | Link |
|---|---|---|
| **254** | **Drive to a pose.** `AutoAlignToPoseCommand` uses a `ProfiledPIDController` on distance to the target pose and another on heading. It finishes when both are within tolerance: **4 cm and 2°**. Vision provides the pose (MegaTag estimates), and there is also a pathfinding-based align. | [AutoAlignToPoseCommand.java](https://github.com/Team254/FRC-2025-Public/blob/main/src/main/java/com/team254/frc2025/commands/AutoAlignToPoseCommand.java) |
| **6328** | **Careful pose estimation.** For each tag observation: reject ambiguous single-tag solutions, reject poses outside the field, and weight measurements by a standard deviation that **grows with distance^1.2 and shrinks with the number of tags squared**. Close, multi-tag measurements are trusted most. | [Vision.java](https://github.com/Mechanical-Advantage/RobotCode2025Public/blob/main/src/main/java/org/littletonrobotics/frc2025/subsystems/vision/Vision.java) |
| **1678** | PID-to-pose commands, including a tag-relative version (`FollowSyncedTagPIDToPose`) and a detection-based one, in a shared library. | [lib/drive/](https://github.com/frc1678/C2025-Public/tree/main/src/main/java/frc/lib/drive) |
| **2910** | Limelight behind a `VisionIO` interface, with **unit tests** for the Limelight IO. | [vision/](https://github.com/FRCTeam2910/2025CompetitionRobot-Public/tree/main/src/main/java/org/frc2910/robot/subsystems/vision) · [test](https://github.com/FRCTeam2910/2025CompetitionRobot-Public/tree/main/src/test/java/org/frc2910/robot/subsystems/vision) |

**What stands out:** every elite team aligns to a **field pose**, not to a yaw angle in the image. That is the single biggest gap between our vision code and theirs.

## A path from where we are

1. **Clean up the current command** (low effort): rename `offsetMeters` to degrees, remove the prints, finish on `atSetpoint()` (CODE_REVIEW items 8–10).
2. **Add pose estimation** (medium): PhotonVision's `PhotonPoseEstimator` turns tag sightings into a `Pose2d`, and CTRE's drivetrain has `addVisionMeasurement(pose, timestamp, stdDevs)`. Use 6328's idea of trusting near, multi-tag measurements more.
3. **Drive to a pose** (medium): compute the left and right branch poses from the AprilTag field layout, then use two `ProfiledPIDController`s (distance, heading) as 254 does, with clear tolerances.

## Check yourself

1. At 2 m from the tag, roughly how far sideways is a 2° yaw error?
2. Why does yaw-only alignment fail when the robot is rotated relative to the reef?
3. Why should a measurement from two tags at 1 m be trusted more than one tag at 4 m?
