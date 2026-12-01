# Drive team cheat sheet (2025 robot)

One page. Print it, laminate it, tape it to the Driver Station cart.

## Driver: controller on port 0

```
        LB: reset heading                       RB: (none)
        LT: slow mode (hold)                    RT: gripper IN (hold)

   Left stick:  drive (field-centric)       Y: (SysId with Back/Start only)
                                         X: align LEFT   B: align RIGHT   (hold)
   D-pad: creep 0.5 m/s                     A: lock wheels (hold)
          (robot-centric)
   Right stick X: rotate

   BACK / START:  DO NOT PRESS IN A MATCH. They start an automatic drive routine.
```

## Operator: controller on port 1

```
        LB: (none)                              RB: CORAL INTAKE position
        LT: gripper IN (hold)                   RT: gripper OUT (hold)

   START: HOME                               Y: arm to L3
                                         X: arm to L2      B: arm to L4
   D-pad (score):   up = L3                  A: arm to L1
                    right = L4
                    down = L1
                    left = L2
   Right stick CLICK, then right stick up/down: CLIMB
```

**Scoring is two presses:** first the face button (move the arm to the level), then the matching D-pad direction (score at that level). The D-pad sequence assumes the arm is already there.

## LED colors

| Color | Means |
|---|---|
| Yellow | Idle (default) |
| Red | Driver aligning LEFT |
| Orange | Driver aligning RIGHT |
| White | Operator intaking |
| Green | Gripper running from a trigger |
| Blue | Climber control active |

## Before the match (30-second check)

1. Controllers in the right ports: **0 = driver, 1 = operator**.
2. Correct auto selected; robot placed exactly at the path start.
3. Elevator fully down at power-on.
4. LEDs yellow, "Mechanisms" tab shows every joint ready.
5. Driver points the robot away and presses **LB** if the heading looks wrong once teleop starts.

## If something goes wrong

- **Disable first** (space bar on the Driver Station). Enter = emergency stop.
- Robot driving by itself? Someone probably pressed Back or Start. The sticks **won't** take over: hold **A** (lock wheels), press a **D-pad** direction, or disable.
- Arm not moving? Check that the "Ready" values change on the dashboard; if not, report it after the match with the **"Bug found at competition"** issue template.

Full controls and reasons: comment at the top of `RobotContainer.java`. Full checklist: [PIT_SAFETY_CHECKLIST.md](PIT_SAFETY_CHECKLIST.md).
