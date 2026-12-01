# Pit and safety checklist

Use this before enabling the robot anywhere near people: in the shop, in the pit and on the practice field. The robot is a heavy machine with fast-moving mechanisms, and most injuries happen when someone assumes it is disabled.

## Every time before you enable

- [ ] Say **"Enabling!"** out loud and wait for everyone near the robot to step back.
- [ ] The person at the Driver Station keeps a hand by the **space bar** (disable) the whole time. **Enter** is emergency stop.
- [ ] Nobody has hands inside the elevator, arm or gripper travel.
- [ ] Controllers are plugged into the right ports: **0 = driver, 1 = operator** (check the Driver Station USB tab).

## After every deploy

- [ ] "Robot Code" is green in the Driver Station.
- [ ] No red devices in Phoenix Tuner X (a missing CAN device usually means a loose wire; check `HARDWARE_MAP.md`).
- [ ] The elevator was fully down when the code started (it zeroes itself at power-on).
- [ ] Test each mechanism once at low speed: drive, elevator, shoulder, wrist, gripper, climber.

## Before every match

**Mechanical / electrical**
- [ ] Battery fully charged (above 12.5 V at rest) and strapped down.
- [ ] Battery leads, main breaker and CAN connectors tight. Give each wire a gentle tug.
- [ ] Bumpers on and the right color for the alliance.
- [ ] Nothing loose: check bolts on the elevator, arm and swerve modules.

**Software**
- [ ] Correct auto selected in "Auto Mode", matching the starting position (`AUTONOMOUS.md`).
- [ ] Field-centric heading: the robot is placed facing the right direction (or reset with the driver's left bumper once teleop starts).
- [ ] Shuffleboard "Mechanisms" tab shows every joint "Ready" at Home.
- [ ] LEDs are yellow (default), so the LED subsystem and CAN bus are alive.

**Drive team**
- [ ] Driver and operator know which buttons are dangerous: driver **Back / Start** start a SysId routine that drives the robot by itself (`CODE_REVIEW.md`, item 1). Don't press them in a match.

## After every match

- [ ] Write down anything strange the robot did, even if it "fixed itself". Open a GitHub issue with the **"Bug found at competition"** template before the next match if you can.
- [ ] Check the Driver Station log for brownouts or loop overruns.
- [ ] Swap the battery.

## If something goes wrong on the field

1. **Disable first, think second.** The drive team can disable from the Driver Station at any time.
2. Don't reach into the robot until it is disabled and someone confirms it.
3. After the match, reproduce the problem in the pit with the robot on blocks before changing any code.
