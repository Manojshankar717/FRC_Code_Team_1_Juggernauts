# Tuning guide

How to tune the mechanisms safely and in the right order. Tune with the robot on blocks or with the mechanism free to move, one person on the Driver Station ready to disable.

## Where the numbers live

| What | File | Dashboard to watch |
|---|---|---|
| Arm preset positions | `Constants.java` (`MechanismStates`) | Shuffleboard "Mechanisms" tab |
| Elevator PID / feedforward | `ElevatorSubsystem.java` (kP, kD, kG) | "Elevator Position" vs "Elevator Desired Position" |
| Shoulder PID | `ShoulderSubsystem.java` (kP, kI) | "Elbow Position" vs "Elbow Desired Position" |
| Wrist PID + Motion Magic | `WristSubsystem.java` (Slot0, MotionMagic) | "Wrist Position", "Wrist Stator Current" |
| Vision strafe gains | `Constants.VisionConstants` (kP, kS) | Console output / `strafeSpeedSetPoint` |
| Swerve gains | `generated/TunerConstants.java` (regenerate in Tuner X) | AdvantageScope swerve view |

## Tuning order for a position-controlled joint

Always in this order. Each step builds on the last.

1. **Check direction first.** Command a tiny move. If the joint moves the wrong way, fix the motor's `Inverted` setting before touching any gains. Wrong direction plus PID means the joint runs away from its target at full power.
2. **Check limits.** Make sure the current and voltage limits are what you expect (in Phoenix Tuner X, not just in code; see `docs/CODE_REVIEW.md`, item 2).
3. **Gravity feedforward (kG).** For the elevator: with kP = 0, increase the size of kG until the elevator holds still at mid-height. That is the voltage gravity needs. (On this robot kG is negative, because "up" is negative.)
4. **kS (static friction).** The smallest voltage that just starts the joint moving.
5. **kP.** Start low. Double it until the joint overshoots and oscillates, then back off to about half of that.
6. **kD.** Add a little to damp overshoot. Too much makes the motor buzz.
7. **kI.** Usually leave at 0. Only add it if the joint stops just short of the target every time, and keep it small.

## Tuning a preset

1. Move the arm to the preset with its button.
2. Watch desired vs actual position on the "Mechanisms" tab.
3. If the gripper is in the wrong place, change only that one number in `Constants.java`, redeploy, and repeat.
4. Write down the old value in your commit message, so it's easy to undo.

## Tuning Motion Magic (wrist)

- **Cruise velocity:** how fast the joint moves at its top speed. Raise it until moves are quick but controlled.
- **Acceleration:** how quickly it gets to cruise speed. Too high and the joint jerks; too low and it feels sluggish.
- **Jerk:** smooths the start and end of acceleration. Usually leave as is.
- The feedforward gains (kS, kV, kA) do most of the work in Motion Magic. kP only cleans up the remaining error.

## Tuning vision alignment

1. Hold the align button at the reef with the robot slightly off to one side.
2. If it moves the wrong way, flip the sign of the offset or the strafe speed.
3. If it overshoots back and forth, lower `kP`. If it stops short, raise `kS` slightly.
4. Fix the debug prints first (`CODE_REVIEW.md`, item 10), or the console will flood while you tune.

## Swerve

Don't hand-edit `TunerConstants.java`. Re-run the Tuner X swerve generator, which measures encoder offsets and checks directions for you. Use the SysId routines (Back / Start with X / Y, practice field only) to measure drive feedforward.

## After tuning

- Commit the new numbers on a branch with a message like `tune(elevator): kP 2.5 -> 3.0, less sag at L4`.
- Test the full match cycle (intake, every level, score, climb) before calling it done.
