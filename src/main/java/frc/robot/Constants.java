
package frc.robot;

import frc.robot.Constants.MechanismStates.ElevatorState;
import frc.robot.Constants.MechanismStates.ShoulderState;
import frc.robot.Constants.MechanismStates.WristState;

/**
 * Robot-wide constants and the arm state machine.
 *
 * <p><b>How the arm presets work:</b> each {@link RobotState} (for example Coral_L3) is one
 * elevator position + one shoulder position + one wrist position. An operator button asks
 * {@link frc.robot.subsystems.RobotHandler} for a RobotState, which sends each part to its
 * subsystem.
 *
 * <p><b>Units and sign conventions:</b>
 * <ul>
 *   <li>Elevator: motor rotations from the position at power-on. More negative = higher
 *       (the motor is mounted so that "up" is negative). L4 is -55.</li>
 *   <li>Shoulder: rotations of the shoulder joint, read through its CANcoder.</li>
 *   <li>Wrist: rotations of the wrist joint, read through its CANcoder (0.5 = half a turn).</li>
 * </ul>
 *
 * <p><b>Tuning a preset:</b> change only the number here, redeploy, and watch the
 * "Mechanisms" Shuffleboard tab, which shows desired vs actual position for each joint.
 */
public class Constants 

{

    // Gains for the PhotonVision strafe controller (VisionSubsystem). Only kP and kS are used
    // (non-zero); kS is the small push needed to overcome friction.
    public final class VisionConstants {
        public static final double kP = 0.05; // Adjust for better tuning
        public static final double kI = 0.00;
        public static final double kD = 0.000;
        public static final double kS = 0.1;
        public static final double kV = 0.0;
        public static final double kA = 0.0;
        public static final double angleTolerance = 1.0; // Degrees
        //public static double k = 0.0394;
    }


// Named arm presets: each entry is (elevator, shoulder, wrist).
// The Algae and Climb presets are placeholders and are not bound to any button yet.
public enum RobotState {
    Home(ElevatorState.Home, ShoulderState.Home, WristState.Home),
    Coral_Intake(ElevatorState.CI, ShoulderState.CI, WristState.CI),
    Coral_L1(ElevatorState.CL1, ShoulderState.CL1, WristState.CL1),
    Coral_L2(ElevatorState.CL2, ShoulderState.CL2, WristState.CL2),
    Coral_L3(ElevatorState.CL3, ShoulderState.CL3, WristState.CL3),
    Coral_L4(ElevatorState.CL4, ShoulderState.CL4, WristState.CL4),
    Algae_Intake(ElevatorState.AI, ShoulderState.AI, WristState.AI),
    Algae_L2(ElevatorState.AL2, ShoulderState.AL2, WristState.AL2),
    Algae_L3(ElevatorState.AL3, ShoulderState.AL3, WristState.AL3),
    Algae_Processor(ElevatorState.AP, ShoulderState.AP, WristState.AP),
    Algae_Net(ElevatorState.AN, ShoulderState.AN, WristState.AN),
    Climb(ElevatorState.Climb, ShoulderState.Climb, WristState.Climb);

    // Each preset stores the three joint targets it is made of.
    private final ElevatorState elevatorState;
    private final ShoulderState shoulderState;
    private final WristState wristState;

    RobotState(ElevatorState elevatorState, ShoulderState shoulderState, WristState wristState) {
      this.elevatorState = elevatorState;
      this.shoulderState = shoulderState;
      this.wristState = wristState;
    }

    public ElevatorState getElevatorState() {
      return this.elevatorState;
    }

    public ShoulderState getShoulderState() {
      return this.shoulderState;
    }

    public WristState getWristState() {
      return this.wristState;
    }
  }

  // Per-joint positions. Short names: CI = coral intake, CL1-CL4 = coral levels,
  // AI / AL2 / AL3 / AP / AN = algae intake / levels / processor / net.
  // SCOREL2-4 are used only during the scoring sequence (commands/Score.java).
  public static class MechanismStates {
    public enum ShoulderState {
      Home(0.1185),
      CI(0.0715),
      CL1(0.3149),
      CL2(0.22),
      CL3(0.22),
      CL4(0.22),
      AI(0.1185),
      AL2(0.1185),
      AL3(0.1185),
      AP(0.1185),
      AN(0.1185),
      Climb(0.4000),
      SCOREL2(0.30),
      SCOREL3(0.30),
      SCOREL4(0.30);

      private final double value;

      ShoulderState(double value) {
        this.value = value;
      }

      public double getValue() {
        return value;
      }
    }

    public enum WristState {
      Home(0.5),
      CI(0.75),
      CL1(0.25),
      CL2(0.5),
      CL3(0.5),
      CL4(0.5),
      AI(0.5),
      AL2(0.5),
      AL3(0.5),
      AP(0.5),
      AN(0.5),
      Climb(0.5);


      private final double value;

      WristState(double value) {
        this.value = value;
      }

      public double getValue() {
        return value;
      }
    }

    // Elevator positions in motor rotations; more negative = higher. The SCORE positions lower
    // the elevator slightly after the coral is released (commands/Score.java).
    public enum ElevatorState {
      Home(-2.0),
      CI(-8.5),
      CL1(-11.0),
      CL2(-14.0),
      CL3(-27.0),
      CL4(-55.0),
      AI(0),
      AL2(0),
      AL3(0),
      AP(0),
      AN(0),
      Climb(0),
      SCOREL2(-8.0),
      SCOREL3(-12.0),
      SCOREL4(-41.0);

      private final double value;

      ElevatorState(double value) {
        this.value = value;
      }

      public double getValue() {
        return value;
      }
    }
  }
    


}

