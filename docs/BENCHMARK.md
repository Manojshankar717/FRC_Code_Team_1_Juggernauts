# Benchmark: our 2025 code vs four elite teams

A side-by-side look at our code next to the public 2025 REEFSCAPE code of four of the strongest teams in FRC. The point isn't to feel bad about the gap. It's to see exactly **which ideas** separate a working robot from an elite one, and which of those ideas are cheap enough for us to adopt next.

All facts below come from reading the teams' public repositories (December 2026). "—" means the feature wasn't found; "not reviewed" means we didn't check. Per-mechanism detail, with links, is in [docs/mechanisms/](mechanisms/README.md).

## The teams

| | Repository | License |
|---|---|---|
| **Us (Team 1)** | [FRC_Code_Team_1_Juggernauts](https://github.com/kaifcr7/FRC_Code_Team_1_Juggernauts) | WPILib BSD |
| **6328** Mechanical Advantage | [RobotCode2025Public](https://github.com/Mechanical-Advantage/RobotCode2025Public) | MIT |
| **254** The Cheesy Poofs | [FRC-2025-Public](https://github.com/Team254/FRC-2025-Public) | MIT |
| **1678** Citrus Circuits | [C2025-Public](https://github.com/frc1678/C2025-Public) | see repo |
| **2910** Jack in the Bot | [2025CompetitionRobot-Public](https://github.com/FRCTeam2910/2025CompetitionRobot-Public) | MIT |

## Size and structure

| | Us | 6328 | 254 | 1678 | 2910 |
|---|---|---|---|---|---|
| Java files in `src/main` | 34 | 95 | 168 | 110 | 60 |
| Java source size | 144 KB* | 648 KB | 1,300 KB | 527 KB | 438 KB |
| Hardware IO interfaces (`*IO.java`) | 0 | 11 | 12 | 5 | 9 |
| Simulation classes (`*Sim.java`) | 0 | 8 | 5 | 10 | 0 |
| Unit test files | 1 (preset sanity checks) | 1 | 0 | 0 | 1 |
| GitHub Actions workflows | 1 | 1 | 0 | 2 | 1 |
| Shared library / base classes | — | utilities | `ServoMotorSubsystem` bases | `frc/lib` (bases, drive, IO, sim) | config classes |

\*Including the documentation comments added after the season.

## Libraries

| | Us | 6328 | 254 | 1678 | 2910 |
|---|---|---|---|---|---|
| Logging | Shuffleboard / SmartDashboard | **AdvantageKit** (they wrote it) | AdvantageKit | own utilities (`frc/lib/logging`) | AdvantageKit |
| Paths | PathPlanner | **Choreo** + own trajectory generation | PathPlanner + Choreo libs, pathfinding | **Choreo** | Choreo + PathPlanner |
| Vision | PhotonVision | own pipeline (Northstar) with pose estimation | Limelight MegaTag + PhotonLib | Limelight | Limelight |
| Motor vendor | CTRE Phoenix 6 | CTRE + REV + Redux | CTRE | CTRE | CTRE |

## Mechanism by mechanism

| Area | Us | 6328 | 254 | 1678 | 2910 |
|---|---|---|---|---|---|
| **Motor config** | Several partial applies; one resets everything | One config, retried until OK | One config per mechanism | One config | One config |
| **Elevator profile** | None | Trapezoid (roboRIO) | Motion Magic, 2 configs | Motion Magic | Motion Magic |
| **Elevator zeroing** | At boot | Stall-homing routine; won't move until homed | At boot + re-zero when disabled + hall sensor | Homing config | Timed homing |
| **Soft limits** | None | Clamped goals | Fwd + rev (elevator, wrist) | Fwd (elevator) | not reviewed |
| **Arm gravity model** | None | Per-stage kG (elevator) | Arm_Cosine (wrist) | Arm_Cosine (pivot) | not reviewed |
| **Superstructure** | All joints at once | Graph + BFS | Graph + **A\*** with measured costs | Clearance checks + waitUntil | Wanted / current states |
| **Game-piece sensing** | Current (broken threshold) | LaserCAN + current w/ debounce | Claw / indexer sensors + coral tracker | Beam break (CANrange / DIO) | 4× CANrange |
| **Scoring gating** | Timers | Per-level eject states | Blocking moves w/ tolerance | waitUntil conditions | State machine |
| **Vision alignment** | Strafe on tag yaw | Pose estimation, distance-weighted | **Drive to pose** (4 cm / 2°) | PID to pose | Limelight IO + tests |
| **Climber** | Manual stick, no limits | **Automatic**: deploy, current-pull, stop angle | Pivot + roller + sensors | Climber + rollers | IO layer |
| **LEDs** | Color per button | **Robot-state flags by priority** | State + IO layer | Subsystem + sim | CANdle IO + timed flash |
| **Live tuning** | Redeploy | `LoggedTunableNumber` | — | — | — |
| **Fault alerts** | — | Motor-disconnect alerts | Logged | not reviewed | Logged |

## What actually separates us from them

Grouped by how much they matter and how hard they are to adopt.

### 1. Things every elite team does that cost almost nothing
- **Configure each motor once, completely** (Brake, limits, gains in one object).
- **Soft limits** on anything that can hit a hard stop.
- **Motion profiles** (Motion Magic) on every position-controlled joint.
- **Gravity feedforward**, with `Arm_Cosine` for arms.

Our wrist already does most of this. Copying it to the elevator and shoulder closes the biggest safety gaps in an afternoon.

### 2. Things that need a sensor or a bit of design
- **A real game-piece sensor** (all four teams).
- **Homing** the elevator (6328, 2910) or a hall/limit-switch safety net (254).
- **Sequencing arm moves safely** (all four, in different styles; 1678's clearance checks are the easiest to start with).
- **Gating sequences on position and sensors, not time** (all four).

### 3. Architecture that pays off over seasons
- **IO layers + AdvantageKit logging** (6328, 254, 2910): every sensor reading is logged, and matches can be replayed after an event.
- **Simulation** (6328, 254, 1678): test code without a robot, all year.
- **Pose-based alignment and auto** (254, 6328, 1678).
- **A shared library** of base classes reused every season (1678, 254).

## Where we're on par, or ahead

- **CTRE's swerve generator**: three of the four elite teams build on it too.
- **Absolute encoders with FusedCANcoder** on the arm joints, as elite teams do.
- **The wrist's configuration** matches elite practice.
- **A pose state machine with presets as data**: the same core idea as everyone's superstructure, just without the planning layer.
- **Documentation for new students**: each of the four repos has a README, but none ships a getting-started guide, glossary, pit checklist or exercises. Their code is written for experienced programmers; ours is now set up for teaching.

## How to read this as a student

Elite teams didn't start with A* planners. They got there over years, one season's lesson at a time. The ranked plan for us is in [ROADMAP.md](ROADMAP.md).
