# Hardware map

Every device the code talks to, with its CAN ID and bus. Print this and keep it in the pit: when a motor shows up red in Phoenix Tuner X, this tells you what it is and where to look.

The robot uses **two CAN buses**:
- **`ChassisCAN`**: a CANivore (CAN FD) for the drivetrain, elevator, climber and LEDs.
- **`rio`**: the roboRIO's built-in CAN bus for the shoulder, wrist and gripper.

## Swerve drivetrain (`ChassisCAN`, from `generated/TunerConstants.java`)

| Module | Drive motor | Steer motor | CANcoder | Steer inverted |
|---|---|---|---|---|
| Front left | 4 | 14 | 24 | no |
| Front right | 1 | 11 | 21 | yes |
| Back left | 3 | 13 | 23 | no |
| Back right | 2 | 12 | 22 | yes |

- **Gyro:** Pigeon 2, CAN ID 6
- **Drive gear ratio:** 6.39 : 1 · **Steer gear ratio:** 12.1 : 1 · **Coupling ratio:** 4.5
- **Wheel radius:** 2 in · **Theoretical top speed:** 4.99 m/s at 12 V
- **Slip current:** 120 A

The pattern makes IDs easy to remember: drive motors are 1–4, steer motors 11–14, and encoders 21–24, with the same last digit per module.

## Mechanisms

| Mechanism | Device | CAN ID | Bus | Notes |
|---|---|---|---|---|
| Elevator | TalonFX (leader) | 15 | ChassisCAN | Position control, built-in encoder |
| Elevator | TalonFX (follower) | 16 | ChassisCAN | Opposed to the leader |
| Elevator | Limit switch | DIO 0 | roboRIO | Declared, not used yet |
| Elevator | Analog home sensor | AIN 0 | roboRIO | Declared, not used yet |
| Shoulder | TalonFX | 18 | rio | Gear ratio 81.27 : 1 to the joint |
| Shoulder | CANcoder | 19 | rio | Magnet offset 0.56 |
| Wrist | TalonFX | 40 | rio | Gear ratio 22.22 : 1 to the joint |
| Wrist | CANcoder | 41 | rio | Magnet offset -0.08, wraps at 0.875 |
| Gripper | TalonFX (leader) | 25 | rio | 80 A stator limit |
| Gripper | TalonFX (follower) | 26 | rio | Same direction as the leader |
| Climber | TalonFX | 35 | ChassisCAN | Open-loop, brake mode |
| LEDs | CANdle | 36 | ChassisCAN | 150 LEDs, RGB strip |

## Cameras

| Camera | Used for | Where in code |
|---|---|---|
| PhotonVision "FrontCenter" | AprilTag auto-align to the reef | `VisionSubsystem` |
| USB camera on the roboRIO | Driver view (320 × 240, 15 fps) | `Robot.java` |

## Controllers

| Port | Who | Where in code |
|---|---|---|
| 0 | Driver | `joystick` in `RobotContainer` |
| 1 | Operator | `UpperController` in `RobotContainer` |

## When you change hardware

1. Change the CAN ID on the device in Phoenix Tuner X.
2. Change the matching number in code (this table says which file).
3. Update this table in the same pull request.
4. If you replace a CANcoder or remove its magnet, re-measure its offset in Tuner X.
