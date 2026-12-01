# 7. Climber

## What it does on the field

In the last seconds of the match, the robot latches onto the cage and lifts itself off the floor for endgame points. It is the highest-load mechanism on the robot (it lifts the whole robot, about 68 kg in our PathPlanner settings) and it runs when the drive team is most rushed.

## How our code does it

Files: `subsystems/ClimbSubsystem.java`, `commands/ClimbStickCommand.java`

| Step | Code | What happens |
|---|---|---|
| Hardware | `TalonFX(35)` on `ChassisCAN` | One motor. |
| Neutral mode | Brake (set once, never overwritten) | Holds the robot up after the climb. |
| Control | `DutyCycleOut` from the operator's right stick | Fully manual, −1 to 1. |
| Start | Click the right stick → `ClimbStickCommand` | Runs for the rest of the match. |
| Limits | None in code (no current limit, no travel limit) | The operator must stop at the end of travel. |

## Why it works

**Load.** Lifting a 68 kg robot takes about 670 N. On a spool or arm that is a lot of torque, and the gearing must provide it. At the end of travel the mechanism hits a hard stop, and with no limit in code the motor keeps pushing at whatever the stick commands. That can bend the climber, strip a gear or trip a breaker.

**Brake mode is the hold.** After the match ends the robot is disabled: no motor output. A brake-mode motor shorts its windings, which resists rotation. Combined with a high gear ratio (and ideally a ratchet), that keeps the robot hanging. Our climber sets Brake once and nothing overwrites it, so this works, unlike the elevator and shoulder (CODE_REVIEW item 2).

**Manual vs automatic.** Manual control is simple and flexible, but it depends on the operator under pressure. An automatic sequence (deploy, then climb until a position, then hold) is repeatable.

## How elite teams do it

| Team | Approach | Link |
|---|---|---|
| **6328** | An **automated sequence** with tunable values: deploy at −8 V to a deploy angle (−77°), then climb with a **current-controlled pull (100 A, ramped at 120 A/s)** until a **stop angle (35°)**, plus a gripping roller. Everything is tunable live (`LoggedTunableNumber`). | [Climber.java](https://github.com/Mechanical-Advantage/RobotCode2025Public/blob/main/src/main/java/org/littletonrobotics/frc2025/subsystems/climber/Climber.java) |
| **254** | Split into a **climber pivot** and a **climber roller** subsystem, with a sensor IO (`ClimberSensorIO`) and simulation. | [climber/](https://github.com/Team254/FRC-2025-Public/tree/main/src/main/java/com/team254/frc2025/subsystems/climber) |
| **1678** | A `Climber` and separate `ClimberRollers`, each with its own constants file. | [climber/](https://github.com/frc1678/C2025-Public/tree/main/src/main/java/frc/robot/subsystems/climber) |
| **2910** | `ClimberSubsystem` over a `ClimberIO` interface with a Phoenix 6 implementation. | [climber/](https://github.com/FRCTeam2910/2025CompetitionRobot-Public/tree/main/src/main/java/org/frc2910/robot/subsystems/climber) |

**What stands out:** 6328 doesn't let the operator drive the climber to the end of travel. The code knows the start angle, the pulling force and the stop angle. Their climber is **force-controlled** (current) while pulling, which keeps the load consistent whatever the battery voltage.

## What to adopt (ranked)

| Idea | From | Value | Effort |
|---|---|---|---|
| Stator current limit + forward and reverse soft limits | (safety, all teams) | Very high | Low |
| A "climb" button: run to a stop position automatically, keep the stick as an override | 6328 | High | Medium |
| Only allow climbing in the last 30 s (`DriverStation.getMatchTime()`) | common practice | Medium (prevents accidents) | Low |
| LED signal when the climb is complete | 6328 | Low–medium | Low |

## Check yourself

1. What holds the robot up after the match ends and motors are disabled?
2. What can happen if the operator keeps pushing the stick after the climber reaches its hard stop?
3. Why might pulling with a *current* target be more consistent than pulling with a *voltage* target?
