package ui;

import vehicles.*;
import track.*;
import objects.*;
import race.*;

import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import java.util.Locale;
import javafx.scene.layout.VBox;
import javafx.geometry.Pos;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.CornerRadii;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.Cursor;

/**
 * Creates the winner screen displayed after the race ends.
 */
public class winnerScreen {

   /**
     * Builds the winner screen using the race results
     * and navigation callbacks.
     *
     * @param winnerName the name of the winning player
     * @param raceTime the race completion time in seconds
     * @param onRestart the action to execute when Restart Race is clicked
     * @param onBackToMenu the action to execute when Back to Menu is clicked
     * @return the winner screen scene
     */
    
    public Scene createScene(
        String winnerName,
        double raceTime,
        Runnable onRestart,
        Runnable onBackToMenu) {
        
        // Validate required navigation callbacks.
        if (onRestart == null || onBackToMenu == null) {
            throw new IllegalArgumentException(
                "Navigation callbacks must not be null."
            );
        }
        
        // Create the trophy icon for the winner screen.
        Label trophyLabel = new Label("🏆");
        trophyLabel.setFont(Font.font(60));
        trophyLabel.setTextFill(Color.GOLD);
        
        // Create and style the race completion title.
        Label title = new Label("RACE FINISHED!");
        title.setTextFill(Color.RED);
        title.setFont(Font.font("Arial", FontWeight.BOLD, 36));
        
        // Create and style the winner heading.
        Label winnerHeading = new Label("WINNER");
        winnerHeading.setTextFill(Color.LIGHTGRAY);
        winnerHeading.setFont(Font.font("Arial", FontWeight.BOLD, 18));

        // Display and style the winning player's name.
        Label winnerLabel = new Label(winnerName);
        winnerLabel.setTextFill(Color.WHITE);
        winnerLabel.setFont(Font.font("Arial", FontWeight.BOLD, 32));
        
        // Round the race time to two decimal places.
        raceTime = Math.round(raceTime * 100) / 100.0;
        
        // Convert the race time into minutes and remaining seconds.
        int minutes = (int) (raceTime / 60);
        double seconds = raceTime % 60;
        
        // Format the race time as minutes and seconds.
        String formattedTime = String.format(Locale.US, "%02d:%05.2f", minutes, seconds);
        
        // Create and style the race time heading.
        Label timeHeading = new Label("Total Time");
        timeHeading.setTextFill(Color.LIGHTGRAY);
        timeHeading.setFont(Font.font("Arial", FontWeight.BOLD, 18));

        // Display and style the formatted race time.
        Label timeLabel = new Label(formattedTime);
        timeLabel.setTextFill(Color.GOLD);
        timeLabel.setFont(Font.font("Arial", FontWeight.BOLD, 32));
        
        // Group the race result labels vertically.
        VBox resultBox = new VBox(15);
        resultBox.setAlignment(Pos.CENTER);
        
        // Style the race result card.
        resultBox.setBackground(new Background(
            new BackgroundFill(
                Color.web("#242424"),
                new CornerRadii(15),
                Insets.EMPTY
            )
        ));
        resultBox.setPadding(new Insets(25));
        
        // Set a fixed width for the result card.
        resultBox.setPrefWidth(380);
        resultBox.setMinWidth(380);
        resultBox.setMaxWidth(380);
        
        // Add the race result labels to the card.
        resultBox.getChildren().add(winnerHeading);
        resultBox.getChildren().add(winnerLabel);
        resultBox.getChildren().add(timeHeading);
        resultBox.getChildren().add(timeLabel);
        
        // Create and style the restart race button.
        Button restartButton = new Button("Restart Race");
        restartButton.setPrefWidth(220);
        restartButton.setPrefHeight(50);
        restartButton.setTextFill(Color.WHITE);
        restartButton.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        
        // Set the restart button background.
        restartButton.setBackground(new Background(
            new BackgroundFill(
                Color.web("#DC2626"),
                new CornerRadii(10),
                Insets.EMPTY
            )
        ));

        // Change the cursor when hovering over the button.
        restartButton.setCursor(Cursor.HAND);
        
        // Change the restart button color when the mouse enters.
        restartButton.setOnMouseEntered(event -> {
            restartButton.setBackground(new Background(
                new BackgroundFill(
                    Color.web("#EF4444"),
                    new CornerRadii(10),
                    Insets.EMPTY
                )
            ));
        });

        // Restore the original restart button color.
        restartButton.setOnMouseExited(event -> {
            restartButton.setBackground(new Background(
                new BackgroundFill(
                    Color.web("#DC2626"),
                    new CornerRadii(10),
                    Insets.EMPTY
                )
            ));
        });
        
        // Execute the restart callback when the button is clicked.
        restartButton.setOnAction(event -> {
            onRestart.run();
        });
               
        // Create and style the back to menu button.
        Button backButton = new Button("Back to Menu");
        backButton.setPrefWidth(220);
        backButton.setPrefHeight(50);
        backButton.setTextFill(Color.WHITE);
        backButton.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        
        // Set the back button background.
        backButton.setBackground(new Background(
            new BackgroundFill(
                Color.web("#404040"),
                new CornerRadii(10),
                Insets.EMPTY
            )
        ));
        // Change the cursor when hovering over the button.
        backButton.setCursor(Cursor.HAND);
        
        // Change the back button color when the mouse enters.
        backButton.setOnMouseEntered(event -> {
            backButton.setBackground(new Background(
                new BackgroundFill(
                    Color.web("#606060"),
                    new CornerRadii(10),
                    Insets.EMPTY
                )
            ));
        });

        // Restore the original back button color.
        backButton.setOnMouseExited(event -> {
            backButton.setBackground(new Background(
                new BackgroundFill(
                    Color.web("#404040"),
                    new CornerRadii(10),
                    Insets.EMPTY
                )
            ));
        });
        
        // Execute the back to menu callback when the button is clicked.
        backButton.setOnAction(event -> {
            onBackToMenu.run();
        });
               
        // Create the main layout of the winner screen.
        VBox root = new VBox(20);
        root.setAlignment(Pos.CENTER);
        
        // Set the winner screen background.
        root.setBackground(new Background(
            new BackgroundFill(
                Color.web("#101010"),
                CornerRadii.EMPTY,
                Insets.EMPTY
            )
        ));
        
        // Add the elements to the main layout.
        root.getChildren().add(trophyLabel);
        root.getChildren().add(title);
        root.getChildren().add(resultBox);
        root.getChildren().add(restartButton);
        root.getChildren().add(backButton);
        
        // Create and return the winner screen scene.
        Scene scene = new Scene(root, 900, 600);
        return scene;

    }
}
