import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.geometry.Pos;
import javafx.scene.control.ComboBox;
import javafx.scene.layout.HBox;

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
        
        // Create the vehicle selection controls for Player 1.
        Label player1Label = new Label("Player 1");

        ComboBox<String> player1Vehicle = new ComboBox<>();

        player1Vehicle.getItems().addAll(
            "BMW Car", "Motorcycle", "Truck"
        );

        player1Vehicle.setPromptText("Select Vehicle");
        
        // Create the vehicle selection controls for Player 2.
        Label player2Label = new Label("Player 2");

        ComboBox<String> player2Vehicle = new ComboBox<>();

        player2Vehicle.getItems().addAll(
            "BMW Car", "Motorcycle", "Truck"
        );

        player2Vehicle.setPromptText("Select Vehicle");
        
        // Group each player's controls in a vertical layout.
        VBox player1Box = new VBox(10);
        player1Box.setAlignment(Pos.CENTER);
        player1Box.getChildren().add(player1Label);
        player1Box.getChildren().add(player1Vehicle);

        VBox player2Box = new VBox(10);
        player2Box.setAlignment(Pos.CENTER);
        player2Box.getChildren().add(player2Label);
        player2Box.getChildren().add(player2Vehicle);
        
        // Arrange both players' selection panels side by side.
        HBox playersBox = new HBox(50);
        playersBox.setAlignment(Pos.CENTER);
        playersBox.getChildren().add(player1Box);
        playersBox.getChildren().add(player2Box);
        
        // Arrange menu elements vertically with 20 pixels of spacing.
        VBox root = new VBox(20);
        root.setAlignment(Pos.CENTER);

        // Add the menu elements to the root layout.    
        root.getChildren().add(title);
        root.getChildren().add(subtitle);
        root.getChildren().add(playersBox);

        // Create the scene with an initial size of 900 x 600.
        Scene scene = new Scene(root, 900, 600);

        return scene;
    }
}