# 3. Shoulder

## What it does on the field

Tilts the arm (shown as "Elbow" on the dashboard) so the gripper points at the right reef branch, and tilts it further during scoring (`SCOREL2–4`) to set the coral on the branch.

## How our code does it

File: `subsystems/ShoulderSubsystem.java`

| Step | Code | What happens |
|---|---|---|
| Hardware | `TalonFX(18)` + `CANcoder(19)` on the roboRIO CAN bus | One motor, one absolute encoder on the joint. |
| Encoder setup | `MagnetOffset = 0.56`, counterclockwise positive | Shifts the reading so a known arm angle reads 0. |
| Feedback | `FusedCANcoder`, `RotorToSensorRatio = 81.27` | The motor fuses the CANcoder with its own encoder. |
| Limits (intended) | 5 V peak, 40 A torque and stator | **Erased** by a later `apply(new TalonFXConfiguration())` (verify in Tuner X). |
| Gains | kP 35, kI 0.2, kD 0, no kG | Position PID only. |
| Control | `PositionVoltage` re-sent every loop | Same request / periodic pattern as the elevator. |

## Why it works

**Absolute vs relative encoders.** The motor's built-in encoder counts rotations since power-on: relative. The CANcoder measures the magnet's angle directly: absolute, correct the instant the robot boots. That's why the shoulder needs no homing, unlike the elevator.

**Why "fuse" them?** The CANcoder sits on the slow joint (one turn per 81 motor turns), so it has coarse resolution and some backlash between it and the motor. The motor encoder is very fine but relative. **FusedCANcoder** uses the CANcoder for the true angle and the rotor encoder for fine, fast motion, which gives the best of both. (Fused mode needs a Phoenix Pro license; without one, Phoenix 6 falls back to RemoteCANcoder, as noted in our `TunerConstants` comments.)

**Gravity on an arm is not constant.** For an elevator, gravity is the same at every height. For an arm, the gravity torque is τ = m · g · r · cos(θ), where θ is measured from horizontal. It is largest when the arm is horizontal and zero when it points straight up or down. Our shoulder has no gravity feedforward, so the PID has to fight a changing load. That's one reason kP had to be so high (35) and kI non-zero. A high kI winds up over time and can cause a slow overshoot.

**Why the voltage cap mattered.** With kP = 35, a 0.1-rotation error already asks for 3.5 V. The intended 5 V cap kept a big error from slamming the arm. With the cap erased, the motor can use up to the full battery voltage.

## How elite teams do it

| Feature | Ours | 6328 (dispenser pivot) | 254 (wrist) | 1678 (pivot) | 2910 (shoulder) |
|---|---|---|---|---|---|
| Absolute encoder | CANcoder, fused | CANcoder | not reviewed | CANcoder, with its own gear ratio (41:39) | none seen; timed homing routine |
| Gravity model | **None** | in their controller | **`Arm_Cosine` kG** in the TalonFX | **`Arm_Cosine` kG 0.2** in the TalonFX | not reviewed |
| Profile | No | Trapezoid on the roboRIO | Motion Magic | Motion Magic | Motion Magic |
| Soft limits | No | clamped goal angles | **Forward and reverse** | not reviewed | not reviewed |
| Config | Several partial applies; one resets all | Single config | Single config | Single config | Single config (Brake included) |
| Control output | Voltage | **Torque current (FOC)** | Voltage | Voltage | Voltage |

Links: [6328 PivotIOTalonFX.java](https://github.com/Mechanical-Advantage/RobotCode2025Public/blob/main/src/main/java/org/littletonrobotics/frc2025/subsystems/superstructure/dispenser/PivotIOTalonFX.java) · [254 Constants.java (wrist config)](https://github.com/Team254/FRC-2025-Public/blob/main/src/main/java/com/team254/frc2025/Constants.java) · [1678 PivotConstants.java](https://github.com/frc1678/C2025-Public/blob/main/src/main/java/frc/robot/subsystems/pivot/PivotConstants.java) · [2910 ShoulderIOTalonFX.java](https://github.com/FRCTeam2910/2025CompetitionRobot-Public/blob/main/src/main/java/org/frc2910/robot/subsystems/arm/shoulder/ShoulderIOTalonFX.java)

**What stands out:**
- **`GravityTypeValue.Arm_Cosine`** is a single line in Phoenix 6. The motor controller multiplies kG by cos(angle) for you. Both 254 and 1678 use it. For our shoulder it's probably the biggest control improvement per line of code.
- **6328 controls torque directly** (`PositionTorqueCurrentFOC`). Torque control makes gains behave the same regardless of battery voltage. It needs Phoenix Pro.

## What to adopt (ranked)

| Idea | From | Value | Effort |
|---|---|---|---|
| Delete `apply(new TalonFXConfiguration())`; build one config with Brake, limits, feedback and gains | everyone | Very high (safety) | Low |
| `Slot0.GravityType = Arm_Cosine` + kG, then lower kP and set kI to 0 | 254, 1678 | High | Low (needs the CANcoder zero to be "horizontal") |
| Motion Magic, as the wrist already does | 254, 1678, 2910 | High | Low |
| Forward and reverse soft limits | 254 | High (safety) | Low |

**Important when adding Arm_Cosine:** the cosine assumes position 0 means "horizontal". Our CANcoder offset (0.56) defines what 0 means. Check where the arm is when the reading is 0, and adjust the magnet offset so that 0 means horizontal (or account for the difference in the gravity settings: check the Phoenix 6 docs for your version).

## Check yourself

1. Why does the shoulder not need homing at boot, but the elevator does?
2. At what arm angle does gravity need the most motor torque? The least?
3. Why might a high kI cause the arm to slowly overshoot after a big move?
