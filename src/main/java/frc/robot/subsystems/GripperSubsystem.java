// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot.subsystems;

import com.ctre.phoenix6.hardware.TalonFX;
import com.ctre.phoenix6.configs.CurrentLimitsConfigs;
import com.ctre.phoenix6.signals.NeutralModeValue;
import edu.wpi.first.wpilibj.smartdashboard.SmartDashboard;
import edu.wpi.first.wpilibj2.command.SubsystemBase;

/**
 * Gripper: two TalonFX motors (CAN 25 leader, CAN 26 follower) that intake and release coral.
 * In RobotContainer, positive power (0.5) is used for intake and negative (-0.5) for eject.
 * Stator current is limited to 80 A to protect the motors and the game piece.
 */
public class GripperSubsystem extends SubsystemBase 
{
   
final TalonFX _GripperTalonFX = new TalonFX(25);
final TalonFX _GripperTalonFX2 = new TalonFX(26);
    
	 
public GripperSubsystem() 
  {
    configureMotor();
    _GripperTalonFX.setNeutralMode(NeutralModeValue.Brake);
    _GripperTalonFX2.setNeutralMode(NeutralModeValue.Brake);  
    // Motor 26 copies motor 25 in the same direction (opposed = false).
    _GripperTalonFX2.setControl(new com.ctre.phoenix6.controls.Follower(25, false));
    
            
   }
  
public void configureMotor()
  {
  CurrentLimitsConfigs currentLimits = new CurrentLimitsConfigs();
     currentLimits.StatorCurrentLimit = 80;
     currentLimits.StatorCurrentLimitEnable = true;     
     _GripperTalonFX.getConfigurator().apply(currentLimits);
     _GripperTalonFX2.getConfigurator().apply(currentLimits);


  }

/** Open-loop output from -1.0 to 1.0. The follower copies it automatically. */
public void setGripperSpeed(double speed)
  {
    _GripperTalonFX.set(speed);
  }
    
/** Motor current in amps. It rises sharply when a game piece is held and the rollers stall. */
public double getStatorCurrent()
   {
    return _GripperTalonFX.getStatorCurrent().getValueAsDouble(); 
   }


// Set shoulder to brake mode
public void setGripperBrake() 
{
  _GripperTalonFX.setNeutralMode(NeutralModeValue.Brake);   
  _GripperTalonFX2.setNeutralMode(NeutralModeValue.Brake);  
}




  @Override
  public void periodic() 
  {
    SmartDashboard.putNumber("Gripper Out Percent", _GripperTalonFX.getDutyCycle().getValueAsDouble());
    SmartDashboard.putNumber("Gripper Stator Current", _GripperTalonFX.getStatorCurrent().getValueAsDouble());
  }
}
