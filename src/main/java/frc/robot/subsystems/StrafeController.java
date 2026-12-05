package frc.robot.subsystems;

import edu.wpi.first.math.controller.PIDController;
import edu.wpi.first.math.controller.SimpleMotorFeedforward;
import frc.robot.Constants.VisionConstants;

/** Camera-free strafe control: PID on the yaw angle plus a minimum speed. */
public class StrafeController {
    private final PIDController strafePID;
    private final SimpleMotorFeedforward strafeFeedforward;

    public StrafeController() {
        strafePID = new PIDController(VisionConstants.kP, VisionConstants.kI, VisionConstants.kD);
        strafePID.setTolerance(VisionConstants.angleTolerance);
        strafeFeedforward = new SimpleMotorFeedforward(VisionConstants.kS, VisionConstants.kV, VisionConstants.kA);
    }

    public double calculate(double yawDegrees, double targetYawDegrees) {
        double pidOutput = strafePID.calculate(yawDegrees, targetYawDegrees);
        double desiredVelocity = strafePID.getVelocityError();
        double feedforwardOutput = strafeFeedforward.calculate(desiredVelocity);
        double strafeSpeed = pidOutput + feedforwardOutput;

        // Minimum speed: never command less than 0.1, so friction can't stop the robot short.
        if (Math.abs(strafeSpeed) < 0.1) {
            strafeSpeed = Math.signum(strafeSpeed) * 0.1;
        }
        return strafeSpeed;
    }

    public boolean atSetpoint() {
        return strafePID.atSetpoint();
    }
}
