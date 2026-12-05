package frc.robot.subsystems;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class StrafeControllerTest {

  @Test
  void farFromTargetIsNotAtSetpoint() {
    StrafeController controller = new StrafeController();
    controller.calculate(10.0, 0.0);
    assertFalse(controller.atSetpoint());
  }

  @Test
  void insideToleranceIsAtSetpoint() {
    StrafeController controller = new StrafeController();
    controller.calculate(0.5, 0.0);
    assertTrue(controller.atSetpoint());
  }

  @Test
  void nonZeroTargetIsUsed() {
    StrafeController controller = new StrafeController();
    controller.calculate(17.5, 17.0);
    assertTrue(controller.atSetpoint());
  }

  @Test
  void speedNeverDropsBelowMinimum() {
    // The old isFinished() waited for speed below 0.02, which could never happen
    // because the minimum speed is 0.1.
    StrafeController controller = new StrafeController();
    double speed = controller.calculate(0.5, 0.0);
    assertTrue(Math.abs(speed) >= 0.1);
  }
}
