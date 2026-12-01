# Mechanism deep dives

One guide per mechanism. Each guide answers the same five questions, so you can compare them:

1. **What does it do on the field?**
2. **How does our code do it?** A walkthrough of the real code, with file and method names.
3. **Why does it work?** The physics and control ideas, from first principles.
4. **How do elite teams do it?** What four of the strongest teams in FRC did in their public 2025 code.
5. **What should we adopt?** Ranked by value for effort, linked to [CODE_REVIEW.md](../CODE_REVIEW.md) and [STUDENT_EXERCISES.md](../STUDENT_EXERCISES.md).

| # | Mechanism | Guide |
|---|---|---|
| 1 | Swerve drivetrain | [01-drivetrain.md](01-drivetrain.md) |
| 2 | Elevator | [02-elevator.md](02-elevator.md) |
| 3 | Shoulder | [03-shoulder.md](03-shoulder.md) |
| 4 | Wrist | [04-wrist.md](04-wrist.md) |
| 5 | Arm coordination (state machine) | [05-arm-coordination.md](05-arm-coordination.md) |
| 6 | Gripper | [06-gripper.md](06-gripper.md) |
| 7 | Climber | [07-climber.md](07-climber.md) |
| 8 | Vision alignment | [08-vision-alignment.md](08-vision-alignment.md) |
| 9 | Scoring sequence | [09-scoring-sequence.md](09-scoring-sequence.md) |
| 10 | LEDs | [10-leds.md](10-leds.md) |

The side-by-side comparison across all mechanisms is in [BENCHMARK.md](../BENCHMARK.md), and the plan for what to adopt next season is in [ROADMAP.md](../ROADMAP.md).

## The teams we compare against

All four published their full 2025 REEFSCAPE code on GitHub. They are among the most successful and most-studied teams in FRC, which makes them good references, not targets to copy. Their robots, budgets and mentor time are very different from ours.

| Team | Repository | Why it's worth studying |
|---|---|---|
| **6328 Mechanical Advantage** | [RobotCode2025Public](https://github.com/Mechanical-Advantage/RobotCode2025Public) | Authors of AdvantageKit and AdvantageScope. The reference for logging, simulation and the hardware "IO layer" pattern. |
| **254 The Cheesy Poofs** | [FRC-2025-Public](https://github.com/Team254/FRC-2025-Public) | A superstructure planned with an A* search, and pose-based auto-align. |
| **1678 Citrus Circuits** | [C2025-Public](https://github.com/frc1678/C2025-Public) | A reusable motor-subsystem base class, soft limits and explicit collision "clearance" checks. |
| **2910 Jack in the Bot** | [2025CompetitionRobot-Public](https://github.com/FRCTeam2910/2025CompetitionRobot-Public) | A clear "wanted state vs current state" superstructure, an automatic homing routine, and unit tests. |

**How we use their code:** we read it to learn ideas, and we describe those ideas in our own words with links to the source. We don't paste their code into ours. If we adopt an idea, we write our own version and credit the team in a comment.

A good example of crediting: 2910's repository includes license files for the code it borrowed from 254 and 6328 (`FRC Team 254-License.md`, `FRC Team 6328-License.md`). If we ever copy code rather than just ideas, we do the same and keep the original license.
