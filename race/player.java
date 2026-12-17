package race;

import vehicles.*;
import track.*;
import objects.*;

/**
 * Represents a racing participant and encapsulates race progress for one vehicle.
 * Pure game logic with no JavaFX dependencies.
 */
public class player {
    private final int playerNumber;
    private final String playerName;
    private final vehicle assignedVehicle;

    private int completedLaps;
    private int currentCheckpointIndex;
    private boolean finished;
    private double finishTimeSeconds;

    /**
     * Creates a player bound to a chosen vehicle.
     *
     * @param playerNumber positive identifier for the player (e.g., 1 or 2)
     * @param playerName display name shown in the HUD and winner popup
     * @param assignedVehicle vehicle controlled by this player
     */
    public player(int playerNumber, String playerName, vehicle assignedVehicle) {
        if (playerNumber <= 0) {
            throw new IllegalArgumentException("playerNumber must be positive.");
        }
        if (playerName == null || playerName.trim().isEmpty()) {
            throw new IllegalArgumentException("playerName must not be empty.");
        }
        if (assignedVehicle == null) {
            throw new IllegalArgumentException("assignedVehicle must not be null.");
        }
        this.playerNumber = playerNumber;
        this.playerName = playerName.trim();
        this.assignedVehicle = assignedVehicle;
        this.completedLaps = 0;
        this.currentCheckpointIndex = 0;
        this.finished = false;
        this.finishTimeSeconds = 0.0;
    }

    public int getPlayerNumber() {
        return playerNumber;
    }

    public String getPlayerName() {
        return playerName;
    }

    public vehicle getAssignedVehicle() {
        return assignedVehicle;
    }

    public int getCompletedLaps() {
        return completedLaps;
    }

    public int getCurrentCheckpointIndex() {
        return currentCheckpointIndex;
    }

    public boolean isFinished() {
        return finished;
    }

    public double getFinishTimeSeconds() {
        return finishTimeSeconds;
    }

    /**
     * Advances to the next sequential checkpoint on the track.
     */
    public void advanceCheckpoint() {
        if (!finished) {
            currentCheckpointIndex++;
        }
    }

    /**
     * Checks whether this player has passed every checkpoint required for the current lap.
     *
     * @param totalCheckpoints total number of checkpoints configured on the track
     * @return true when all checkpoints have been crossed in order
     */
    public boolean hasCompletedAllCheckpoints(int totalCheckpoints) {
        if (totalCheckpoints < 0) {
            throw new IllegalArgumentException("totalCheckpoints cannot be negative.");
        }
        return currentCheckpointIndex >= totalCheckpoints;
    }

    /**
     * Increments completed laps and resets the checkpoint index for the next lap.
     */
    public void completeLap() {
        if (!finished) {
            completedLaps++;
            currentCheckpointIndex = 0;
        }
    }

    /**
     * Returns the 1-based lap number suitable for HUD display (e.g., 2 in "Lap 2/3").
     *
     * @param totalLaps total laps required for the race
     * @return current active lap clamped to totalLaps
     */
    public int getDisplayLap(int totalLaps) {
        if (totalLaps <= 0) {
            return 1;
        }
        return Math.min(completedLaps + 1, totalLaps);
    }

    /**
     * Marks this player as having finished the race and records the total elapsed time.
     *
     * @param finishTimeSeconds elapsed race time in seconds
     */
    public void markFinished(double finishTimeSeconds) {
        if (!Double.isFinite(finishTimeSeconds) || finishTimeSeconds < 0) {
            throw new IllegalArgumentException("finishTimeSeconds must be finite and non-negative.");
        }
        this.finished = true;
        this.finishTimeSeconds = finishTimeSeconds;
    }

    /**
     * Resets lap progress and restores the player's vehicle to its starting grid position.
     *
     * @param startX starting centre X coordinate
     * @param startY starting centre Y coordinate
     * @param startHeadingDegrees initial heading angle in degrees
     */
    public void resetForRace(double startX, double startY, double startHeadingDegrees) {
        completedLaps = 0;
        currentCheckpointIndex = 0;
        finished = false;
        finishTimeSeconds = 0.0;
        assignedVehicle.reset(startX, startY, startHeadingDegrees);
    }
}
