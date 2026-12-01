package frc.robot;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import frc.robot.Constants.MechanismStates.ElevatorState;
import frc.robot.Constants.MechanismStates.ShoulderState;
import frc.robot.Constants.MechanismStates.WristState;
import frc.robot.Constants.RobotState;
import org.junit.jupiter.api.Test;

/**
 * Sanity checks for the arm presets in {@link Constants}.
 *
 * <p>These tests run on a laptop and on GitHub (no robot needed). They catch typos in preset
 * numbers, like a missing minus sign, before the code is ever deployed. A wrong sign on an
 * elevator preset would drive the carriage the wrong way at full speed.
 *
 * <p>Conventions being checked (see Constants.java): elevator positions are motor rotations
 * where more negative means higher; shoulder and wrist positions are joint rotations.
 *
 * <p>If you change a preset on purpose and a test fails, update the limit here in the same pull
 * request and explain why in the commit message.
 */
class ConstantsTest {

  /** Highest elevator preset we use (Coral L4). Nothing should command above it. */
  private static final double ELEVATOR_TOP = ElevatorState.CL4.getValue();

  /** The elevator zeroes at the bottom, so no preset should be below 0 (positive). */
  private static final double ELEVATOR_BOTTOM = 0.0;

  /** The wrist CANcoder wraps at 0.875 (discontinuity point), so presets must stay in [-0.125, 0.875). */
  private static final double WRIST_MIN = -0.125;
  private static final double WRIST_MAX = 0.875;

  /** The shoulder works within half a turn in practice; anything outside is almost certainly a typo. */
  private static final double SHOULDER_MIN = 0.0;
  private static final double SHOULDER_MAX = 0.5;

  @Test
  void everyRobotStateHasAllThreeJoints() {
    for (RobotState state : RobotState.values()) {
      assertNotNull(state.getElevatorState(), state + " has no elevator position");
      assertNotNull(state.getShoulderState(), state + " has no shoulder position");
      assertNotNull(state.getWristState(), state + " has no wrist position");
    }
  }

  @Test
  void elevatorPresetsStayWithinTravel() {
    for (ElevatorState state : ElevatorState.values()) {
      double v = state.getValue();
      assertTrue(v <= ELEVATOR_BOTTOM,
          "Elevator " + state + " = " + v + " is below the bottom (positive). Missing minus sign?");
      assertTrue(v >= ELEVATOR_TOP,
          "Elevator " + state + " = " + v + " is higher than L4 (" + ELEVATOR_TOP + ")");
    }
  }

  @Test
  void coralLevelsGetHigherFromL1ToL4() {
    // More negative = higher, so each level must be strictly more negative than the one below.
    assertTrue(ElevatorState.CL1.getValue() > ElevatorState.CL2.getValue(), "L2 must be above L1");
    assertTrue(ElevatorState.CL2.getValue() > ElevatorState.CL3.getValue(), "L3 must be above L2");
    assertTrue(ElevatorState.CL3.getValue() > ElevatorState.CL4.getValue(), "L4 must be above L3");
  }

  @Test
  void scoreDropMovesElevatorDown() {
    // The Score command lowers the elevator after releasing coral, so each SCORE position must be
    // lower (less negative) than its level, and still above the bottom.
    assertTrue(ElevatorState.SCOREL2.getValue() > ElevatorState.CL2.getValue(), "SCOREL2 must be below CL2");
    assertTrue(ElevatorState.SCOREL3.getValue() > ElevatorState.CL3.getValue(), "SCOREL3 must be below CL3");
    assertTrue(ElevatorState.SCOREL4.getValue() > ElevatorState.CL4.getValue(), "SCOREL4 must be below CL4");
  }

  @Test
  void wristPresetsStayInsideTheEncoderRange() {
    for (WristState state : WristState.values()) {
      double v = state.getValue();
      assertTrue(v >= WRIST_MIN && v < WRIST_MAX,
          "Wrist " + state + " = " + v + " crosses the CANcoder wrap point (0.875)");
    }
  }

  @Test
  void shoulderPresetsAreReasonable() {
    for (ShoulderState state : ShoulderState.values()) {
      double v = state.getValue();
      assertTrue(v >= SHOULDER_MIN && v <= SHOULDER_MAX,
          "Shoulder " + state + " = " + v + " is outside [0, 0.5] rotations. Typo?");
    }
  }
}
