import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.geometry.Pos;

/**
 * Creates the main menu interface of the racing game.
 */
public class mainMenu {
    
    /**
     * Builds and returns the main menu scene.
     */
    public Scene createScene() {
        
        // Create the main menu title and subtitle.
        Label title = new Label("Top-Down Racing Game");
        Label subtitle = new Label("Select Your Vehicles");
        
        // Arrange menu elements vertically with 20 pixels of spacing.
        VBox root = new VBox(20);
        root.setAlignment(Pos.CENTER);

        // Add the menu elements to the root layout.    
        root.getChildren().add(title);
        root.getChildren().add(subtitle);

        // Create the scene with an initial size of 900 x 600.
        Scene scene = new Scene(root, 900, 600);

        return scene;
    }
}