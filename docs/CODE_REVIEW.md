# Code review notes (2025 robot code)

A review of the 2025 competition code, done while documenting it. Nothing here has been changed in the code yet: every fix should be made by a student, tested on the robot (wheels off the ground or mechanism on blocks first), and merged through a pull request.

Each item says **what**, **why it matters**, and **how to fix it**. Items marked *verify* need a check on the real robot or in Phoenix Tuner X before you trust the conclusion.

## Priority 1: Safety (fix before the next time the robot is enabled near people)

### 1. Back / Start buttons on the driver controller start SysId and drive the robot
`RobotContainer.java`: `joystick.button(7).onTrue(...)` and `joystick.button(8).onTrue(...)`.
- **Why:** a single accidental press of Back or Start during a match starts a SysId quasistatic routine. It ramps up voltage and drives the robot on its own, and it keeps running until another drivetrain command (A, X, B or the D-pad) interrupts it. The normal drive command doesn't resume until then.
- **Fix:** remove these two bindings from competition code. If you need SysId, only allow it in Test mode, for example `joystick.back().and(joystick.y()).and(DriverStation::isTest)`.

### 2. Brake mode on the elevator and shoulder is probably overwritten (*verify*)
`ElevatorSubsystem` constructor: `setNeutralMode(Brake)` runs first, then `apply(new TalonFXConfiguration with only voltage set)`. `ShoulderSubsystem`: `apply(new TalonFXConfiguration())` resets everything.
- **Why:** in Phoenix 6, applying a full `TalonFXConfiguration` writes every setting, and anything you didn't set goes back to its default. The default neutral mode is Coast. If the motors are in Coast, the elevator and arm can drop when the robot is disabled at the end of a match.
- **Verify:** open Phoenix Tuner X, select motors 15, 16 and 18, and check *Neutral Mode* in the config tab while the robot code is running.
- **Fix:** do what `WristSubsystem` already does. Build ONE `TalonFXConfiguration`, set everything in it (`MotorOutput.NeutralMode = Brake`, voltage, current limits, feedback, Slot0), and apply it once.

### 3. The shoulder's 5 V and 40 A limits are erased
`ShoulderSubsystem`: `m_shoulder.getConfigurator().apply(new TalonFXConfiguration());`
- **Why:** this line resets the motor to factory defaults right after the voltage, torque and current limits are set. Only feedback, inversion and PID are re-applied, so the shoulder runs with much higher limits than intended. With kP = 35 that means a much more violent arm.
- **Fix:** same as item 2: one configuration object, applied once.

### 4. The elevator zeroes wherever it is at power-on, with no soft limits
`ElevatorSubsystem`: `m_elevator.setPosition(0)` in the constructor.
- **Why:** if the robot is powered on (or code restarts) with the elevator raised, every preset is shifted by that amount, and L4 can drive the carriage into its hard stop.
- **Fix:** use the limit switch on DIO 0 (already declared) to re-zero when the elevator reaches the bottom, and add software limits in the TalonFX config: `SoftwareLimitSwitch.ForwardSoftLimitEnable / ReverseSoftLimitEnable` with thresholds just inside the real travel.

### 5. The climber has no current limit or travel limit in code
`ClimbSubsystem`.
- **Why:** the operator can drive the climber past the end of its travel at full power.
- **Fix:** add a stator current limit and software limits, as in item 4. Consider limiting climb speed until the last 20 seconds of the match.

### 6. All three arm joints move at the same time
`RobotHandler.request()`.
- **Why:** depending on the start and end presets, the gripper can swing through the robot frame or the elevator while the elevator is moving.
- **Fix:** the commented-out code at the bottom of `RobotHandler` already has the idea: going up, move the elevator first; going down, move the wrist first. Better still, wait on `atSetpoint()` instead of fixed times.

## Priority 2: Reliability (things that can cost a match)

### 7. The gripper's "stop when holding a game piece" never triggers
`GripperCommand` and `AutoLoadCoralCommand` stop when current is above 80 A, but `GripperSubsystem` limits stator current to 80 A.
- **Fix:** use a threshold below the limit (measure it: watch "Gripper Stator Current" while holding a coral, roughly 40–60 A) and a `Debouncer` so a short spike doesn't stop it.

### 8. The auto-align commands rarely finish on their own
`AimAtTagCommandLeft/Right`, `AutoAimReefLeft`: `isFinished()` waits for speed < 0.02, but `VisionSubsystem` never commands less than 0.1.
- **Why:** fine for hold-to-align buttons, but in an autonomous routine the command would hang.
- **Fix:** finish on `strafePID.atSetpoint()` instead, and add `.withTimeout(...)` whenever it is used in an auto.

### 9. Vision units are mixed up
`VisionSubsystem.getStrafeSpeedWithOffset(offsetMeters)`: the setpoint is named in meters but compared with yaw in degrees. The feedforward is also fed the PID's *velocity error*, not a desired velocity.
- **Fix:** rename the parameter to `targetYawDegrees`, and replace the feedforward with a simple `kS * Math.signum(pidOutput)`.

### 10. Debug prints run 50 times a second
`VisionSubsystem` prints five lines every loop while aligning.
- **Why:** console printing is slow and can cause loop overruns ("Loop time of 0.02s overrun") exactly when the robot is aligning.
- **Fix:** use `SmartDashboard.putNumber(...)` or remove the prints.

### 11. RobotHandler records the wrong "requested state" at startup
`RobotHandler.request()`: `requestedState = state;` runs when the command is built (once per button binding), so `getState()` reports Coral_L4 before any button is pressed.
- **Fix:** delete that line. The last step of the command already sets it at the right time.

### 12. Score direction check
`Score.java` releases coral with gripper power +0.3, the same sign as intake (+0.5 in `RobotContainer`).
- **Verify:** if the coral passes straight through the gripper this is correct. If not, it should be negative. Write down which one it is in a comment.

### 12b. The `Blue3` auto silently skips its scoring step
`autos/Blue3.auto` calls the named command `AutoScoreLevel3`, but its registration is commented out in `RobotContainer`. PathPlanner treats an unknown name as "do nothing", so the robot drives forward and back without scoring.
- **Fix:** register the command again, or remove it from the auto. See [AUTONOMOUS.md](AUTONOMOUS.md).

### 12c. `Tests.path` is ignored
`src/main/deploy/pathplanner/Tests.path` is outside the `paths/` folder and uses an old PathPlanner file format, so it never loads.
- **Fix:** delete it, or re-create the path in the PathPlanner app.

## Priority 3: Clean-up (makes the code easier to learn from)

13. **Unused setpoints in `RobotContainer`** (ElevatorL1–L4, ShoulderL1–L4, Wrist*) conflict with `Constants` (ElevatorL4 is -79 there, -55 in Constants). Delete them so there is one source of truth.
14. **Large commented-out blocks** in the subsystems: git history keeps old code, so delete them.
15. **Nine near-identical CANdle command classes** could be one: `m_Candle.startEnd(() -> m_Candle.CANdle_Red(), () -> m_Candle.CANdle_Default())`.
16. **`AimAtTagCommandLeft` and `AimAtTagCommandRight` are the same class** with a different offset: keep one.
17. **`drive()` and `stop()` create a new `SwerveRequest` every loop**: create them once as fields and reuse them (the same pattern `RobotContainer` already uses).
18. **Magic numbers:** move the 0.1 setpoint tolerance, CAN IDs and gear ratios into `Constants`.
19. **Copy-paste comments:** the wrist CANcoder comment says ID 19 (it is 41); the gripper brake comment says "shoulder"; the elevator `kG` comment says "velocity term".
20. **`CANdleSubsystem.periodic()` re-sends the animation every loop**: only send it when the color changes, to save CAN bandwidth.
21. **Unused fields and imports:** `DigitalInput`, `AnalogInput`, `hasResetHome`, `positionSetPoint`, `MotionMagicVoltage` in the elevator, and others.

## What is already done well (keep doing this)

- **The arm state machine** (`Constants.RobotState` + `request()` / `periodic()`) is easy to tune and easy to explain.
- **FusedCANcoder** on the shoulder and wrist means no homing is needed for those joints.
- **`WristSubsystem` configures its motor in a single call**: use it as the template.
- **Current limits** on the elevator and gripper.
- **LED feedback** gives the drive team instant information without looking at a screen.

## Suggested workflow for fixing these

1. Pick one item and create a branch: `fix/elevator-brake-mode`.
2. Make the change and build (`./gradlew build`).
3. Test on the robot with the mechanism on blocks, then at low speed.
4. Open a pull request; a second person reviews it before it is merged into `main`.
