package track;

import vehicles.*;
import objects.*;

/** Immutable rectangular gate used to validate ordered progress around the circuit. */
public final class checkpoint {
    private final String name;
    private final double centerX;
    private final double centerY;
    private final double width;
    private final double height;

    public checkpoint(String name, double centerX, double centerY,
                      double width, double height) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Checkpoint name must not be empty.");
        }
        requireFinite(centerX, "centerX");
        requireFinite(centerY, "centerY");
        requirePositive(width, "width");
        requirePositive(height, "height");
        this.name = name.trim();
        this.centerX = centerX;
        this.centerY = centerY;
        this.width = width;
        this.height = height;
    }

    /** True when the vehicle's unrotated bounding box overlaps this gate. */
    public boolean intersects(vehicle targetVehicle) {
        if (targetVehicle == null) {
            return false;
        }
        double halfWidth = width / 2.0 + targetVehicle.getWidth() / 2.0;
        double halfHeight = height / 2.0 + targetVehicle.getHeight() / 2.0;
        return Math.abs(targetVehicle.getX() - centerX) <= halfWidth
                && Math.abs(targetVehicle.getY() - centerY) <= halfHeight;
    }

    public String getName() { return name; }
    public double getCenterX() { return centerX; }
    public double getCenterY() { return centerY; }
    public double getWidth() { return width; }
    public double getHeight() { return height; }

    private static void requirePositive(double value, String field) {
        requireFinite(value, field);
        if (value <= 0) {
            throw new IllegalArgumentException(field + " must be positive.");
        }
    }

    private static void requireFinite(double value, String field) {
        if (!Double.isFinite(value)) {
            throw new IllegalArgumentException(field + " must be finite.");
        }
    }
}

