// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot.subsystems;

import org.photonvision.PhotonCamera;
import org.photonvision.targeting.PhotonTrackedTarget;

import edu.wpi.first.math.controller.PIDController;
import edu.wpi.first.math.controller.SimpleMotorFeedforward;
import edu.wpi.first.wpilibj.smartdashboard.SmartDashboard;
import edu.wpi.first.wpilibj2.command.SubsystemBase;
import frc.robot.Constants.VisionConstants;

/**
 * PhotonVision camera ("FrontCenter") that sees the reef AprilTags and turns the tag's
 * left/right angle (yaw) into a sideways strafe speed for lining up.
 *
 * <p>periodic() refreshes the best visible tag every loop. getStrafeSpeedWithOffset() runs a PID
 * on the yaw angle and enforces a minimum speed of 0.1, so the robot doesn't stall just short of
 * the target.
 */
public class VisionSubsystem extends SubsystemBase 
{
    private final PhotonCamera camera;
    private PhotonTrackedTarget bestTarget;
    private final PIDController strafePID;
    private final SimpleMotorFeedforward strafeFeedforward;

      
    public VisionSubsystem(String FrontCenter) {
        camera = new PhotonCamera(FrontCenter);

        strafePID = new PIDController(VisionConstants.kP, VisionConstants.kI, VisionConstants.kD);
        strafePID.setTolerance(VisionConstants.angleTolerance);

        strafeFeedforward = new SimpleMotorFeedforward(VisionConstants.kS, VisionConstants.kV, VisionConstants.kA);

    }

    public boolean hasValidTarget() {
        return bestTarget != null;
    }

    public boolean isAligned() {
        return hasValidTarget() && strafePID.atSetpoint();
    }


    public double getStrafeSpeedWithOffset(double targetYawDegrees) { 
        var result = camera.getLatestResult();
        if (result.hasTargets()) {
            bestTarget = result.getBestTarget();
    
            double yawError = bestTarget.getYaw(); // Use angle instead of X position
        // The "targetYawDegrees" argument is used here as a target ANGLE in degrees (the same units as
        // yawError), despite its name. See docs/CODE_REVIEW.md, item 9.
        double pidOutput = strafePID.calculate(yawError, targetYawDegrees);
        double desiredVelocity = strafePID.getVelocityError();
        double feedforwardOutput = strafeFeedforward.calculate(desiredVelocity);
        double strafeSpeed = pidOutput + feedforwardOutput;

        // Minimum speed: never command less than 0.1, so friction can't stop the robot short.
        if (Math.abs(strafeSpeed) < 0.1) {
            strafeSpeed = Math.signum(strafeSpeed) * 0.1;
        }

        // These prints run every loop (50 times a second). Turn them off for competition to avoid
        // loop overruns (docs/CODE_REVIEW.md, item 10).
        // Debugging prints
        SmartDashboard.putNumber("Vision/Yaw Error", yawError);
        SmartDashboard.putNumber("Vision/PID Output", pidOutput);
        SmartDashboard.putNumber("Vision/Desired Velocity", desiredVelocity);
        SmartDashboard.putNumber("Vision/Feedforward Output", feedforwardOutput);
        SmartDashboard.putNumber("Vision/Final Strafe Speed", strafeSpeed);

        return strafeSpeed;
    } else {
        SmartDashboard.putBoolean("Vision/Has Target", false);
    }
    return 0.0;
}

    @Override
    public void periodic() {
        var result = camera.getLatestResult();
        bestTarget = result.hasTargets() ? result.getBestTarget() : null;
        
       
    }
}

