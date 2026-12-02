import javafx.application.Application;
import javafx.stage.Stage;
import javafx.scene.Scene;

/**
 * Entry point of the racing game.
 * Initializes JavaFX and displays the main menu.
 */
public class main extends Application {

    @Override
    public void start(Stage stage) {

        mainMenu menu = new mainMenu();

        // Configure the primary application window.
        stage.setTitle("Racing Game");
        Scene scene = menu.createScene();   
        stage.setScene(scene);

        // Display the application window.
        stage.show();
    }

    public static void main(String[] args) {
        
        // Launch the JavaFX application.
        launch(args);
    }
}
