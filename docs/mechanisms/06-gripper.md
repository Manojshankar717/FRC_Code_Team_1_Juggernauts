# 6. Gripper

## What it does on the field

Pulls coral in at the station, holds it while the arm moves, and releases it onto the reef branch. The key question a gripper's code must answer is **"do we have a game piece right now?"** Everything else (when to stop the rollers, when the driver can leave the station, what color the LEDs show) depends on that answer.

## How our code does it

Files: `subsystems/GripperSubsystem.java`, `commands/GripperCommand.java`, `commands/AutoLoadCoralCommand.java`, `commands/AutoScoreCoralLowCommand.java`

| Step | Code | What happens |
|---|---|---|
| Hardware | `TalonFX(25)` leader, `TalonFX(26)` follower (same direction) | Two motors drive the rollers. |
| Limit | 80 A stator current limit | Protects the motors and keeps from crushing the coral. |
| Control | `setGripperSpeed(±0.5)` duty cycle | Open-loop: no speed control. |
| Detection | Stop when stator current > 80 A | Meant to detect a stalled roller holding coral. |
| Auto | Run for 2 s, then stop | Time-based. |

**The bug:** the current can't exceed the 80 A limit that the motor controller enforces, so `current > 80` is almost never true. The detection doesn't work, and the rollers only stop when the trigger is released (CODE_REVIEW item 7).

## Why it works (and why current sensing is tricky)

**Why current rises when a game piece is held.** A motor's current is proportional to the torque it produces. Free-spinning rollers need little torque, so current is low. When the coral is pressed against a hard stop the rollers stall, torque rises to whatever the voltage can push, and current climbs, until the current limit caps it.

**So the threshold must sit below the limit,** in the gap between "spinning freely" and "stalled". Measure both: watch "Gripper Stator Current" on the dashboard while running empty, then while holding a coral.

**Current spikes on start-up.** A motor starting from rest draws a large burst of current for a moment. Without filtering, that spike looks like "holding coral" and stops the rollers immediately. A **Debouncer** requires the condition to stay true for, say, 0.1 s before believing it.

**Sensors are better than current.** A distance sensor (CTRE CANrange, LaserCAN) or a beam break sees the game piece directly. It works whether the rollers are moving or not, and it isn't fooled by friction or battery voltage.

## How elite teams do it

| Team | How they detect a game piece | Link |
|---|---|---|
| **6328** | Coral: a **LaserCAN distance sensor** (`CoralSensorIOLaserCan`). Algae: **current above 20 A with a Debouncer**, while the gripper current limit is 50 A. The threshold sits well below the limit. | [Dispenser.java](https://github.com/Mechanical-Advantage/RobotCode2025Public/blob/main/src/main/java/org/littletonrobotics/frc2025/subsystems/superstructure/dispenser/Dispenser.java) |
| **254** | Dedicated claw and indexer sensor IO layers (`ClawSensorIO`, `IndexerSensorIO`) plus a `CoralStateTracker` that follows the coral through the robot. | [superstructure/](https://github.com/Team254/FRC-2025-Public/tree/main/src/main/java/com/team254/frc2025/subsystems/superstructure) |
| **1678** | A `BeamBreakIO` interface with **CANrange**, digital-input and simulated implementations, so the sensor type can change without touching the logic. | [lib/io/](https://github.com/frc1678/C2025-Public/tree/main/src/main/java/frc/lib/io) |
| **2910** | **Four CANrange sensors** on the intake (back, front, front-left, front-right), so they know where the coral is, not just whether it's there. | [IntakeIOPhoenix6.java](https://github.com/FRCTeam2910/2025CompetitionRobot-Public/blob/main/src/main/java/org/frc2910/robot/subsystems/intake/IntakeIOPhoenix6.java) |

**What stands out:** all four teams use real sensors for coral. 6328 does use current, but only for algae, and with the threshold far below the limit plus a debouncer, which is exactly the fix our code needs.

## What to adopt (ranked)

| Idea | From | Value | Effort |
|---|---|---|---|
| Measure free vs holding current; set the threshold in between (below the 80 A limit) + `Debouncer(0.1 s)` | 6328 | High | Low (exercise 10) |
| Add a CANrange (or beam break) and a `hasCoral()` method | 1678, 2910, 6328 | High | Medium (hardware + wiring) |
| A sensor IO interface so sim and real robot share logic | 1678 | Medium | Medium |
| LEDs that show "have coral" to the driver | 6328 | Medium | Low |
| Auto intake that ends on `hasCoral()` instead of 2 s | everyone | Medium | Low once the sensor exists |

## Check yourself

1. Why can a current-based check never trigger if its threshold equals the current limit?
2. What does a Debouncer protect against when the rollers first start?
3. Name one advantage of a distance sensor over current sensing.
