package objects;

import vehicles.*;

/**
 * Contract for interactive track elements (obstacles, boosts, oil spills).
 * Enables polymorphic handling in the race loop without checking concrete types.
 */
public interface trackObjectContract {
    /**
     * Checks whether the given vehicle currently overlaps this track object.
     *
     * @param targetVehicle vehicle to test for collision
     * @return true if touching/intersecting
     */
    boolean intersects(vehicle targetVehicle);

    /**
     * Applies this object's polymorphic effect to the colliding vehicle.
     *
     * @param targetVehicle vehicle that touched this object
     */
    void applyEffect(vehicle targetVehicle);

    /**
     * Updates any active timed effect managed by this object.
     *
     * @param deltaSeconds elapsed frame time in seconds
     */
    default void update(double deltaSeconds) {
    }

    /**
     * Indicates whether this object is currently active and collidable on the track.
     *
     * @return true if active
     */
    default boolean isActive() {
        return true;
    }

    /**
     * Restores this object to its initial state for race restarts.
     */
    default void reset() {
    }
}
