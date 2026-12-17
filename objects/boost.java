package objects;

import vehicles.*;


import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;

public class boost implements trackObject {

    private final double x;
    private final double y;
    private final double width;
    private final double height;

    private final double multiplier;
    private final double durationSeconds;

    private final Map<vehicle, Double> activeEffects = new IdentityHashMap<>();

    private final Set<vehicle> overlappingVehicles =
            Collections.newSetFromMap(new IdentityHashMap<>());

    private final Set<vehicle> triggeredVehicles =
            Collections.newSetFromMap(new IdentityHashMap<>());

    public boost(double x, double y, double width, double height,
                 double multiplier, double durationSeconds) {

        if (!Double.isFinite(x) || !Double.isFinite(y)) {
            throw new IllegalArgumentException("Position must be finite");
        }

        if (!Double.isFinite(width) || width <= 0
                || !Double.isFinite(height) || height <= 0) {
            throw new IllegalArgumentException("Dimensions must be positive");
        }

        if (!Double.isFinite(multiplier) || multiplier <= 1) {
            throw new IllegalArgumentException("Multiplier must be greater than 1");
        }

        if (!Double.isFinite(durationSeconds) || durationSeconds <= 0) {
            throw new IllegalArgumentException("Duration must be positive");
        }

        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.multiplier = multiplier;
        this.durationSeconds = durationSeconds;
    }

    @Override
    public boolean intersects(vehicle v) {
        if (v == null) {
            return false;
        }

        boolean collision =
                Math.abs(x - v.getX()) * 2 <= width + v.getWidth()
                && Math.abs(y - v.getY()) * 2 <= height + v.getHeight();

        if (collision) {
            overlappingVehicles.add(v);
        } else {
            overlappingVehicles.remove(v);
            triggeredVehicles.remove(v);
        }

        return collision;
    }

    @Override
    public void applyEffect(vehicle v) {
        if (v == null || !overlappingVehicles.contains(v)
                || triggeredVehicles.contains(v)) {
            return;
        }

        triggeredVehicles.add(v);

        if (activeEffects.containsKey(v)) {
            return;
        }

        v.setSpeedMultiplier(multiplier);
        activeEffects.put(v, durationSeconds);
    }

    @Override
    public void update(double deltaSeconds) {
        if (!Double.isFinite(deltaSeconds) || deltaSeconds <= 0) {
            return;
        }

        Iterator<Map.Entry<vehicle, Double>> iterator =
                activeEffects.entrySet().iterator();

        while (iterator.hasNext()) {
            Map.Entry<vehicle, Double> entry = iterator.next();

            double remaining = entry.getValue() - deltaSeconds;

            if (remaining <= 0) {
                entry.getKey().setSpeedMultiplier(1.0);
                iterator.remove();
            } else {
                entry.setValue(remaining);
            }
        }
    }

    @Override
    public void reset() {
        for (vehicle v : activeEffects.keySet()) {
            v.setSpeedMultiplier(1.0);
        }

        activeEffects.clear();
        overlappingVehicles.clear();
        triggeredVehicles.clear();
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public double getWidth() {
        return width;
    }

    public double getHeight() {
        return height;
    }

    public double getMultiplier() {
        return multiplier;
    }

    public double getDurationSeconds() {
        return durationSeconds;
    }
}
