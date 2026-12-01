# Roadmap: what to adopt, in what order

Built from the [code review](CODE_REVIEW.md), the [mechanism guides](mechanisms/README.md) and the [benchmark](BENCHMARK.md). Each phase is sized for a team of 20–35 students with one software mentor, and each item lists the elite team the idea comes from, so students can go and read the original.

## Phase 1: Safety first (before the robot is enabled again)

| # | Change | Idea from | Review item | Exercise |
|---|---|---|---|---|
| 1.1 | Remove the driver's SysId buttons, or allow them only in Test mode | — | 1 | 13 |
| 1.2 | Configure elevator and shoulder motors in one config (Brake, limits, gains) | all four, and our own wrist | 2, 3 | 14 |
| 1.3 | Soft limits on the elevator, shoulder, wrist and climber | 254, 1678 | 4, 5 | 15 |
| 1.4 | Climber current limit | all four | 5 | — |

**Done when:** Tuner X shows Brake and the expected limits on every motor, and no single button press can start unexpected motion.

## Phase 2: Reliability (first weeks of build season)

| # | Change | Idea from | Review item | Exercise |
|---|---|---|---|---|
| 2.1 | Motion Magic on the elevator and shoulder | 254, 1678, 2910 | — | — |
| 2.2 | `Arm_Cosine` gravity feedforward on the shoulder (and wrist) | 254, 1678 | — | — |
| 2.3 | Elevator homing with the limit switch on DIO 0, plus re-zero when disabled | 6328, 254 | 4 | 15 |
| 2.4 | Gripper threshold below the current limit + Debouncer | 6328 | 7 | 10 |
| 2.5 | Gate scoring steps on `atSetpoint()`, with timeouts | 254, 1678 | — | — |
| 2.6 | Clearance checks before risky arm moves | 1678 | 6 | 16 |

**Done when:** a full match cycle (intake, all four levels, climb) runs ten times in a row in the pit without a timing failure.

## Phase 3: Know the game-piece state (sensor work)

| # | Change | Idea from |
|---|---|---|
| 3.1 | A CANrange or beam break in the gripper, and a `hasCoral()` method | 1678, 2910, 6328 |
| 3.2 | Auto intake ends on `hasCoral()`; score ends on `!hasCoral()` | everyone |
| 3.3 | LEDs show robot state (have coral, aligned, climb done) and faults (low battery, camera lost) | 6328 |

## Phase 4: Field-aware robot

| # | Change | Idea from |
|---|---|---|
| 4.1 | PhotonVision pose estimation fused into odometry, trusting close, multi-tag measurements more | 6328 |
| 4.2 | Drive-to-pose alignment to the reef branches (distance + heading profiles, clear tolerances) | 254, 1678 |
| 4.3 | Autos that score using drive-to-pose and sensor-gated sequences | 254 |

## Phase 5: Off-season architecture projects

| # | Project | Idea from |
|---|---|---|
| 5.1 | AdvantageKit logging (the vendordep is already installed) | 6328, 254, 2910 |
| 5.2 | IO layers for one subsystem (start with the elevator), with an `ElevatorSim` | 6328, 254 |
| 5.3 | A small shared library: one "position-controlled motor" base class used by elevator, shoulder and wrist | 1678, 254 |
| 5.4 | More unit tests for pure logic (yaw wrap, clearance checks). The first one, `ConstantsTest`, already checks every arm preset on each push | 2910, 6328 |
| 5.5 | A graph-based superstructure planner | 6328, 254 |

## How we'll track it

- Each item becomes a GitHub issue using the **Improvement** template, labeled with its phase.
- Each fix goes through a pull request, with the testing level from [CONTRIBUTING.md](../CONTRIBUTING.md).
- At the end of each phase, update [BENCHMARK.md](BENCHMARK.md) so the gap table shows our progress.
