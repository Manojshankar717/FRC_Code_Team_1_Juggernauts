# 9. Scoring sequence

## What it does on the field

With the arm at a reef level, the operator presses the D-pad and the robot places the coral on the branch: tilt, release, back off. It's a short sequence, but it decides whether a cycle earns points.

## How our code does it

File: `commands/Score.java`, a `SequentialCommandGroup` built in its constructor from the requested level.

| Level | Steps (in order) |
|---|---|
| L1 | Gripper 0.3 → wait 0.2 s → gripper off |
| L2 | Shoulder to SCOREL2 (0.30) → wait 0.3 s → gripper 0.3 → wait 0.1 s → gripper off → elevator to SCOREL2 (−8) |
| L3 | Same as L2 with the L3 values (elevator −12) |
| L4 | Shoulder to SCOREL4 (0.30) → wait 0.5 s → elevator to SCOREL4 (−41) |

**The pattern: tilt, release, drop.** For L4 the coral isn't ejected by the rollers. Lowering the elevator sets it onto the branch.

**What's good:** readable, one class, easy to change per level.
**What's fragile:**
- **Timed, not sensed.** "Wait 0.3 s" assumes the shoulder always arrives in 0.3 s. A low battery or a worn gearbox makes it slower, and the release happens before the arm is in place.
- **Assumes the arm is already at the level.** Pressing "score L4" while the arm is at L2 still runs the L4 sequence.
- **Release direction.** It releases with +0.3, the same sign used for intake (+0.5). Confirm whether that's intended (CODE_REVIEW item 12).

## Why it works

A `SequentialCommandGroup` runs each command until it finishes, then starts the next. `InstantCommand`s finish immediately and `WaitCommand`s finish after their time, so the whole sequence is an open-loop timeline. Making it **closed-loop** means replacing each wait with a condition, for example `Commands.waitUntil(shoulder::atSetpoint)` or `waitUntil(() -> !gripper.hasCoral())`.

## How elite teams do it

| Team | Approach | Link |
|---|---|---|
| **6328** | Scoring is part of the superstructure graph: each level has its own **eject state** (`L4_CORAL_EJECT` and so on), reached only from that level's pose, so the robot can't eject at the wrong height. | [SuperstructureState.java](https://github.com/Mechanical-Advantage/RobotCode2025Public/blob/main/src/main/java/org/littletonrobotics/frc2025/subsystems/superstructure/SuperstructureState.java) |
| **254** | Command factories (`ElevatorFactory`, `SuperstructureFactory`, `ClawFactory`) with **blocking** moves that wait for a tolerance, and a `CoralStateTracker` that knows where the coral is. | [factories/](https://github.com/Team254/FRC-2025-Public/tree/main/src/main/java/com/team254/frc2025/factories) |
| **1678** | `MotionPlanner` wait-until conditions plus beam-break sensors, so steps start when the robot is ready, not after a fixed time. | [MotionPlanner.java](https://github.com/frc1678/C2025-Public/blob/main/src/main/java/frc/robot/subsystems/superstructure/MotionPlanner.java) |
| **2910** | Scoring states inside the wanted/current superstructure, using intake sensor data. | [Superstructure.java](https://github.com/FRCTeam2910/2025CompetitionRobot-Public/blob/main/src/main/java/org/frc2910/robot/subsystems/Superstructure.java) |

**What stands out:** elite sequences are gated on **position** (at setpoint) and **game-piece state** (sensor), never on time alone. 254's naming makes this explicit: `moveToScoringHeightBlocking` waits until the elevator is within tolerance.

## What to adopt (ranked)

| Idea | From | Value | Effort |
|---|---|---|---|
| Replace each `WaitCommand` after a move with `waitUntil(subsystem::atSetpoint)` plus a timeout | 254, 1678 | High | Low |
| Refuse to score unless the arm is at that level (check `robotHandler.getState()`, once item 11 is fixed) | 6328 | High | Low |
| End the release on `!hasCoral()` (after adding a sensor, guide 6) | 254, 1678 | Medium | Low once the sensor exists |
| Factory methods (`ScoreCommands.l4()`) instead of a switch in a constructor | 254 | Low–medium (readability) | Low |

## Check yourself

1. What happens to the L2 sequence if the shoulder takes 0.5 s instead of 0.3 s to tilt?
2. Why does L4 lower the elevator instead of running the rollers?
3. Why add a timeout to a `waitUntil`?
