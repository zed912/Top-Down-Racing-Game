package race;

import vehicles.*;
import track.*;
import objects.*;

/**
 * Decouples race logic from the JavaFX keyboard implementation.
 */
public interface inputSource {
    /**
     * Reads current control inputs for the specified player number.
     *
     * @param playerNumber 1 for Player 1, 2 for Player 2
     * @return current normalized control snapshot
     */
    playerInput getInputForPlayer(int playerNumber);

    /**
     * Clears any held keys (for example when a race ends or restarts).
     */
    void clearInputs();
}
