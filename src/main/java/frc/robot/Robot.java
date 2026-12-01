// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot;


import edu.wpi.first.wpilibj.TimedRobot;
import edu.wpi.first.wpilibj.Timer;
import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.CommandScheduler;

import org.opencv.core.Mat;
import org.opencv.core.Point;
import org.opencv.core.Scalar;
import org.opencv.imgproc.Imgproc;

import edu.wpi.first.cameraserver.CameraServer;
import edu.wpi.first.cscore.CvSink;
import edu.wpi.first.cscore.CvSource;
import edu.wpi.first.cscore.UsbCamera;

import frc.robot.subsystems.ElevatorSubsystem;
import frc.robot.subsystems.ShoulderSubsystem;
import frc.robot.subsystems.WristSubsystem;
import frc.robot.subsystems.GripperSubsystem;


/**
 * Robot lifecycle (TimedRobot). The roboRIO calls these methods on a 20 ms loop.
 *
 * <ul>
 *   <li>robotPeriodic() runs in every mode and drives the CommandScheduler, which runs every
 *       subsystem's periodic() and every scheduled command.</li>
 *   <li>autonomousInit() schedules the auto picked on the dashboard ("Auto Mode").</li>
 *   <li>teleopInit() cancels the auto so the drivers get control.</li>
 * </ul>
 *
 * <p>The instance initializer block below builds RobotContainer (all subsystems and button
 * bindings) and starts a USB driver-camera stream on a background thread.
 */
public class Robot extends TimedRobot 
{

  Thread m_visionThread;
  private static Robot   instance;
  private        Command m_autonomousCommand;

  private final RobotContainer m_robotContainer;
  
  private Timer disabledTimer;
  private ElevatorSubsystem ElevatorSubsystem;
  private ShoulderSubsystem ShoulderSubsystem;
  private WristSubsystem WristSubsystem;
  private GripperSubsystem GripperSubsystem;



  public Robot() 
    { 
      instance = this;
    }
  
    public static Robot getInstance()
    {
      return instance;
    }
  
    
  {

    // Instance initializer: runs when Robot is constructed, before any mode starts.
    // Creating RobotContainer creates every subsystem and binds every button.
    m_robotContainer = new RobotContainer();
    disabledTimer = new Timer();

// Driver camera: streams a USB camera at 320x240, 15 fps to the dashboard.
// This is NOT the PhotonVision camera used for auto-align (see VisionSubsystem).
// The rectangle drawn below is only a visual overlay; (100,100)-(400,400) extends past the
// 320x240 frame, so only part of it shows.
m_visionThread =
        new Thread(
            () -> {
              // Get the UsbCamera from CameraServer
              UsbCamera camera = CameraServer.startAutomaticCapture();
              camera.setFPS(15);
              // Set the resolution
              camera.setResolution(320, 240);

              // Get a CvSink. This will capture Mats from the camera
              CvSink cvSink = CameraServer.getVideo();
              // Setup a CvSource. This will send images back to the Dashboard
              CvSource outputStream = CameraServer.putVideo("Rectangle", 320, 240);

              // Mats are very memory expensive. Lets reuse this Mat.
              Mat mat = new Mat();

              // This cannot be 'true'. The program will never exit if it is. This
              // lets the robot stop this thread when restarting robot code or
              // deploying.
              while (!Thread.interrupted()) {
                // Tell the CvSink to grab a frame from the camera and put it
                // in the source mat.  If there is an error notify the output.
                if (cvSink.grabFrame(mat) == 0) {
                  // Send the output the error.
                  outputStream.notifyError(cvSink.getError());
                  // skip the rest of the current iteration
                  continue;
                }
                // Put a rectangle on the image
                Imgproc.rectangle(
                    mat, new Point(100, 100), new Point(400, 400), new Scalar(255, 255, 255), 5);
                // Give the output stream a new image to display
                outputStream.putFrame(mat);
              }
            });
            m_visionThread.setDaemon(true);
            m_visionThread.start();



  }

  // Runs every 20 ms in every mode. Without this call, no command and no subsystem
  // periodic() would ever run.
  @Override
  public void robotPeriodic() 
  {
    CommandScheduler.getInstance().run(); 
    //m_robotContainer.getShoulderLink();
    // m_robotContainer.checkAndUpdateBindings();
    
  }

  @Override
  public void disabledInit() 
  {
    
    disabledTimer.reset();
    disabledTimer.start();
    
  }

  @Override
  public void disabledPeriodic() 
  {
    
  }

  @Override
  public void disabledExit() 
  {

  }

  // Start the autonomous routine chosen in the "Auto Mode" dashboard chooser (PathPlanner).
  @Override
  public void autonomousInit() {
    m_autonomousCommand = m_robotContainer.getAutonomousCommand();

    if (m_autonomousCommand != null) {
      m_autonomousCommand.schedule();
    }
  }

  @Override
  public void autonomousPeriodic() {}

  @Override
  public void autonomousExit() {}

  // Stop autonomous so the drivers take over cleanly at the start of teleop.
  @Override
  public void teleopInit() 
  {
    if (m_autonomousCommand != null) 
    {
      m_autonomousCommand.cancel();
    }


  }

  @Override
  public void teleopPeriodic() {}

  @Override
  public void teleopExit() {}

  // Test mode: cancel everything so mechanisms can be checked one at a time.
  @Override
  public void testInit() {
    CommandScheduler.getInstance().cancelAll();
  }

  @Override
  public void testPeriodic() {}

  @Override
  public void testExit() {}

  @Override
  public void simulationPeriodic() {}
}
