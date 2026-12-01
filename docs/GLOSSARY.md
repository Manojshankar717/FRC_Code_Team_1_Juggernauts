# Glossary

Every term you'll meet in this codebase, explained in plain words. Sorted A to Z.

| Term | What it means here |
|---|---|
| **AdvantageScope** | A free app for viewing robot logs and live data, including a 3D view of the swerve drive. |
| **AprilTag** | The black-and-white square markers on the field. The camera recognizes each one by number and knows exactly where it is. |
| **Brake / Coast** | What a motor does when it gets no command. Brake resists motion (holds a mechanism up); Coast spins freely. |
| **CAN bus** | The network that connects the roboRIO to motors and sensors. Each device has a unique **CAN ID**. |
| **CANcoder** | A CTRE absolute encoder. It knows the joint's angle even right after power-on. |
| **CANdle** | A CTRE device that controls the LED strip over CAN. |
| **CANivore** | A CTRE USB-to-CAN adapter that adds a second, faster CAN bus (CAN FD). Ours is named `ChassisCAN`. |
| **Closed-loop control** | The motor controller measures where the mechanism is and corrects toward a target, over and over. The opposite is **open-loop**: "just run at 50%". |
| **Command** | Something the robot does (score, align, intake). It has `initialize()`, `execute()`, `isFinished()` and `end()`. |
| **CommandScheduler** | The WPILib engine that runs commands and subsystems every 20 ms. |
| **Current limit** | A maximum current (amps) a motor is allowed to draw. It protects the motor, the mechanism and the battery. **Stator** current is current in the motor; **supply** current is current from the battery. |
| **Deadband** | A small range around zero on a joystick that is treated as zero, so a stick that doesn't center perfectly doesn't creep the robot. |
| **Default command** | The command a subsystem runs when nothing else is using it (for example, normal driving). |
| **Duty cycle** | Motor output as a fraction from -1.0 to 1.0 (full reverse to full forward). |
| **Encoder** | A sensor that measures rotation. |
| **Feedforward** | The part of the motor output you can predict: the voltage needed to fight gravity (**kG**), friction (**kS**), or to hold a speed (**kV**) or acceleration (**kA**). PID only fixes what feedforward missed. |
| **Field-centric** | Pushing the stick forward drives the robot away from the driver, no matter which way the robot faces. **Robot-centric** means forward is wherever the robot's front points. |
| **Follower** | A motor that copies another motor's output, used when two motors drive the same mechanism. |
| **FusedCANcoder** | A TalonFX mode that combines the absolute CANcoder with the motor's fast built-in encoder: accurate at power-on and precise while moving. |
| **Gear ratio** | How many motor turns make one turn of the mechanism. 81.27 : 1 means the motor turns 81.27 times per shoulder turn. |
| **Gyro (Pigeon 2)** | Measures the robot's heading (yaw), plus pitch and roll. Field-centric driving depends on it. |
| **Loop overrun** | When the code takes longer than 20 ms in one loop. The robot reacts late; common causes are printing to the console and slow code in `periodic()`. |
| **Motion Magic** | A CTRE feature that moves a joint along a smooth speed profile (speed up, cruise, slow down) instead of jumping to the target. |
| **Named command** | A command registered with a name so PathPlanner autos can call it. |
| **Odometry** | Tracking the robot's position on the field from wheel movement and the gyro. |
| **PathPlanner** | The app and library we use to draw and follow autonomous paths. |
| **periodic()** | A subsystem method the scheduler calls every 20 ms. |
| **PhotonVision** | Vision software running on a coprocessor that finds AprilTags in camera images. |
| **PID** | A controller that computes output from the error: **P** (proportional to error), **I** (builds up over time), **D** (reacts to how fast the error changes). |
| **Position control** | Commanding a target position; the motor controller works out the voltage. |
| **roboRIO** | The robot's main computer, which runs this code. |
| **Setpoint** | The target value (position, speed) a controller is trying to reach. |
| **Soft limit** | A software limit on how far a mechanism may move, so it stops before hitting a hard stop. |
| **Subsystem** | A part of the robot that owns hardware (elevator, gripper). Only one command can use it at a time. |
| **Swerve drive** | A drivetrain where every wheel can steer independently, so the robot can drive in any direction while facing any way. |
| **SysId** | A WPILib tool that runs test motions and measures the feedforward constants of a mechanism. |
| **TalonFX** | The CTRE motor controller built into Kraken and Falcon motors. |
| **Tuner X** | CTRE's app for configuring, testing and updating CTRE devices, and for generating swerve code. |
| **Yaw** | Rotation around the vertical axis: the robot's heading, or the left/right angle to a target in the camera image. |
