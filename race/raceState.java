package race;

import vehicles.*;
import track.*;
import objects.*;

/**
 * Represents the lifecycle states of a two-player race.
 */
public enum raceState {
    ready,
    countdown,
    racing,
    finished
}
