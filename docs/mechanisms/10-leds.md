# 10. LEDs

## What it does on the field

Tells the drive team, the human player and the pit what the robot is doing, without anyone looking at a screen. Good LEDs answer one question at a glance: "can I go now?"

## How our code does it

Files: `subsystems/CANdleSubsystem.java`, nine `commands/CANdle_*` classes

| Piece | What it does |
|---|---|
| `CANdle(36, "ChassisCAN")`, 150 LEDs, RGB strip | Hardware. |
| Color methods (`CANdle_Red()`, ...) | Only *choose* an animation (`StrobeAnimation`, `LarsonAnimation`...). |
| `periodic()` | Sends the chosen animation to the CANdle **every loop**. |
| Color commands | Each one sets a color while its button is held and returns to the default (yellow) when it ends. |
| Bindings | Same button bound twice: once to the action, once to the color command. |

| Color | Meaning |
|---|---|
| Yellow | Default / idle |
| Red / orange | Aligning to the left / right branch |
| White | Operator intake |
| Green | Gripper running from a trigger |
| Blue | Climber control active |

## Why it works, and its limits

**LEDs follow buttons, not robot state.** Green means "a trigger is held", not "we have a coral". The driver still has to guess whether the intake worked.

**The "two bindings per button" pattern** keeps actions and colors separate, which is simple, but every new action needs a second binding and a new class, and when two buttons are held, whichever color command started last wins.

**Every loop, a CAN message.** Re-sending the animation 50 times a second uses CAN bandwidth for no change. Sending only when the color changes is free performance.

## How elite teams do it

| Team | Approach | Link |
|---|---|---|
| **6328** | One `Leds` class with **boolean state flags** set by the rest of the robot: `coralGrabbed`, `algaeGrabbed`, `autoScoring`, `endgameAlert`, `lowBatteryAlert`, `visionDisconnected`, `superstructureEstopped`, and more. Each loop, the highest-priority true flag picks the pattern. Driven by the roboRIO's `AddressableLED`, with a `Notifier`. | [Leds.java](https://github.com/Mechanical-Advantage/RobotCode2025Public/tree/main/src/main/java/org/littletonrobotics/frc2025/subsystems/leds) |
| **254** | `LedSubsystem` + `LedState` + an IO layer (`LedIOHardware`), with a `LedFactory` for commands. | [led/](https://github.com/Team254/FRC-2025-Public/tree/main/src/main/java/com/team254/frc2025/subsystems/led) |
| **1678** | `LEDs` subsystem with its own constants file, and an `LightsIOSim` for simulation. | [LEDs/](https://github.com/frc1678/C2025-Public/tree/main/src/main/java/frc/robot/subsystems/LEDs) |
| **2910** | `LEDSubsystem` over `LEDIO` with a **CANdle** implementation (like ours), plus a reusable `TimedFlashLEDCommand`. | [led/](https://github.com/FRCTeam2910/2025CompetitionRobot-Public/tree/main/src/main/java/org/frc2910/robot/subsystems/led) |

**What stands out:** 6328's LEDs show **robot state** (have coral, aligned, low battery, vision disconnected) in **priority order**. Their list doubles as a list of things a drive team needs to know mid-match, and some of those are faults that would otherwise be invisible, like a disconnected camera or a low battery.

## What to adopt (ranked)

| Idea | From | Value | Effort |
|---|---|---|---|
| Show **state**: "have coral" (needs the gripper sensor), "aligned", "climb done" | 6328 | High | Low–medium |
| Priority-ordered state flags in one place, instead of nine command classes | 6328 | Medium (and fixes CODE_REVIEW item 15) | Medium |
| Fault colors: low battery, camera disconnected, arm not homed | 6328 | Medium | Low |
| Send to the CANdle only when the animation changes | — | Low–medium | Low |

## Check yourself

1. What does a green LED mean on our robot today, and what would be more useful for the driver?
2. If the driver holds X while the operator holds the left trigger, which color shows, and why?
3. Name two faults that would be worth showing on the LEDs.
