import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

/**
 * Entry point of the racing game.
 * Initializes JavaFX, displays the main menu, and connects Start Race to raceSession.
 */
public class main extends Application {
    private Stage primaryStage;
    private Scene menuScene;

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;
        mainMenu menu = new mainMenu();

        // Configure the primary application window.
        stage.setTitle("Racing Game");
        menuScene = menu.createScene((playerOneVehicle, playerTwoVehicle, totalLaps) ->
                onStartRaceRequested(playerOneVehicle, playerTwoVehicle, totalLaps));
        stage.setScene(menuScene);

        // Display the application window.
        stage.show();
    }

    /**
     * Integration hook called by mainMenu when both vehicles and lap count are chosen.
     * Connects to Person 2's track and Person 6's race view once merged.
     */
    private void onStartRaceRequested(
            vehicle playerOneVehicle,
            vehicle playerTwoVehicle,
            int totalLaps) {
        raceTrackContract track = createTrack();
        raceViewContract raceView = createRaceView();
        Scene raceScene = createRaceScene(raceView);

        if (track == null || raceView == null || raceScene == null) {
            Alert pendingAlert = new Alert(Alert.AlertType.INFORMATION);
            pendingAlert.setTitle("Race Ready");
            pendingAlert.setHeaderText("Selections received by Race Controller");
            pendingAlert.setContentText(
                    "Player 1: " + playerOneVehicle.getName()
                    + "\nPlayer 2: " + playerTwoVehicle.getName()
                    + "\nLaps: " + totalLaps
                    + "\n\nWaiting for Track (Person 2) and Race View/HUD (Person 6) modules."
            );
            pendingAlert.showAndWait();
            return;
        }

        raceSession session = new raceSession(
                playerOneVehicle,
                playerTwoVehicle,
                track,
                raceView,
                raceScene,
                totalLaps,
                () -> primaryStage.setScene(menuScene)
        );
        primaryStage.setScene(raceScene);
        session.start();
    }

    private raceTrackContract createTrack() {
        // Person 2 integration point: return new track();
        return null;
    }

    private raceViewContract createRaceView() {
        // Person 6 integration point: return new raceView();
        return null;
    }

    private Scene createRaceScene(raceViewContract raceView) {
        // Person 6 integration point: return raceView scene when available.
        return null;
    }

    public static void main(String[] args) {
        // Launch the JavaFX application.
        launch(args);
    }
}
