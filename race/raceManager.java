package race;

import vehicles.*;
import track.*;
import objects.*;

import java.util.List;

/**
 * Coordinates the two-player race lifecycle: countdown, simultaneous movement,
 * track interactions, ordered lap validation, timing, winner detection, and restart.
 * Contains pure race logic with no JavaFX UI nodes.
 */
public class raceManager {
    private static final double countdownDurationSeconds = 3.0;
    private static final double goBannerDurationSeconds = 0.8;
    private static final double maxFrameDeltaSeconds = 0.05;

    private final player playerOne;
    private final player playerTwo;
    private final raceTrackContract track;
    private final inputSource raceInputSource;
    private final int totalLaps;

    private raceState currentState;
    private double countdownRemainingSeconds;
    private double goBannerRemainingSeconds;
    private double elapsedRaceSeconds;
    private player winner;

    /**
     * Creates a race manager for two players sharing a track.
     *
     * @param playerOne first player (typically WASD)
     * @param playerTwo second player (typically Arrow keys)
     * @param track shared race circuit
     * @param raceInputSource keyboard/input provider
     * @param totalLaps positive number of laps required to win
     */
    public raceManager(
            player playerOne,
            player playerTwo,
            raceTrackContract track,
            inputSource raceInputSource,
            int totalLaps) {
        if (playerOne == null || playerTwo == null) {
            throw new IllegalArgumentException("Both players must be non-null.");
        }
        if (playerOne.getPlayerNumber() == playerTwo.getPlayerNumber()) {
            throw new IllegalArgumentException("Players must have distinct player numbers.");
        }
        if (track == null) {
            throw new IllegalArgumentException("track must not be null.");
        }
        if (raceInputSource == null) {
            throw new IllegalArgumentException("raceInputSource must not be null.");
        }
        if (totalLaps <= 0) {
            throw new IllegalArgumentException("totalLaps must be positive.");
        }

        this.playerOne = playerOne;
        this.playerTwo = playerTwo;
        this.track = track;
        this.raceInputSource = raceInputSource;
        this.totalLaps = totalLaps;
        this.currentState = raceState.ready;
        resetParticipantsAndTrack();
    }

    /**
     * Starts (or restarts) the race with the 3-2-1-GO countdown.
     */
    public void startRace() {
        resetParticipantsAndTrack();
        raceInputSource.clearInputs();
        countdownRemainingSeconds = countdownDurationSeconds;
        goBannerRemainingSeconds = 0.0;
        elapsedRaceSeconds = 0.0;
        winner = null;
        currentState = raceState.countdown;
    }

    /**
     * Restarts the race from the starting grid with a fresh countdown.
     */
    public void restartRace() {
        startRace();
    }

    /**
     * Stops the active race and clears held inputs (used when returning to the menu).
     */
    public void stopRace() {
        playerOne.getAssignedVehicle().stop();
        playerTwo.getAssignedVehicle().stop();
        raceInputSource.clearInputs();
        currentState = raceState.ready;
    }

    /**
     * Advances the race simulation by one frame.
     *
     * @param deltaSeconds elapsed frame time in seconds
     */
    public void update(double deltaSeconds) {
        if (!Double.isFinite(deltaSeconds) || deltaSeconds <= 0) {
            return;
        }
        double dt = Math.min(deltaSeconds, maxFrameDeltaSeconds);

        if (currentState == raceState.countdown) {
            updateCountdown(dt);
            return;
        }
        if (currentState != raceState.racing) {
            return;
        }

        elapsedRaceSeconds += dt;
        if (goBannerRemainingSeconds > 0.0) {
            goBannerRemainingSeconds = Math.max(0.0, goBannerRemainingSeconds - dt);
        }

        updateTrackObjectTimers(dt);

        updatePlayerFrame(playerOne, dt);
        if (currentState == raceState.racing) {
            updatePlayerFrame(playerTwo, dt);
        }
    }

    private void updateCountdown(double dt) {
        countdownRemainingSeconds -= dt;
        if (countdownRemainingSeconds <= 1e-9) {
            countdownRemainingSeconds = 0.0;
            currentState = raceState.racing;
            goBannerRemainingSeconds = goBannerDurationSeconds;
        }
    }

    private void updatePlayerFrame(player targetPlayer, double dt) {
        updatePlayerMovement(targetPlayer, dt);
        applyTrackObjectEffects(targetPlayer.getAssignedVehicle());
        updateLapProgress(targetPlayer);
    }

    private void updatePlayerMovement(player targetPlayer, double dt) {
        playerInput input = raceInputSource.getInputForPlayer(targetPlayer.getPlayerNumber());
        if (input == null) {
            input = playerInput.neutral();
        }
        vehicle targetVehicle = targetPlayer.getAssignedVehicle();
        targetVehicle.update(dt, input.getThrottle(), input.getBraking(), input.getSteering());
        track.enforceBounds(targetVehicle);
    }

    private void updateTrackObjectTimers(double dt) {
        List<? extends trackObjectContract> objects = track.getTrackObjects();
        if (objects == null) {
            return;
        }
        for (trackObjectContract trackObject : objects) {
            if (trackObject != null) {
                trackObject.update(dt);
            }
        }
    }

    private void applyTrackObjectEffects(vehicle targetVehicle) {
        List<? extends trackObjectContract> objects = track.getTrackObjects();
        if (objects == null) {
            return;
        }
        // Polymorphic dispatch: no concrete type checks are performed here.
        for (trackObjectContract trackObject : objects) {
            if (trackObject != null
                    && trackObject.isActive()
                    && trackObject.intersects(targetVehicle)) {
                trackObject.applyEffect(targetVehicle);
            }
        }
    }

    private void updateLapProgress(player targetPlayer) {
        vehicle targetVehicle = targetPlayer.getAssignedVehicle();
        int totalCheckpoints = track.getCheckpointCount();

        if (!targetPlayer.hasCompletedAllCheckpoints(totalCheckpoints)) {
            if (track.hasReachedCheckpoint(targetVehicle, targetPlayer.getCurrentCheckpointIndex())) {
                targetPlayer.advanceCheckpoint();
            }
            return;
        }

        // Only count the finish line after all checkpoints are crossed in order.
        if (track.hasCrossedFinishLine(targetVehicle)) {
            targetPlayer.completeLap();
            if (targetPlayer.getCompletedLaps() >= totalLaps) {
                finishRace(targetPlayer);
            }
        }
    }

    private void finishRace(player winningPlayer) {
        winningPlayer.markFinished(elapsedRaceSeconds);
        winner = winningPlayer;
        currentState = raceState.finished;
        playerOne.getAssignedVehicle().stop();
        playerTwo.getAssignedVehicle().stop();
        raceInputSource.clearInputs();
    }

    private void resetParticipantsAndTrack() {
        playerOne.resetForRace(
                track.getPlayerOneStartX(),
                track.getPlayerOneStartY(),
                track.getPlayerOneStartHeadingDegrees()
        );
        playerTwo.resetForRace(
                track.getPlayerTwoStartX(),
                track.getPlayerTwoStartY(),
                track.getPlayerTwoStartHeadingDegrees()
        );
        track.resetTrack();
    }

    /**
     * Returns "3", "2", "1" during countdown, "GO!" right as racing starts, or "" afterward.
     */
    public String getCountdownText() {
        if (currentState == raceState.countdown) {
            int step = (int) Math.ceil(countdownRemainingSeconds - 1e-9);
            return String.valueOf(Math.max(1, Math.min(3, step)));
        }
        if (currentState == raceState.racing && goBannerRemainingSeconds > 0.0) {
            return "GO!";
        }
        return "";
    }

    /**
     * Formats elapsed race time as MM:SS.d for the HUD and winner popup.
     */
    public String getFormattedRaceTime() {
        int totalTenths = (int) Math.floor(elapsedRaceSeconds * 10.0);
        int minutes = totalTenths / 600;
        int seconds = (totalTenths % 600) / 10;
        int tenths = totalTenths % 10;
        return String.format("%02d:%02d.%d", minutes, seconds, tenths);
    }

    public player getPlayerOne() {
        return playerOne;
    }

    public player getPlayerTwo() {
        return playerTwo;
    }

    public raceTrackContract getTrack() {
        return track;
    }

    public int getTotalLaps() {
        return totalLaps;
    }

    public raceState getCurrentState() {
        return currentState;
    }

    public double getCountdownRemainingSeconds() {
        return countdownRemainingSeconds;
    }

    public double getElapsedRaceSeconds() {
        return elapsedRaceSeconds;
    }

    public player getWinner() {
        return winner;
    }

    public boolean isRaceFinished() {
        return currentState == raceState.finished;
    }
}
