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
}
