# 5. Arm coordination (the superstructure state machine)

## What it does on the field

Moves three joints (elevator, shoulder, wrist) together to a named pose such as "Coral L3", in a way that is fast and doesn't crash the arm into the robot, the reef or itself. Elite teams call this the **superstructure**.

## How our code does it

Files: `Constants.java` (`RobotState`, `MechanismStates`), `subsystems/RobotHandler.java`

1. **Poses are data.** Each `RobotState` is a triple (elevator, shoulder, wrist):

   | RobotState | Elevator | Shoulder | Wrist |
   |---|---|---|---|
   | Home | −2.0 | 0.1185 | 0.5 |
   | Coral_Intake | −8.5 | 0.0715 | 0.75 |
   | Coral_L1 | −11.0 | 0.3149 | 0.25 |
   | Coral_L2 | −14.0 | 0.22 | 0.5 |
   | Coral_L3 | −27.0 | 0.22 | 0.5 |
   | Coral_L4 | −55.0 | 0.22 | 0.5 |

2. **A button builds a command:** `robotHandler.request(RobotState.Coral_L3)` returns three `InstantCommand`s run `alongWith` each other. Each one calls `request()` on one subsystem.
3. **Each joint drives itself** in its own `periodic()` and reports "Ready".

**Strength:** very simple, and tuning a pose means changing one number.
**Weakness:** all three joints start moving at once, whatever the start and end poses are. The order of moves, and whether a move is safe, is left to luck and to the drivers. The commented-out code at the bottom of `RobotHandler` shows we already knew this: it sequenced the joints by direction.

## Why order matters (first principles)

Think of the arm's **configuration space**: every combination of (elevator, shoulder, wrist). Some regions are unsafe, for example the shoulder tilted back while the elevator is low, which would put the gripper into the frame. Moving all joints at once draws a straight line through that space, and the line can pass through an unsafe region even when both the start and the end are safe.

The fix is to plan the move as a series of **waypoints** that stay in the safe region, for example: lift the elevator to a "clear" height first, then swing the shoulder, then go to the final pose. That is exactly what the elite teams' code does, in three different styles.

## How elite teams do it

### 6328: a graph searched with BFS
States are vertices in a directed graph (built with the JGraphT library). An edge exists only where a direct move is known to be safe, and each edge carries the command that performs it (some edges include constraints such as a maximum safe pivot angle). To get from the current state to a goal, a **breadth-first search** finds the shortest chain of safe edges, and the robot runs the edge commands in order.
→ [Superstructure.java](https://github.com/Mechanical-Advantage/RobotCode2025Public/blob/main/src/main/java/org/littletonrobotics/frc2025/subsystems/superstructure/Superstructure.java) · [SuperstructureState.java](https://github.com/Mechanical-Advantage/RobotCode2025Public/blob/main/src/main/java/org/littletonrobotics/frc2025/subsystems/superstructure/SuperstructureState.java) (about 40 states, including separate "eject" states for each level)

### 254: a graph searched with A*, weighted by measured time
The same idea, but each transition has a **cost**: the measured time it takes, loaded from a `transition_costs.txt` file in the deploy folder. An **A\*** search then finds the *fastest* safe sequence, not just the shortest, and paths are precomputed.
→ [SuperstructureStateMachine.java](https://github.com/Team254/FRC-2025-Public/blob/main/src/main/java/com/team254/frc2025/subsystems/superstructure/SuperstructureStateMachine.java) · [AStarSolver.java](https://github.com/Team254/FRC-2025-Public/blob/main/src/main/java/com/team254/frc2025/subsystems/superstructure/AStarSolver.java)

### 1678: explicit "clearance" checks
Instead of a graph, a `MotionPlanner` class defines named safety conditions, such as "elevator is above the low clear height" or "pivot is inside its clear range", and commands **wait until** a condition is true before starting the next joint (`Commands.waitUntil(...)`).
→ [MotionPlanner.java](https://github.com/frc1678/C2025-Public/blob/main/src/main/java/frc/robot/subsystems/superstructure/MotionPlanner.java)

### 2910: wanted state vs current state
The driver sets a **wanted** super-state. Every loop, a `switch` on the wanted state decides the next **current** state, and a second `switch` on the current state commands every subsystem. Transitions and safety rules live in those handlers.
→ [Superstructure.java](https://github.com/FRCTeam2910/2025CompetitionRobot-Public/blob/main/src/main/java/org/frc2910/robot/subsystems/Superstructure.java) · [ArmPoseConstants.java](https://github.com/FRCTeam2910/2025CompetitionRobot-Public/blob/main/src/main/java/org/frc2910/robot/constants/ArmPoseConstants.java)

## Comparison

| | Ours | 1678 | 2910 | 6328 | 254 |
|---|---|---|---|---|---|
| Poses as data | Yes | Yes (named setpoints in inches) | Yes | Yes | Yes |
| Collision safety | None (all at once) | Wait-until clearance checks | In the state handlers | Safe edges only | Safe edges only |
| Chooses the order of moves | No | Hand-written per move | Hand-written per state | BFS (fewest steps) | A* (least time) |
| Difficulty to build | Very low | Low–medium | Medium | High | High |
| Fits our team next season? | Today | **Best next step** | Good later | Ambitious | Ambitious |

## What to adopt (ranked)

1. **Clearance checks (1678-style).** Define two or three named conditions, for example `elevatorAboveClearHeight()` and `shoulderInsideFrame()`. Then build each move as: if it's unsafe, go to a clear pose first, `waitUntil(atSetpoint)`, then the final pose. This fixes CODE_REVIEW item 6 with code students can read in one sitting.
2. **Wait on `atSetpoint()`, not timers,** so sequences adapt when a mechanism is slower.
3. **Wanted vs current state (2910-style)** once the robot has more states (algae, climb).
4. **A graph planner (6328/254-style)** as an off-season project for experienced students.

## Check yourself

1. Give an example of two safe poses where moving straight between them is unsafe on our robot.
2. What does 254's A* optimize that 6328's BFS doesn't?
3. Why is "wait until at setpoint" better than "wait 0.3 seconds"?
