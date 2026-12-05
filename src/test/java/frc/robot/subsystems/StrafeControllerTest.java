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

  // TODO: write the next tests (see below)
}
