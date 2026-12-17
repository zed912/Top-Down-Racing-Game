package race;

import vehicles.*;
import track.*;
import objects.*;

import javafx.scene.Scene;

/**
 * Coordinates one active race session by connecting Player instances,
 * InputHandler, RaceManager, and GameLoop, with clean Restart and Back to Menu actions.
 */
public class raceSession {
    private final player playerOne;
    private final player playerTwo;
    private final inputHandler raceInputHandler;
    private final raceManager manager;
    private final gameLoop loop;
    private final Runnable onBackToMenu;

    public raceSession(
            vehicle playerOneVehicle,
            vehicle playerTwoVehicle,
            raceTrackContract track,
            raceViewContract raceView,
            Scene raceScene,
            int totalLaps,
            Runnable onBackToMenu) {
        if (raceScene == null) {
            throw new IllegalArgumentException("raceScene must not be null.");
        }
        this.playerOne = new player(1, "Player 1", playerOneVehicle);
        this.playerTwo = new player(2, "Player 2", playerTwoVehicle);
        this.raceInputHandler = new inputHandler();
        this.raceInputHandler.attachToScene(raceScene);
        this.manager = new raceManager(playerOne, playerTwo, track, raceInputHandler, totalLaps);
        this.loop = new gameLoop(manager, raceView);
        this.onBackToMenu = onBackToMenu;
    }

    /**
     * Starts the countdown and game loop.
     */
    public void start() {
        loop.start();
    }

    /**
     * Restarts the race from the starting grid (invoked by the Restart button).
     */
    public void restart() {
        loop.restart();
    }

    /**
     * Stops the loop, detaches keyboard listeners, and returns to the menu.
     */
    public void backToMenu() {
        loop.stop();
        raceInputHandler.detachFromScene();
        if (onBackToMenu != null) {
            onBackToMenu.run();
        }
    }

    public player getPlayerOne() {
        return playerOne;
    }

    public player getPlayerTwo() {
        return playerTwo;
    }

    public raceManager getManager() {
        return manager;
    }

    public gameLoop getLoop() {
        return loop;
    }

    public inputHandler getRaceInputHandler() {
        return raceInputHandler;
    }
}
