# Architecture

How the pieces of the robot program fit together. Read this before changing anything big.

## The command-based pattern in one paragraph

WPILib's command-based framework splits the robot into **subsystems** (things that own hardware: the elevator, the gripper) and **commands** (things the robot does: score at L3, align to a tag). Buttons schedule commands. Every 20 ms the **CommandScheduler** runs each subsystem's `periodic()` and each running command's `execute()`. A subsystem can only be used by one command at a time. If a new command needs it, the old one is interrupted. That rule is what keeps two buttons from fighting over the same motor.

## How a button press reaches a motor

```mermaid
flowchart LR
    subgraph Input
        D[Driver controller<br/>port 0]
        O[Operator controller<br/>port 1]
    end
    subgraph RobotContainer
        B[Button bindings]
        AC[Auto chooser<br/>PathPlanner]
    end
    subgraph Commands
        DRV[Default drive]
        AIM[AimAtTag Left / Right]
        RH[RobotHandler.request]
        SC[Score]
        GC[GripperCommand]
        CL[ClimbStickCommand]
        LED[CANdle color commands]
    end
    subgraph Subsystems
        DT[CommandSwerveDrivetrain]
        VI[VisionSubsystem]
        EL[ElevatorSubsystem]
        SH[ShoulderSubsystem]
        WR[WristSubsystem]
        GR[GripperSubsystem]
        CB[ClimbSubsystem]
        CA[CANdleSubsystem]
    end
    D --> B
    O --> B
    B --> DRV & AIM & RH & SC & GC & CL & LED
    AC --> DT
    DRV --> DT
    AIM --> VI & DT
    RH --> EL & SH & WR
    SC --> SH & EL & GR
    GC --> GR
    CL --> CB
    LED --> CA
```

## The arm state machine

The elevator, shoulder and wrist never get raw numbers from buttons. They get **states**.

```mermaid
sequenceDiagram
    participant Op as Operator (Y button)
    participant RH as RobotHandler
    participant EL as Elevator
    participant SH as Shoulder
    participant WR as Wrist
    Op->>RH: request(Coral_L3)
    RH->>EL: request(CL3 = -27)
    RH->>SH: request(CL3 = 0.22)
    RH->>WR: request(CL3 = 0.5)
    loop every 20 ms
        EL->>EL: periodic(): drive to target, mark reached within 0.1
        SH->>SH: periodic(): same
        WR->>WR: periodic(): same (Motion Magic profile)
    end
```

Why it is built this way:
- **One place to tune.** Every position lives in `Constants.java`, so tuning never means hunting through command code.
- **Each subsystem holds its own position.** Because `periodic()` re-commands the target every loop, a joint that gets bumped drives itself back.
- **"Ready" is visible.** Each subsystem publishes whether it has reached its requested state to the "Mechanisms" dashboard tab.

## Scoring

`Score` is a timed sequence (`SequentialCommandGroup`) that assumes the arm is already at the level's preset: tilt the shoulder, release the coral, then drop the elevator slightly. The steps are timed with `WaitCommand`s, not sensors, which is simple but means the timing has to be re-tuned if a mechanism gets faster or slower.

## Vision alignment

```mermaid
flowchart LR
    CAM[PhotonVision camera<br/>FrontCenter] -->|tag yaw, degrees| VS[VisionSubsystem]
    VS -->|PID + minimum speed| SPD[strafe speed]
    SPD --> DT[Drivetrain.drive<br/>robot-centric, sideways only]
```

The robot only strafes sideways: the driver points it at the reef, holds X or B, and vision slides it left or right to the branch.

## Autonomous

`AutoBuilder.buildAutoChooser()` lists every `.auto` file in `src/main/deploy/pathplanner/autos`. Paths follow the swerve drivetrain's pose, and **named commands** (registered in `RobotContainer`) run mechanism actions at points in the routine. See [AUTONOMOUS.md](AUTONOMOUS.md).

## Files at a glance

| Layer | Files |
|---|---|
| Entry and lifecycle | `Main.java`, `Robot.java` |
| Wiring | `RobotContainer.java` |
| Configuration | `Constants.java`, `generated/TunerConstants.java` |
| Subsystems | `subsystems/*.java` |
| Commands | `commands/*.java` |
| Logging | `Telemetry.java` |
| Autonomous data | `src/main/deploy/pathplanner/` |
