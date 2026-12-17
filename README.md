# Top-Down Racing Game

A 2-player local **2D Top-Down Racing Game** built with **Java** and **JavaFX** for the **Programming II (Fall 26)** course.

## Features

- **Vehicle Selection Menu:** Each player picks a vehicle (`BMW`, `Motorcycle`, `Truck`), views its stats (Top Speed, Acceleration, Handling, Braking, Special Behavior), and selects the number of laps (`1`, `3`, or `5`).
- **3-2-1-GO Countdown:** Movement is locked during the countdown before the race starts.
- **Closed Oval Track & Checkpoints:** 4 ordered checkpoints plus a finish line with anti-cheat validation (must pass all checkpoints in order; reversing over the finish line does not count).
- **Realistic Steering & Physics (Bonus):** Angle-based movement using `sin`/`cos`, vehicle rotation, speed-dependent steering, braking, and reversing.
- **Track Objects (Polymorphism):**
  - `Obstacle`: Reduces speed based on vehicle type (with cooldown).
  - `Boost`: Temporarily increases speed and top speed.
  - `OilSpill`: Disables steering control temporarily so the vehicle slides along its current heading.
- **Real-Time HUD & Winner Screen:** Displays lap count, vehicle name, current speed, and race timer, followed by a Winner screen with **Restart** and **Back to Menu** options.

## Controls

| Action | Player 1 | Player 2 |
|---|---|---|
| Accelerate | `W` | `Up Arrow` |
| Brake / Reverse | `S` | `Down Arrow` |
| Steer Left | `A` | `Left Arrow` |
| Steer Right | `D` | `Right Arrow` |

## How to Compile & Run

1. Make sure **JDK** and **JavaFX SDK** are installed.
2. Compile all Java packages:
   ```bash
   mkdir -p out
   javac -d out --module-path /path/to/javafx-sdk/lib --add-modules javafx.controls,javafx.fxml vehicles/*.java objects/*.java track/*.java race/*.java ui/*.java
