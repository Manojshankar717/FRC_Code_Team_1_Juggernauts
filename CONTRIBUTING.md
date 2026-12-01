# Contributing

How our team works on this code together. The goal: nobody's work gets lost, and nothing reaches the robot without a second pair of eyes.

## Why we work this way

During the 2026 season a student accidentally deleted our working repository. We only recovered because a mentor had kept a copy. The rules below exist so that can't happen again:

- `main` is protected: it can't be deleted or force-pushed.
- Every change goes through a **branch** and a **pull request**.
- The build check on GitHub must pass before merging.

## The workflow

1. **Get the latest code**
   ```bash
   git checkout main
   git pull
   ```
2. **Make a branch** named after you and the change:
   ```bash
   git checkout -b alex/elevator-soft-limits
   ```
3. **Make your change.** Keep it small: one fix or feature per branch.
4. **Build before you commit:**
   ```bash
   ./gradlew build
   ```
5. **Commit with a clear message** that says what and why:
   ```bash
   git add -A
   git commit -m "fix(elevator): add soft limits so L4 can't hit the hard stop"
   ```
6. **Push and open a pull request:**
   ```bash
   git push -u origin alex/elevator-soft-limits
   ```
   Then open the pull request on GitHub and fill in the template, including how you tested it.
7. **Review.** Another student or a mentor reads the change and asks questions. Fix what they find, push again, and the pull request updates itself.
8. **Merge** once the build check is green and the reviewer approves. Delete the branch afterwards.

## Commit message style

`type(area): what changed`

| Type | Use for |
|---|---|
| `fix` | Something was wrong and now works |
| `feat` | A new feature |
| `tune` | Changed a gain or setpoint (put the old and new value in the message) |
| `docs` | Comments and documentation |
| `refactor` | Same behavior, cleaner code |
| `ci` | The GitHub build check |

## Testing before a pull request

| Change | Minimum test |
|---|---|
| Comments, docs | Build passes |
| Refactor | Build passes; robot behaves the same on blocks |
| Setpoints, gains | On blocks, then at low speed on the floor |
| New command or binding | Every button involved, with a mentor present |
| Anything safety-related | Mentor review and a full match cycle in the pit |

## At competition

There is pressure to fix things fast in the pits. Still make a branch, even if you merge it ten minutes later. Write down what you changed and why in the commit message: after the event, those messages are how we learn what broke.

## Code style

- One subsystem per mechanism; subsystems own hardware, commands own behavior.
- Put numbers you might tune in `Constants`, with units in a comment.
- Delete old code instead of commenting it out; git remembers it.
- Explain *why* in comments, not *what*. The code already says what.
