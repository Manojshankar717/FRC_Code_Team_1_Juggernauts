// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot.commands;

import edu.wpi.first.wpilibj2.command.Command;
import frc.robot.subsystems.CANdleSubsystem;

/**
 * Template for the LED commands: execute() sets a color every loop while the command runs.
 * Each CANdle_*_Command follows this pattern with a different color, runs while its button is
 * held, and switches back to the default color when it ends. This one also runs while disabled.
 */
public class CANdleBaseCommand extends Command 

{
  /** Creates a new CANdle_Command. */
  CANdleSubsystem m_candle;
  public CANdleBaseCommand(CANdleSubsystem candle) 
  {
    // Use addRequirements() here to declare subsystem dependencies.
    this.m_candle = candle;
    addRequirements(candle);
  }

  // Called when the command is initially scheduled.
  @Override
  public void initialize() 
  {
    m_candle.CANdle_init();
  }

  // Called every time the scheduler runs while the command is scheduled.
  @Override
  public void execute() 
  {
    m_candle.CANdle_Default();
  }
  
  @Override
  public boolean runsWhenDisabled()
  {
    return true;
  }

  // Called once the command ends or is interrupted.
  @Override
  public void end(boolean interrupted) 
  {
    //m_candle.CANdle_off();
  }

  // Returns true when the command should end.
  @Override
  public boolean isFinished() 
  {
    return false;
  }
}
