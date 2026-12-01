# Student exercises

Hands-on tasks built from this codebase, from first week to experienced. Each one teaches a real skill and many fix a real issue from [CODE_REVIEW.md](CODE_REVIEW.md). Do each on its own branch and open a pull request (see [CONTRIBUTING.md](../CONTRIBUTING.md)).

**Rule for every exercise that changes robot behavior:** test it on the robot with the mechanism on blocks first, with a mentor present.

## Level 1: Reading code (no robot needed)

1. **Trace a button.** Starting from the operator's Y button in `RobotContainer`, write down every class and method involved until the elevator motor gets a new target. *Skill: following code through files.*
2. **Find the numbers.** Using `Constants.java`, list the elevator, shoulder and wrist positions for Coral_L2. Which preset uses the highest elevator position? *Skill: enums, units.*
3. **Map the LEDs.** Make a table of every LED color and the button that triggers it. Check your answer against the comment at the top of `RobotContainer`. *Skill: reading bindings.*
4. **Spot the duplicate.** Compare `AimAtTagCommandLeft.java` and `AimAtTagCommandRight.java`. What is actually different? *Skill: reading diffs.*

## Level 2: Small safe changes

5. **Fix the copy-paste comments** listed in `CODE_REVIEW.md`, item 19. *Skill: your first pull request.*
6. **Remove unused code** (`CODE_REVIEW.md`, items 13 and 21). Build after each removal to prove nothing used it. *Skill: refactoring with the compiler as a safety net.*
7. **Silence the vision prints** (item 10): replace `System.out.println` with `SmartDashboard.putNumber`. *Skill: dashboards, loop timing.*
8. **Move magic numbers into `Constants`** (item 18), starting with the 0.1 tolerance used by all three arm subsystems. *Skill: one source of truth.*

## Level 3: Behavior changes (robot on blocks)

9. **One LED command instead of nine** (item 15). Replace the CANdle command classes with a factory method such as `m_Candle.startEnd(...)`. Check every color still works. *Skill: command factories, lambdas.*
10. **Fix the gripper auto-stop** (item 7). Measure the current when holding a coral, choose a threshold, and add a `Debouncer`. *Skill: using real data to pick a number.*
11. **Make auto-align finish** (item 8): end on `strafePID.atSetpoint()`. Test that holding the button still works. *Skill: command lifecycle.*
12. **Register `AutoScoreLevel3` again or remove it from `Blue3`** (`AUTONOMOUS.md`). *Skill: PathPlanner named commands.*

## Level 4: Safety-critical (mentor review required)

13. **Remove the SysId buttons from competition code** (item 1), or allow them only in Test mode. *Skill: thinking about what a driver can do by accident.*
14. **Configure the elevator and shoulder motors in one call** (items 2 and 3), using `WristSubsystem` as the template. Confirm Brake mode and current limits in Tuner X afterwards. *Skill: Phoenix 6 configuration.*
15. **Home the elevator with the limit switch and add soft limits** (item 4). *Skill: sensors and safety limits.*
16. **Sequence the arm moves** (item 6): elevator first going up, wrist first going down, waiting on `atSetpoint()`. *Skill: command composition.*

## Level 5: Projects

17. **Simulation:** get the elevator running in WPILib simulation with `ElevatorSim`, so presets can be tested without the robot.
18. **Logging:** add AdvantageKit (the vendordep is already installed) so matches can be replayed after an event.
19. **Vision pose estimation:** use PhotonVision's pose estimator to correct odometry, and drive to the reef automatically.

When you finish an exercise, tick it off in the pull request description and teach it to the next new student.
