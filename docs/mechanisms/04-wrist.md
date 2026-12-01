# 4. Wrist

## What it does on the field

Rotates the gripper: horizontal for loading coral (0.75), and turned for scoring (0.5, or 0.25 for L1). It is the lightest and fastest joint, so it is the easiest to make jerky, and the easiest to make smooth.

## How our code does it

File: `subsystems/WristSubsystem.java`. **This is the best-configured motor in our code. Use it as the template for the others.**

| Step | Code | What happens |
|---|---|---|
| Hardware | `TalonFX(40)` + `CANcoder(41)` | Motor plus absolute encoder on the joint. |
| One config object | `TalonFXConfiguration talonFXConfigs` | Inversion, Brake, feedback, gains and Motion Magic all set in one place. |
| Feedback | `FusedCANcoder`, `RotorToSensorRatio = 22.22` | Absolute angle at boot, fine resolution while moving. |
| Encoder wrap | `AbsoluteSensorDiscontinuityPoint = 0.875` | Readings run from −0.125 to 0.875, so the wrist's travel never crosses the wrap. |
| Feedforward | kS 0.40, kV 2.05, kA 0.05 | Voltage for friction, speed and acceleration. |
| Feedback | kP 75, kI 0.025 | Corrects what feedforward missed. |
| Profile | Motion Magic: cruise 1.5 rot/s, accel 10 rot/s², jerk 250 rot/s³ | Smooth move to every target. |
| Apply | `motor.getConfigurator().apply(talonFXConfigs)` **once** | Nothing overwrites anything else. |

## Why it works

**Feedforward does the heavy lifting.** If you know how fast you want to move, physics tells you roughly what voltage that takes: V = kS · sign(v) + kV · v + kA · a. Motion Magic generates the velocity and acceleration at each instant of the profile, and the TalonFX adds that feedforward voltage. The PID then only corrects small errors. That's why the wrist can use a high kP (75) without slamming: it's correcting tiny errors, not driving the whole move.

**The motion profile, step by step.** For a move from 0.75 to 0.5 (a quarter turn):
1. **Jerk-limited start:** acceleration ramps up instead of jumping (jerk 250).
2. **Accelerate** at 10 rot/s² until reaching 1.5 rot/s.
3. **Cruise** at 1.5 rot/s.
4. **Decelerate** symmetrically and arrive at zero speed.

A 0.25-rotation move takes roughly 0.3 s. It's fast, but because the target moves smoothly, the gripper and coral don't get whipped around.

**The discontinuity point.** An absolute encoder reading wraps, for example from 0.999 back to 0.000. If the wrist crossed that point, the position would suddenly jump by a full turn and the controller would try to spin the wrist all the way around. Setting the discontinuity at 0.875 keeps the wrap outside the wrist's real range.

## How elite teams do it

| Feature | Ours | 254 (wrist) | 1678 (pivot) | 2910 (wrist) | 6328 (pivot) |
|---|---|---|---|---|---|
| Single config object | **Yes** | Yes | Yes | Yes | Yes |
| Motion profile | **Motion Magic** | Motion Magic | Motion Magic | Motion Magic | Trapezoid on roboRIO |
| Gravity model | kG = 0 | **Arm_Cosine kG 0.37** | Arm_Cosine kG 0.2 | not reviewed | in their controller |
| Two gain slots | No | **Slot0 and Slot1** (different gains for different situations) | not reviewed | not reviewed | not reviewed |
| Soft limits | No | **Forward and reverse** | not reviewed | not reviewed | clamped goals |
| Homing | Not needed (absolute) | not reviewed | geared CANcoder | **timed homing routine** | absolute encoder |

Links: [254 Constants.java (search "kWristConfig")](https://github.com/Team254/FRC-2025-Public/blob/main/src/main/java/com/team254/frc2025/Constants.java) · [254 WristFactory.java](https://github.com/Team254/FRC-2025-Public/blob/main/src/main/java/com/team254/frc2025/factories/WristFactory.java) · [2910 WristIOTalonFX.java](https://github.com/FRCTeam2910/2025CompetitionRobot-Public/blob/main/src/main/java/org/frc2910/robot/subsystems/arm/wrist/WristIOTalonFX.java)

**What stands out:** our wrist is configured the same way the elite teams configure theirs. The gap is small: gravity compensation, soft limits, and, for 254, a second gain slot.

**Why two slots?** A wrist holding a coral behaves differently from an empty one, and a tiny correction needs different gains than a big move. Phoenix 6 stores up to three gain sets (Slot0–2) on the motor controller, and each control request picks one with `.withSlot(n)`.

## What to adopt (ranked)

| Idea | From | Value | Effort |
|---|---|---|---|
| Copy this config pattern to the elevator and shoulder | (our own wrist) | Very high | Low |
| Forward and reverse soft limits | 254 | High | Low |
| Arm_Cosine kG (the wrist's center of mass is off its axis when holding coral) | 254, 1678 | Medium | Low |
| Second gain slot for "holding coral" | 254 | Low–medium | Low |

## Check yourself

1. In the feedforward equation, which term matters most at cruise speed? Which at the start of a move?
2. What would happen if the wrist's travel crossed the encoder's discontinuity point?
3. Why can the wrist use kP = 75 while the elevator uses 2.5?
