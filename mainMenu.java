import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.geometry.Pos;
import javafx.scene.control.ComboBox;
import javafx.scene.layout.HBox;
import javafx.scene.control.Button;
import javafx.scene.control.Alert;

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
        ComboBox<String> player1Vehicle = new ComboBox<>(); // Create a dropdown menu for vehicle selection.
        player1Vehicle.getItems().addAll(
            "BMW Car", "Motorcycle", "Truck"
        );
        player1Vehicle.setPromptText("Select Vehicle");
        
        // Create labels to display Player 1 vehicle statistics.
        Label player1MaxSpeed = new Label("Max Speed: -");
        Label player1Acceleration = new Label("Acceleration: -");
        Label player1Handling = new Label("Handling: -");
        Label player1SpecialBehavior = new Label("Special Behavior: -");
        
        // Update Player 1 statistics when the vehicle selection changes.
        // Handle the selection event using a lambda expression.
        player1Vehicle.setOnAction(event -> {

            String vehicleName = player1Vehicle.getValue();
            vehicle selectedVehicle = createVehicle(vehicleName);

            updateVehicleStats(
                    selectedVehicle,
                    player1MaxSpeed,
                    player1Acceleration,
                    player1Handling,
                    player1SpecialBehavior
            );
        });
        
        // Create the vehicle selection controls for Player 2.
        Label player2Label = new Label("Player 2");
        ComboBox<String> player2Vehicle = new ComboBox<>();
        player2Vehicle.getItems().addAll(
            "BMW Car", "Motorcycle", "Truck"
        );
        player2Vehicle.setPromptText("Select Vehicle");
        
        // Create labels to display Player 2 vehicle statistics.
        Label player2MaxSpeed = new Label("Max Speed: -");
        Label player2Acceleration = new Label("Acceleration: -");
        Label player2Handling = new Label("Handling: -");
        Label player2SpecialBehavior = new Label("Special Behavior: -");
        
        // Update Player 2 statistics when the vehicle selection changes.
        // Handle the selection event using a lambda expression.
        player2Vehicle.setOnAction(event -> {

            String vehicleName = player2Vehicle.getValue();
            vehicle selectedVehicle = createVehicle(vehicleName);

            updateVehicleStats(
                selectedVehicle,
                player2MaxSpeed,
                player2Acceleration,
                player2Handling,
                player2SpecialBehavior
            );
        });
        
        // Group Player 1 selection controls and vehicle statistics.
        VBox player1Box = new VBox(10);
        player1Box.setAlignment(Pos.CENTER);
        player1Box.getChildren().add(player1Label);
        player1Box.getChildren().add(player1Vehicle);
        player1Box.getChildren().add(player1MaxSpeed);
        player1Box.getChildren().add(player1Acceleration);
        player1Box.getChildren().add(player1Handling);
        player1Box.getChildren().add(player1SpecialBehavior);

        // Group Player 2 selection controls and vehicle statistics.
        VBox player2Box = new VBox(10);
        player2Box.setAlignment(Pos.CENTER);
        player2Box.getChildren().add(player2Label);
        player2Box.getChildren().add(player2Vehicle);
        player2Box.getChildren().add(player2MaxSpeed);
        player2Box.getChildren().add(player2Acceleration);
        player2Box.getChildren().add(player2Handling);
        player2Box.getChildren().add(player2SpecialBehavior);
        
        // Arrange both players' selection panels side by side.
        HBox playersBox = new HBox(50);
        playersBox.setAlignment(Pos.CENTER);
        playersBox.getChildren().add(player1Box);
        playersBox.getChildren().add(player2Box);
        
        // Create the lap selection controls.
        Label lapsLabel = new Label("Number of Laps");
        ComboBox<Integer> lapsComboBox = new ComboBox<>();
        lapsComboBox.getItems().addAll(1, 3, 5);
        lapsComboBox.setPromptText("Select Laps");
        
        // Group the lap selection controls vertically.
        VBox lapsBox = new VBox(10);
        lapsBox.setAlignment(Pos.CENTER);
        lapsBox.getChildren().add(lapsLabel);
        lapsBox.getChildren().add(lapsComboBox);
        
        // Create the button used to start the race.
        Button startRaceButton = new Button("Start Race");
        
        // Read the players' selections when the Start Race button is pressed.
        startRaceButton.setOnAction(event -> {

            String player1Choice = player1Vehicle.getValue();
            String player2Choice = player2Vehicle.getValue();
            Integer selectedLaps = lapsComboBox.getValue();
            
            // Validate that all required selections are complete.
            if (player1Choice == null ||
                player2Choice == null ||
                selectedLaps == null) {
                
                // Display a warning message for incomplete selections.
                Alert alert = new Alert(Alert.AlertType.WARNING);
                alert.setTitle("Incomplete Selection");
                alert.setHeaderText(null);
                alert.setContentText("Please select both vehicles and the number of laps.");
                alert.showAndWait();
                return;
            }
            
            // Create independent vehicle objects for both players.
            vehicle player1SelectedVehicle = createVehicle(player1Choice);
            vehicle player2SelectedVehicle = createVehicle(player2Choice);
            
            // Temporarily display race data for testing.
            System.out.println("Race is ready!");
            System.out.println("Player 1: " + player1SelectedVehicle.getName());
            System.out.println("Player 2: " + player2SelectedVehicle.getName());
            System.out.println("Number of Laps: " + selectedLaps);
        });
        
        // Arrange menu elements vertically with 20 pixels of spacing.
        VBox root = new VBox(20);
        root.setAlignment(Pos.CENTER);

        // Add the menu elements to the root layout.    
        root.getChildren().add(title);
        root.getChildren().add(subtitle);
        root.getChildren().add(playersBox);
        root.getChildren().add(lapsBox);
        root.getChildren().add(startRaceButton);

        // Create the scene with an initial size of 900 x 600.
        Scene scene = new Scene(root, 900, 600);
        return scene;
    }
    
    /**
     * Creates a vehicle object based on the selected vehicle name.
     *
     * @param vehicleName the vehicle selected by the player
     * @return the corresponding vehicle object, or null if no valid selection exists
     */
    private vehicle createVehicle(String vehicleName) {

        if (vehicleName == null) {
            return null;
        }
        switch (vehicleName) {

            case "BMW Car":
                return new bmwCar();

            case "Motorcycle":
                return new motorcycle();

            case "Truck":
                return new truck();

            default:
                return null;
        }
    }
    
    /**
     * Updates the statistics labels for the selected vehicle.
     *
     * @param selectedVehicle the selected vehicle object
     * @param maxSpeedLabel the maximum speed label
     * @param accelerationLabel the acceleration label
     * @param handlingLabel the handling label
     * @param specialBehaviorLabel the special behavior label
     */
    private void updateVehicleStats(
            vehicle selectedVehicle,
            Label maxSpeedLabel,
            Label accelerationLabel,
            Label handlingLabel,
            Label specialBehaviorLabel) {

        // Reset the statistics if no vehicle is selected.
        if (selectedVehicle == null) {
            maxSpeedLabel.setText("Max Speed: -");
            accelerationLabel.setText("Acceleration: -");
            handlingLabel.setText("Handling: -");
            specialBehaviorLabel.setText("Special Behavior: -");
            return;
        }

        // Read vehicle properties and update the statistics labels.
        maxSpeedLabel.setText("Max Speed: " 
                + selectedVehicle.getMaxSpeed());    
        
        accelerationLabel.setText("Acceleration: " 
                + selectedVehicle.getAcceleration());

        handlingLabel.setText("Handling: " 
                + selectedVehicle.getHandling());

        specialBehaviorLabel.setText("Special Behavior: " 
                + selectedVehicle.getSpecialBehavior());
    }
}
