# FRC Team 1 — The Juggernauts · 2025 Robot Code (REEFSCAPE)

Competition robot code for the 2025 FIRST Robotics Competition season (**REEFSCAPE**), written in Java with WPILib's command-based framework.

This code is shared publicly after the build season so that other teams, especially teams without a software mentor, can learn from a complete, competition-tested robot program rather than isolated examples. It is also the base our team built the 2026 robot code on.

## About this project

I volunteer as a mentor with a high school FRC team. Each season I write the robot software, teach students how it works, and help them build the robot. Around 20–35 students work with this code each season, many of them writing software for a physical system for the first time.

The code is not perfect. We find and fix mistakes during the season, and [docs/CODE_REVIEW.md](docs/CODE_REVIEW.md) lists the known issues and improvements, ranked by priority. Those notes double as learning tasks for students.

## What the robot does

| Subsystem | What it does | Hardware / control |
|---|---|---|
| **Swerve drivetrain** | Field-centric swerve drive | CTRE Phoenix 6 (TalonFX, Pigeon 2), Tuner X generated config |
| **Elevator** | Raises the arm to the reef levels | 2× TalonFX (leader + follower), closed-loop position |
| **Shoulder** | Tilts the arm | TalonFX + CANcoder (FusedCANcoder), closed-loop position |
| **Wrist** | Rotates the gripper | TalonFX + CANcoder, **Motion Magic** motion profiling |
| **Gripper** | Intakes and releases coral | 2× TalonFX, current-limited |
| **Climb** | End-game climb | TalonFX, manual stick control |
| **Vision** | AprilTag alignment to the left / right reef branch | PhotonVision + PID |
| **LEDs** | Shows the drive team what the robot is doing | CTRE CANdle, 150 LEDs |
| **Autonomous** | Pre-planned red / blue routines | PathPlanner |

About 3,500 lines of Java. Every subsystem and command is documented in the code.

## How the arm works (the core idea)

The arm (elevator + shoulder + wrist) runs on a **state machine**. Each preset in `Constants.RobotState`, for example `Coral_L3`, is one elevator position plus one shoulder position plus one wrist position. An operator button asks `RobotHandler` for a preset, and each subsystem drives itself to its part of it in `periodic()`. The "Mechanisms" Shuffleboard tab shows desired vs actual position for every joint, which makes tuning straightforward: change one number in `Constants.java`, redeploy, and watch.

## Controls

| Driver (port 0) | | Operator (port 1) | |
|---|---|---|---|
| Left stick / right stick X | Drive / rotate (field-centric) | Start | Home |
| Left trigger | Slow mode | Right bumper | Coral intake position |
| Left bumper | Reset field heading | A / X / Y / B | Arm to L1 / L2 / L3 / L4 |
| A (hold) | Lock wheels | D-pad ↓ ← ↑ → | Score at L1 / L2 / L3 / L4 |
| X / B (hold) | Auto-align left / right branch | Left / right trigger | Gripper in / out |
| D-pad | Slow creep (robot-centric) | Right stick click + stick | Climb |
| Right trigger | Gripper in | | |

The full map, with LED colors, is in the comment at the top of `RobotContainer.java`.

## Code structure

```
src/main/java/frc/robot/
├── Robot.java, Main.java          # Entry point and robot lifecycle
├── RobotContainer.java            # Subsystems, button bindings, auto chooser
├── Constants.java                 # Arm presets (state machine) and tuning values
├── Telemetry.java                 # Drivetrain logging for the dashboard
├── generated/TunerConstants.java  # CTRE Tuner X swerve configuration
├── subsystems/                    # One class per mechanism
└── commands/                      # Actions: scoring, auto-align, loading, LEDs
src/main/deploy/pathplanner/       # Autonomous paths and routines
vendordeps/                        # Third-party library versions
docs/CODE_REVIEW.md                # Known issues and improvement notes
```

**Good places for students to start:**
- `Constants.java`: how the arm presets are defined and what the units mean
- `subsystems/ElevatorSubsystem.java`: closed-loop position control on a TalonFX
- `subsystems/WristSubsystem.java`: Motion Magic, and the clean way to configure a motor in one call
- `commands/AimAtTagCommandLeft.java`: a short vision-based alignment command
- `RobotContainer.java`: how controller buttons map to commands

## Libraries

| Library | Version |
|---|---|
| WPILib / GradleRIO | 2025.2.1 |
| CTRE Phoenix 6 | 25.2.1 |
| CTRE Phoenix 5 (CANdle LEDs) | 5.35.1 |
| REVLib | 2025.0.2 |
| PathPlannerLib | 2025.2.2 |
| PhotonLib | see `vendordeps/photonlib.json` |
| AdvantageKit | see `vendordeps/AdvantageKit.json` |

## Build and deploy

1. Install the **2025 WPILib** release (includes VS Code, the JDK and the FRC tools).
2. Clone this repository and open the folder in WPILib VS Code.
3. Set your team number: **WPILib: Set Team Number** from the command palette (this creates `.wpilib/wpilib_preferences.json`).
4. Build: `./gradlew build`
5. Connect to the robot and deploy: `./gradlew deploy`

CAN IDs, gear ratios, encoder offsets and PID gains are in the subsystem files, `Constants.java` and `generated/TunerConstants.java`. **Change these to match your robot before enabling it.** The elevator zeroes itself at power-on, so power the robot on with the elevator fully down.

## Using this code

Other teams are welcome to read, learn from and adapt this code. It is released under the WPILib BSD license (see `WPILib-License.md`). If it helps your team, a star or a note in Issues is appreciated.
