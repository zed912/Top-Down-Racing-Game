package race;

import vehicles.*;
import track.*;
import objects.*;

import javafx.scene.input.KeyCode;

/**
 * Encapsulates the keyboard bindings assigned to a single player.
 */
public class playerControls {
    private final KeyCode accelerateKey;
    private final KeyCode brakeKey;
    private final KeyCode steerLeftKey;
    private final KeyCode steerRightKey;

    /**
     * Creates a control mapping for one player.
     *
     * @param accelerateKey key used to accelerate forward
     * @param brakeKey key used to brake or reverse
     * @param steerLeftKey key used to steer left
     * @param steerRightKey key used to steer right
     */
    public playerControls(
            KeyCode accelerateKey,
            KeyCode brakeKey,
            KeyCode steerLeftKey,
            KeyCode steerRightKey) {
        if (accelerateKey == null || brakeKey == null
                || steerLeftKey == null || steerRightKey == null) {
            throw new IllegalArgumentException("All player control keys must be non-null.");
        }
        this.accelerateKey = accelerateKey;
        this.brakeKey = brakeKey;
        this.steerLeftKey = steerLeftKey;
        this.steerRightKey = steerRightKey;
    }

    /**
     * Default WASD bindings for Player 1.
     *
     * @return default Player 1 controls
     */
    public static playerControls createPlayerOneDefaults() {
        return new playerControls(KeyCode.W, KeyCode.S, KeyCode.A, KeyCode.D);
    }

    /**
     * Default arrow-key bindings for Player 2.
     *
     * @return default Player 2 controls
     */
    public static playerControls createPlayerTwoDefaults() {
        return new playerControls(KeyCode.UP, KeyCode.DOWN, KeyCode.LEFT, KeyCode.RIGHT);
    }

    public KeyCode getAccelerateKey() {
        return accelerateKey;
    }

    public KeyCode getBrakeKey() {
        return brakeKey;
    }

    public KeyCode getSteerLeftKey() {
        return steerLeftKey;
    }

    public KeyCode getSteerRightKey() {
        return steerRightKey;
    }
}
