package ui;

import vehicles.*;
import track.*;
import objects.*;
import race.*;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

/**
 * Entry point of the racing game.
 * Connects mainMenu, track, raceRenderer, raceSession, and winnerScreen.
 */
public class main extends Application {
    private static final double sceneWidth = 900.0;
    private static final double sceneHeight = 600.0;

    private Stage primaryStage;
    private Scene menuScene;

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;
        mainMenu menu = new mainMenu();

        stage.setTitle("Top-Down Racing Game");
        menuScene = menu.createScene((playerOneVehicle, playerTwoVehicle, totalLaps) ->
                onStartRaceRequested(playerOneVehicle, playerTwoVehicle, totalLaps));
        stage.setScene(menuScene);
        stage.show();
    }

    private void onStartRaceRequested(
            vehicle playerOneVehicle,
            vehicle playerTwoVehicle,
            int totalLaps) {
        raceTrackContract raceTrack = createTrack();
        raceRenderer renderer = createRaceView();
        Scene raceScene = createRaceScene(renderer);

        raceSession session = new raceSession(
                playerOneVehicle,
                playerTwoVehicle,
                raceTrack,
                renderer,
                raceScene,
                totalLaps,
                () -> primaryStage.setScene(menuScene)
        );

        winnerScreen resultScreen = new winnerScreen();
        renderer.setRaceFinishedHandler((winner, finishTimeSeconds) -> {
            Scene winnerScene = resultScreen.createScene(
                    winner.getPlayerName() + " (" + winner.getAssignedVehicle().getName() + ")",
                    finishTimeSeconds,
                    () -> {
                        primaryStage.setScene(raceScene);
                        session.restart();
                    },
                    session::backToMenu
            );
            primaryStage.setScene(winnerScene);
        });

        primaryStage.setScene(raceScene);
        session.start();
    }

    private raceTrackContract createTrack() {
        return new track(sceneWidth, sceneHeight);
    }

    private raceRenderer createRaceView() {
        return new raceRenderer(sceneWidth, sceneHeight);
    }

    private Scene createRaceScene(raceRenderer renderer) {
        StackPane root = new StackPane(renderer.getCanvas());
        Scene scene = new Scene(root, sceneWidth, sceneHeight);

        // Toggle checkpoint visibility when F3 is released.
        scene.setOnKeyReleased(event -> {
            if (event.getCode() == KeyCode.F3) {
                renderer.toggleDebugMode();
            }
        });

        return scene;
    }

    public static void main(String[] args) {
        launch(args);
    }
}