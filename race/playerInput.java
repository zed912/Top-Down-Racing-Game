package race;

import vehicles.*;
import track.*;
import objects.*;

/**
 * Immutable control snapshot for one vehicle update step.
 * Values follow the ranges expected by {@link vehicle#update}.
 */
public class playerInput {
    private static final playerInput neutralInput = new playerInput(0.0, 0.0, 0.0);

    private final double throttle;
    private final double braking;
    private final double steering;

    public playerInput(double throttle, double braking, double steering) {
        this.throttle = clamp(throttle, 0.0, 1.0);
        this.braking = clamp(braking, 0.0, 1.0);
        this.steering = clamp(steering, -1.0, 1.0);
    }

    public static playerInput neutral() {
        return neutralInput;
    }

    public double getThrottle() {
        return throttle;
    }

    public double getBraking() {
        return braking;
    }

    public double getSteering() {
        return steering;
    }

    private static double clamp(double value, double min, double max) {
        if (Double.isNaN(value)) {
            return 0.0;
        }
        return Math.max(min, Math.min(max, value));
    }
}
