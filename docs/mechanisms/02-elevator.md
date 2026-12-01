# 2. Elevator

## What it does on the field

Lifts the arm to the four reef levels (L1–L4) and down to the coral station. It is the tallest, heaviest and fastest-moving mechanism on the robot, which makes it the most important one to get right for both scoring and safety.

## How our code does it

File: `subsystems/ElevatorSubsystem.java`

| Step | Code | What happens |
|---|---|---|
| Hardware | `TalonFX(15)` leader, `TalonFX(16)` follower on `ChassisCAN` | Two motors drive one gearbox. |
| Follower | `Follower(15, true)` | Motor 16 mirrors motor 15, spinning the opposite way. |
| Zero | `m_elevator.setPosition(0)` in the constructor | Wherever the elevator is at boot becomes 0. |
| Limits | 11 V peak, 60 A torque current, 60 A stator limit | Caps force and protects the motors. |
| Gains | kP 2.5, kD 0.025, kG −0.035 | Position PID plus a small gravity term. |
| Request | `request(ElevatorState)` | Stores a target; returns at once. |
| Hold | `periodic()` → `setPosition(desiredPosition)` | Re-sends the target every 20 ms with `PositionVoltage`. |
| Ready | `atSetpoint()`: error ≤ 0.1 rotations | Publishes "Elevator Ready" to Shuffleboard. |

**Units:** motor rotations, negative = up. L4 is −55 rotations, Home −2.

## Why it works

**Forces on an elevator.** Gravity pulls the carriage down all the time with force m·g. A motor holding it still must supply exactly that force, which is a constant voltage. That constant is **kG**. Without kG, the PID controller has to "discover" gravity through error: the elevator sags below its target until the error is big enough for kP to push back.

**Position PID.** Output = kP · error + kD · (rate of change of error). Big error, big push; the kD term brakes as the elevator approaches the target, which reduces overshoot.

**Why profiles matter.** `PositionVoltage` jumps the target instantly. The controller sees a huge error and applies maximum voltage (here up to 11 V), so the carriage accelerates as hard as the motors allow and stops abruptly. A **motion profile** (trapezoidal, or CTRE Motion Magic) moves the target smoothly instead: accelerate, cruise, decelerate. That gives less overshoot, less chain and belt wear, and a predictable center of gravity while driving.

**Why zeroing matters.** A relative encoder only knows how far it has turned since boot. If the robot boots with the carriage 10 rotations up, every preset is 10 rotations too high, and "L4" can drive the carriage into its hard stop at full power.

## How elite teams do it

| Feature | Ours | 6328 | 254 | 1678 | 2910* |
|---|---|---|---|---|---|
| Motion profile | No (step to target) | Trapezoid profile on the roboRIO | Motion Magic, with **two configs** (fast going up from low, gentler otherwise) | Motion Magic | Motion Magic |
| Gravity feedforward | kG −0.035 V (tiny) | **kS, kG and kA per elevator stage** (a 3-stage elevator gets heavier as stages pick up) | kG 0.325 V in the TalonFX config | kG 0.35 V in the TalonFX config | not reviewed |
| Zeroing | At boot, wherever it is | **Homing routine:** drive down at −4 V until velocity stays near 0 for 0.1 s | Zero at boot, **re-zero while disabled** if it reads below 0, plus a hall-effect sensor | `ServoMotorSubsystem` with a homing config | Timed homing routine |
| Soft limits | None | Goal **clamped** to [0, max travel]; won't move until homed | **Forward and reverse soft limits** in the TalonFX config, plus a `canStow()` check | **Forward soft limit** in the TalonFX config | not reviewed |
| Brake mode | Set, then overwritten (verify) | In the single config, plus a **coast override** switch for the pit | In the config | In the config | In the config |
| Config applied | Several partial applies | **Once**, retried until OK (`tryUntilOk`) | Base-class config | One `TalonFXConfiguration` | One config |
| Units | Motor rotations | Radians at the output shaft | Meters | **Inches**, converted through pulley radius | Meters |
| Logging | Shuffleboard values | AdvantageKit, plus **alerts if either motor disconnects** | AdvantageKit | own logging | AdvantageKit |
| Live tuning | Redeploy | `LoggedTunableNumber` on the dashboard | — | — | — |

\*2910's code models its lift as the extension axis of an arm (extension + shoulder + wrist); the comparison is for that axis. "Not reviewed" means we didn't check that detail in their code.

Links: [6328 Elevator.java](https://github.com/Mechanical-Advantage/RobotCode2025Public/blob/main/src/main/java/org/littletonrobotics/frc2025/subsystems/superstructure/elevator/Elevator.java) · [6328 ElevatorIOTalonFX.java](https://github.com/Mechanical-Advantage/RobotCode2025Public/blob/main/src/main/java/org/littletonrobotics/frc2025/subsystems/superstructure/elevator/ElevatorIOTalonFX.java) · [254 ElevatorSubsystem.java](https://github.com/Team254/FRC-2025-Public/blob/main/src/main/java/com/team254/frc2025/subsystems/elevator/ElevatorSubsystem.java) · [1678 ElevatorConstants.java](https://github.com/frc1678/C2025-Public/blob/main/src/main/java/frc/robot/subsystems/elevator/ElevatorConstants.java) · [2910 ExtensionIOTalonFX.java](https://github.com/FRCTeam2910/2025CompetitionRobot-Public/blob/main/src/main/java/org/frc2910/robot/subsystems/arm/extension/ExtensionIOTalonFX.java)

**What stands out:**
- **Nobody ships an elevator without a profile.** All four use one.
- **254 zeroes at boot too,** just like us, but adds a safety net: a hall-effect sensor and automatic re-zeroing while disabled.
- **6328 refuses to move the elevator until it has homed.** That's the simplest guard against the "booted while raised" problem.
- **Everyone puts Brake mode and current limits in one configuration object.** That's exactly the fix for our CODE_REVIEW items 2 and 3.

## What to adopt (ranked)

| Idea | From | Value | Effort |
|---|---|---|---|
| One `TalonFXConfiguration` with Brake, limits and gains, applied once | everyone | Very high (safety) | Low |
| Forward and reverse **soft limits** | 1678 | Very high (safety) | Low |
| **Motion Magic** instead of `PositionVoltage` (our wrist already does it) | 254, 1678, 2910 | High | Low |
| **Homing**: drive down slowly until stalled, or use our existing limit switch on DIO 0 | 6328, 2910 | High | Medium |
| Re-zero while disabled when the limit switch is pressed | 254 | Medium | Low |
| Positions in **inches/meters** instead of motor rotations | 1678, 254 | Medium (readability) | Low |
| Disconnected-motor alerts | 6328 | Medium | Low |

## Check yourself

1. Why does an elevator need kG but a swerve wheel doesn't?
2. What goes wrong if the robot boots with the elevator halfway up? Name two ways to prevent it.
3. Why would 6328 use different kG values for each stage of their elevator?
