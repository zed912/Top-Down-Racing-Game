package objects;

import vehicles.*;


import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;

public class obstacle implements trackObject {

    private static final double cooldownDurationSeconds = 0.5;

    private final double x;
    private final double y;
    private final double width;
    private final double height;

    private final Map<vehicle, Double> cooldowns = new IdentityHashMap<>();

    private final Set<vehicle> overlappingVehicles =
            Collections.newSetFromMap(new IdentityHashMap<>());

    private final Set<vehicle> triggeredVehicles =
            Collections.newSetFromMap(new IdentityHashMap<>());

    public obstacle(double x, double y, double width, double height) {
        if (!Double.isFinite(x) || !Double.isFinite(y)) {
            throw new IllegalArgumentException("Position must be finite");
        }

        if (!Double.isFinite(width) || width <= 0
                || !Double.isFinite(height) || height <= 0) {
            throw new IllegalArgumentException("Dimensions must be positive");
        }

        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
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

        Double remaining = cooldowns.get(v);

        if (remaining != null && remaining > 0) {
            return;
        }

        v.onCollision();

        triggeredVehicles.add(v);
        cooldowns.put(v, cooldownDurationSeconds);
    }

    @Override
    public void update(double deltaSeconds) {
        if (!Double.isFinite(deltaSeconds) || deltaSeconds <= 0) {
            return;
        }

        Iterator<Map.Entry<vehicle, Double>> iterator =
                cooldowns.entrySet().iterator();

        while (iterator.hasNext()) {
            Map.Entry<vehicle, Double> entry = iterator.next();

            double remaining = entry.getValue() - deltaSeconds;

            if (remaining <= 0) {
                iterator.remove();
            } else {
                entry.setValue(remaining);
            }
        }
    }

    @Override
    public void reset() {
        cooldowns.clear();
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
}
