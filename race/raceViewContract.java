package race;

import vehicles.*;
import track.*;
import objects.*;

/**
 * Contract for the race track view and HUD (owned by team member 6).
 */
public interface raceViewContract {
    /**
     * Redraws the track, vehicles, track objects, and HUD using the current race state.
     *
     * @param manager current race manager state
     */
    void render(raceManager manager);

    /**
     * Called once when a player finishes all required laps.
     *
     * @param winner winning player
     * @param finishTimeSeconds total race duration in seconds
     */
    void onRaceFinished(player winner, double finishTimeSeconds);
}
