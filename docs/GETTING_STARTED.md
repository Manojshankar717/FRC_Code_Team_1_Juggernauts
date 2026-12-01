# Getting started (for new students)

Welcome to the software team. You don't need to know Java yet. This guide gets you from zero to deploying code to the robot, and shows you what to read first.

## Week 1: Set up your laptop

1. **Install WPILib 2025** from the official WPILib docs (search "WPILib installation guide"). It installs VS Code, Java and all the FRC tools in one go. Pick "Everything" when asked.
2. **Install Git** and create a free GitHub account. Ask a mentor to add you to the repository.
3. **Clone the code:** in WPILib VS Code, open the command palette (Ctrl/Cmd + Shift + P), choose *Git: Clone*, and paste the repository URL.
4. **Build it:** open the terminal in VS Code and run `./gradlew build`. The first build downloads libraries and takes a few minutes. `BUILD SUCCESSFUL` means you're ready.

## Week 1: Learn the shape of the code

Read these in order. Each one has comments explaining what it does.

1. [`README.md`](../README.md): what the robot does.
2. [`docs/ARCHITECTURE.md`](ARCHITECTURE.md): how subsystems, commands and buttons connect.
3. `Constants.java`: the arm presets. Find the number for the L4 elevator height.
4. `RobotContainer.java`: the comment at the top lists every button. Find the line that binds the operator's Y button.
5. `subsystems/ElevatorSubsystem.java`: a complete subsystem in under 200 lines.

**Check yourself:** can you explain what happens, step by step, from the operator pressing Y to the elevator moving? If yes, you understand the core of this codebase.

## Week 2: Your first change (on a branch)

Never work directly on `main`. Follow [CONTRIBUTING.md](../CONTRIBUTING.md):

1. Create a branch: `git checkout -b yourname/first-change`.
2. Pick a small task from [STUDENT_EXERCISES.md](STUDENT_EXERCISES.md), level 1.
3. Build, then open a pull request. A mentor or another student reviews it before it is merged.

## Deploying to the robot

1. Connect to the robot (USB, Ethernet or the robot's Wi-Fi radio).
2. Make sure the team number is set: *WPILib: Set Team Number*.
3. Run `./gradlew deploy` (or *WPILib: Deploy Robot Code*).
4. Open the Driver Station and check that "Robot Code" turns green.

**Before you enable:** go through [PIT_SAFETY_CHECKLIST.md](PIT_SAFETY_CHECKLIST.md). Say "enabling!" out loud every time, and keep a hand near the space bar (which disables the robot).

## Where to get help

- WPILib documentation: the official docs site has a full command-based tutorial.
- CTRE Phoenix 6 documentation: for the TalonFX motors, CANcoders and the Pigeon gyro.
- PathPlanner documentation: for autonomous paths.
- [GLOSSARY.md](GLOSSARY.md): every term in this codebase explained in plain words.
- Ask! Every experienced programmer on the team was new once.
