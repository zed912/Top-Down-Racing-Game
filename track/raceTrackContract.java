package track;

import vehicles.*;
import objects.*;

import java.util.List;

/**
 * Contract for the race track module (owned by team member 2).
 * Provides starting grid positions, track boundaries, checkpoints, and track objects.
 */
public interface raceTrackContract {
    double getPlayerOneStartX();

    double getPlayerOneStartY();

    double getPlayerOneStartHeadingDegrees();

    double getPlayerTwoStartX();

    double getPlayerTwoStartY();

    double getPlayerTwoStartHeadingDegrees();

    /**
     * Prevents the vehicle from leaving the screen and applies border/grass penalties.
     *
     * @param targetVehicle vehicle to clamp and validate against track limits
     */
    void enforceBounds(vehicle targetVehicle);

    /**
     * Returns the total number of ordered checkpoints on the circuit (typically 4 to 6).
     *
     * @return checkpoint count
     */
    int getCheckpointCount();

    /**
     * Checks whether the vehicle is currently crossing the specified checkpoint index.
     *
     * @param targetVehicle vehicle to check
     * @param checkpointIndex zero-based checkpoint index
     * @return true if the vehicle reached that checkpoint
     */
    boolean hasReachedCheckpoint(vehicle targetVehicle, int checkpointIndex);

    /**
     * Checks whether the vehicle is crossing the finish line.
     *
     * @param targetVehicle vehicle to check
     * @return true if crossing the finish line
     */
    boolean hasCrossedFinishLine(vehicle targetVehicle);

    /**
     * Returns all interactive track objects (obstacles, boosts, oil spills).
     *
     * @return list of polymorphic track objects
     */
    List<? extends trackObjectContract> getTrackObjects();

    /**
     * Resets all track objects and track-level state when restarting a race.
     */
    default void resetTrack() {
        List<? extends trackObjectContract> objects = getTrackObjects();
        if (objects != null) {
            for (trackObjectContract item : objects) {
                if (item != null) {
                    item.reset();
                }
            }
        }
    }
}
