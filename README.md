# Racing Game — Vehicle Module

Java vehicle logic for team member 1, independent of JavaFX.

## Files

- `vehicle.java`: abstract base class for movement, steering, braking, and effects.
- `bmwCar.java`, `motorcycle.java`, `truck.java`: vehicle stats and collision reactions.

Naming: every class, method, field and constant uses lowerCamelCase (the first word starts with a small letter, every other word with a capital letter).

## Vehicle Stats

Speed is in px/s, acceleration and braking in px/s², and dimensions in pixels.

| Vehicle | Max Speed | Acceleration | Handling | Braking | Collision Speed Loss | Size |
|---|---:|---:|---:|---:|---:|---|
| BMW | 260 | 160 | 6 | 130 | 40% | 48 × 26 |
| Motorcycle | 200 | 110 | 9 | 115 | 60% | 38 × 16 |
| Truck | 120 | 50 | 4 | 60 | 15% | 56 × 32 |

## Usage

```java
vehicle car = new bmwCar();
car.reset(100, 200, 0);
car.update(0.016, 1, 0, 1); // Seconds, throttle, braking, steering
```

- Throttle and braking: `0..1`. Steering: `-1` left, `0` straight, `1` right.
- Position is the vehicle centre. X increases right; Y increases down.
- Heading is in degrees: `0` right, `90` down. Handling controls turning speed.
- Braking stops the vehicle; holding it then reverses (negative speed, up to 40% of top speed).
- BMW loses steering control for 0.5 s after a collision (`loseControl`).
- Invalid inputs are clamped (and NaN becomes 0). One `update()` call handles at most 0.05 s.
