// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot.subsystems;

import com.ctre.phoenix6.hardware.TalonFX;
import com.ctre.phoenix6.signals.NeutralModeValue;
import com.ctre.phoenix6.controls.DutyCycleOut;
import edu.wpi.first.wpilibj.smartdashboard.SmartDashboard;

import edu.wpi.first.wpilibj2.command.SubsystemBase;

/**
 * Climber: one TalonFX (CAN 35, "ChassisCAN" bus) driven open-loop (DutyCycleOut) from the
 * operator's right stick through ClimbStickCommand. Brake mode holds the robot up after the climb.
 *
 * <p>There is no current limit or travel limit in this code, so the operator must stop at the
 * end of travel (docs/CODE_REVIEW.md, item 5).
 */
public class ClimbSubsystem extends SubsystemBase 
{
  
  final TalonFX _ClimberTalonFX = new TalonFX(35,"ChassisCAN");
  final DutyCycleOut m_leftRequest = new DutyCycleOut(0.0);    
 
  public ClimbSubsystem() 
  {
    
    _ClimberTalonFX.setNeutralMode(NeutralModeValue.Brake);
              
   }
  
  /** Open-loop output from -1.0 to 1.0. */
  public void setClimbSpeed(double speed)
  {
    _ClimberTalonFX.setControl(m_leftRequest.withOutput(speed));
  }

  @Override
  public void periodic() 
  {

    SmartDashboard.putNumber("Climb Out Percent", _ClimberTalonFX.getDutyCycle().getValueAsDouble());
    SmartDashboard.putNumber("Climb Current", _ClimberTalonFX.getSupplyCurrent().getValueAsDouble());

  }
}
