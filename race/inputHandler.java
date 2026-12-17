package race;

import vehicles.*;
import track.*;
import objects.*;

import javafx.event.EventHandler;
import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/**
 * Tracks simultaneous key presses across both players on a JavaFX Scene.
 */
public class inputHandler implements inputSource {
    private final Set<KeyCode> activeKeys = new HashSet<>();
    private final playerControls playerOneControls;
    private final playerControls playerTwoControls;

    private Scene attachedScene;
    private EventHandler<KeyEvent> keyPressedHandler;
    private EventHandler<KeyEvent> keyReleasedHandler;

    public inputHandler() {
        this(playerControls.createPlayerOneDefaults(), playerControls.createPlayerTwoDefaults());
    }

    public inputHandler(playerControls playerOneControls, playerControls playerTwoControls) {
        if (playerOneControls == null || playerTwoControls == null) {
            throw new IllegalArgumentException("Both playerControls must be non-null.");
        }
        this.playerOneControls = playerOneControls;
        this.playerTwoControls = playerTwoControls;
    }

    /**
     * Attaches key press and release handlers to the given JavaFX scene.
     * Uses addEventHandler so other scene listeners remain intact.
     *
     * @param scene the active race scene
     */
    public void attachToScene(Scene scene) {
        if (scene == null) {
            throw new IllegalArgumentException("scene must not be null.");
        }
        detachFromScene();

        keyPressedHandler = event -> activeKeys.add(event.getCode());
        keyReleasedHandler = event -> activeKeys.remove(event.getCode());

        scene.addEventHandler(KeyEvent.KEY_PRESSED, keyPressedHandler);
        scene.addEventHandler(KeyEvent.KEY_RELEASED, keyReleasedHandler);
        attachedScene = scene;
    }

    /**
     * Removes registered event handlers from the currently attached scene.
     */
    public void detachFromScene() {
        if (attachedScene != null) {
            if (keyPressedHandler != null) {
                attachedScene.removeEventHandler(KeyEvent.KEY_PRESSED, keyPressedHandler);
            }
            if (keyReleasedHandler != null) {
                attachedScene.removeEventHandler(KeyEvent.KEY_RELEASED, keyReleasedHandler);
            }
            attachedScene = null;
        }
        clearInputs();
    }

    @Override
    public playerInput getInputForPlayer(int playerNumber) {
        playerControls controls = (playerNumber == 1) ? playerOneControls : playerTwoControls;
        return buildPlayerInput(controls);
    }

    /**
     * Computes throttle, braking, and steering from the currently pressed keys.
     */
    public playerInput buildPlayerInput(playerControls controls) {
        if (controls == null) {
            return playerInput.neutral();
        }
        double throttle = activeKeys.contains(controls.getAccelerateKey()) ? 1.0 : 0.0;
        double braking = activeKeys.contains(controls.getBrakeKey()) ? 1.0 : 0.0;

        double steering = 0.0;
        if (activeKeys.contains(controls.getSteerLeftKey())) {
            steering -= 1.0;
        }
        if (activeKeys.contains(controls.getSteerRightKey())) {
            steering += 1.0;
        }
        return new playerInput(throttle, braking, steering);
    }

    public boolean isKeyPressed(KeyCode keyCode) {
        return keyCode != null && activeKeys.contains(keyCode);
    }

    public Set<KeyCode> getActiveKeys() {
        return Collections.unmodifiableSet(activeKeys);
    }

    @Override
    public void clearInputs() {
        activeKeys.clear();
    }
}
