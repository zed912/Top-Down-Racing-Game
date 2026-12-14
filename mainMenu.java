import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.geometry.Pos;
import javafx.scene.control.ComboBox;
import javafx.scene.layout.HBox;
import javafx.scene.control.Button;
import javafx.scene.control.Alert;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.CornerRadii;
import javafx.geometry.Insets;
import javafx.scene.text.TextAlignment;
import javafx.scene.Cursor;

/**
 * Creates the main menu interface of the racing game.
 */
public class mainMenu {
    
    // Retrieve vehicle names directly from the vehicle classes.
    private final String bmwName = new bmwCar().getName();
    private final String motorcycleName = new motorcycle().getName();
    private final String truckName = new truck().getName();
    
    /**
     * Builds and returns the main menu scene.
     */
    public Scene createScene() {
        return createScene(null);
    }

    public Scene createScene(raceStartHandler startHandler) {
        
        // Create the main menu title and subtitle.
        Label title = new Label("Top-Down Racing Game");
        Label subtitle = new Label("Select Your Vehicles");
        
        // Style the main menu title.
        title.setTextFill(Color.RED);
        title.setFont(Font.font("Arial", FontWeight.BOLD, 36));
        
        // Style the subtitle.
        subtitle.setTextFill(Color.LIGHTGRAY);
        subtitle.setFont(Font.font("Arial", FontWeight.NORMAL, 18));
        
        // Create the vehicle selection controls for Player 1.
        Label player1Label = new Label("Player 1");
        
        // Style the Player 1 heading.
        player1Label.setTextFill(Color.RED);
        player1Label.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        
        ComboBox<String> player1Vehicle = new ComboBox<>(); // Create a dropdown menu for vehicle selection.
        player1Vehicle.getItems().addAll(
            bmwName, motorcycleName, truckName
        );
        player1Vehicle.setPromptText("Select Vehicle");
        
        // Set the size of the Player 1 vehicle dropdown.
        player1Vehicle.setPrefWidth(220);
        player1Vehicle.setPrefHeight(35);
        
        // Create labels to display Player 1 vehicle statistics.
        Label player1MaxSpeed = new Label("Max Speed: -");
        Label player1Acceleration = new Label("Acceleration: -");
        Label player1Handling = new Label("Handling: -");
        Label player1SpecialBehavior = new Label("Special Behavior: -");
        
        // Style Player 1 vehicle statistics.
        player1MaxSpeed.setTextFill(Color.WHITE);
        player1Acceleration.setTextFill(Color.WHITE);
        player1Handling.setTextFill(Color.WHITE);
        player1SpecialBehavior.setTextFill(Color.LIGHTGRAY);
        
        // Wrap and center long special behavior descriptions.
        player1SpecialBehavior.setWrapText(true);
        player1SpecialBehavior.setTextAlignment(TextAlignment.CENTER);
        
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
        
        // Style the Player 2 heading.
        player2Label.setTextFill(Color.RED);
        player2Label.setFont(Font.font("Arial", FontWeight.BOLD, 24));

        ComboBox<String> player2Vehicle = new ComboBox<>();
        player2Vehicle.getItems().addAll(
            bmwName, motorcycleName, truckName
        );
        player2Vehicle.setPromptText("Select Vehicle");
        
        // Set the size of the Player 2 vehicle dropdown.
        player2Vehicle.setPrefWidth(220);
        player2Vehicle.setPrefHeight(35);
        
        // Create labels to display Player 2 vehicle statistics.
        Label player2MaxSpeed = new Label("Max Speed: -");
        Label player2Acceleration = new Label("Acceleration: -");
        Label player2Handling = new Label("Handling: -");
        Label player2SpecialBehavior = new Label("Special Behavior: -");
        
        // Style Player 2 vehicle statistics.
        player2MaxSpeed.setTextFill(Color.WHITE);
        player2Acceleration.setTextFill(Color.WHITE);
        player2Handling.setTextFill(Color.WHITE);
        player2SpecialBehavior.setTextFill(Color.LIGHTGRAY);
        
        // Wrap and center long special behavior descriptions.
        player2SpecialBehavior.setWrapText(true);
        player2SpecialBehavior.setTextAlignment(TextAlignment.CENTER);
        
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
        player1Box.setAlignment(Pos.TOP_CENTER);
        
        // Style the Player 1 card background.
        player1Box.setBackground(new Background(
            new BackgroundFill(
                Color.web("#242424"),
                new CornerRadii(15),
                Insets.EMPTY
            )
        ));
        player1Box.setPadding(new Insets(20));
        
        // Set a fixed width for the Player 1 card.
        player1Box.setPrefWidth(350);
        player1Box.setMinWidth(350);
        player1Box.setMaxWidth(350);
        
        // Set a fixed height for the Player 1 card.
        player1Box.setPrefHeight(280);
        player1Box.setMinHeight(280);
        player1Box.setMaxHeight(280);
        
        player1Box.getChildren().add(player1Label);
        player1Box.getChildren().add(player1Vehicle);
        player1Box.getChildren().add(player1MaxSpeed);
        player1Box.getChildren().add(player1Acceleration);
        player1Box.getChildren().add(player1Handling);
        player1Box.getChildren().add(player1SpecialBehavior);

        // Group Player 2 selection controls and vehicle statistics.
        VBox player2Box = new VBox(10);
        player2Box.setAlignment(Pos.TOP_CENTER);
        
        // Style the Player 2 card background.
        player2Box.setBackground(new Background(
            new BackgroundFill(
                Color.web("#242424"),
                new CornerRadii(15),
                Insets.EMPTY
            )
        ));
        player2Box.setPadding(new Insets(20));
        
        // Set a fixed width for the Player 2 card.
        player2Box.setPrefWidth(350);
        player2Box.setMinWidth(350);
        player2Box.setMaxWidth(350);
        
        // Set a fixed height for the Player 2 card.
        player2Box.setPrefHeight(280);
        player2Box.setMinHeight(280);
        player2Box.setMaxHeight(280);
        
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
        
        // Style the lap selection heading.
        lapsLabel.setTextFill(Color.WHITE);
        lapsLabel.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        
        ComboBox<Integer> lapsComboBox = new ComboBox<>();
        lapsComboBox.getItems().addAll(1, 3, 5);
        lapsComboBox.setPromptText("Select Laps");
        
        // Set the size of the lap selection dropdown.
        lapsComboBox.setPrefWidth(150);
        lapsComboBox.setPrefHeight(35);
        
        // Group the lap selection controls vertically.
        VBox lapsBox = new VBox(10);
        lapsBox.setAlignment(Pos.CENTER);
        lapsBox.getChildren().add(lapsLabel);
        lapsBox.getChildren().add(lapsComboBox);
        
        // Create the button used to start the race.
        Button startRaceButton = new Button("Start Race");
        
        // Style the Start Race button.
        startRaceButton.setPrefWidth(220);
        startRaceButton.setPrefHeight(50);
        startRaceButton.setTextFill(Color.WHITE);
        startRaceButton.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        
        // Set the button background.
        startRaceButton.setBackground(new Background(
            new BackgroundFill(
                Color.web("#DC2626"),
                new CornerRadii(10),
                Insets.EMPTY
            )
        ));
        
        // Change the cursor when hovering over the button.
        startRaceButton.setCursor(Cursor.HAND);
        
        // Change the button color when the mouse enters.
        startRaceButton.setOnMouseEntered(event -> {

            startRaceButton.setBackground(new Background(
                new BackgroundFill(
                    Color.web("#EF4444"),
                    new CornerRadii(10),
                    Insets.EMPTY
                )
            ));
        });
        
        // Restore the original color when the mouse exits.
        startRaceButton.setOnMouseExited(event -> {

            startRaceButton.setBackground(new Background(
                new BackgroundFill(
                    Color.web("#DC2626"),
                    new CornerRadii(10),
                    Insets.EMPTY
                )
            ));
        });
        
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

            if (startHandler != null) {
                startHandler.onStartRace(player1SelectedVehicle, player2SelectedVehicle, selectedLaps);
                return;
            }

            // Temporarily display race data for testing.
            System.out.println("Race is ready!");
            System.out.println("Player 1: " + player1SelectedVehicle.getName());
            System.out.println("Player 2: " + player2SelectedVehicle.getName());
            System.out.println("Number of Laps: " + selectedLaps);
        });
        
        // Arrange menu elements vertically with 20 pixels of spacing.
        VBox root = new VBox(20);
        root.setAlignment(Pos.CENTER);
        
        // Set the main menu background.
        root.setBackground(new Background(
            new BackgroundFill(
                Color.web("#101010"),
                CornerRadii.EMPTY,
                Insets.EMPTY
            )
        ));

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

        if (vehicleName.equals(bmwName)) {
            return new bmwCar();
        }

        if (vehicleName.equals(motorcycleName)) {
            return new motorcycle();
        }

        if (vehicleName.equals(truckName)) {
            return new truck();
        }

        return null;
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
