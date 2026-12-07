
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;

public class raceRenderer implements raceViewContract {

    // The canvas is where we draw the race.
    private final Canvas canvas;

    // Constructor.
    public raceRenderer(double width, double height) {
        canvas = new Canvas(width, height);
    }

    // Allows other classes to access the canvas.
    public Canvas getCanvas() {
        return canvas;
    }

    // Official rendering method required by raceViewContract.
    @Override
    public void render(raceManager manager) {

        if (manager == null) {
            return;
        }

        // Get both players.
        player playerOne = manager.getPlayerOne();
        player playerTwo = manager.getPlayerTwo();

        // Get their vehicles.
        vehicle carOne = playerOne.getAssignedVehicle();
        vehicle carTwo = playerTwo.getAssignedVehicle();

        GraphicsContext gc = canvas.getGraphicsContext2D();

        // Draw background.
        gc.setFill(Color.LIGHTGREEN);
        gc.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());

        // Draw both vehicles.
        drawVehicle(gc, carOne, Color.BLUE);
        drawVehicle(gc, carTwo, Color.RED);

        // Draw the HUD.
        drawHud(gc, manager, playerOne, playerTwo);

        // Draw countdown if available.
        String countdown = manager.getCountdownText();

        if (!countdown.isEmpty()) {
            drawCountdown(gc, countdown);
        }
    }

    // Keeps our old testing method working.
    public void render(vehicle firstVehicle, vehicle secondVehicle) {

        GraphicsContext gc = canvas.getGraphicsContext2D();

        gc.setFill(Color.LIGHTGREEN);
        gc.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());

        drawVehicle(gc, firstVehicle, Color.BLUE);
        drawVehicle(gc, secondVehicle, Color.RED);

        drawTestHud(gc, firstVehicle, secondVehicle);
    }

    // Draws one vehicle.
    private void drawVehicle(GraphicsContext gc, vehicle car, Color color) {

        if (car == null) {
            return;
        }

        gc.save();

        // Move to vehicle's center.
        gc.translate(car.getX(), car.getY());

        // Rotate according to vehicle heading.
        gc.rotate(car.getHeadingDegrees());

        gc.setFill(color);

        // Draw vehicle around its center.
        gc.fillRect(
            -car.getWidth() / 2,
            -car.getHeight() / 2,
            car.getWidth(),
            car.getHeight()
        );

        gc.restore();
    }

    // Draws the real race HUD.
    private void drawHud(
            GraphicsContext gc,
            raceManager manager,
            player playerOne,
            player playerTwo) {

        int totalLaps = manager.getTotalLaps();

        gc.setFill(Color.BLACK);
        gc.setFont(Font.font("Arial", 16));

        vehicle carOne = playerOne.getAssignedVehicle();
        vehicle carTwo = playerTwo.getAssignedVehicle();

        gc.fillText(
            playerOne.getPlayerName() + " - " +
            carOne.getName() + " | Speed: " +
            Math.round(carOne.getSpeed()) + " px/s | Lap: " +
            playerOne.getDisplayLap(totalLaps) + "/" + totalLaps,
            20, 30
        );

        gc.fillText(
            playerTwo.getPlayerName() + " - " +
            carTwo.getName() + " | Speed: " +
            Math.round(carTwo.getSpeed()) + " px/s | Lap: " +
            playerTwo.getDisplayLap(totalLaps) + "/" + totalLaps,
            20, 60
        );

        gc.fillText(
            "Time: " + manager.getFormattedRaceTime(),
            20, 90
        );
    }

    // Draws the old test HUD.
    private void drawTestHud(
            GraphicsContext gc,
            vehicle firstVehicle,
            vehicle secondVehicle) {

        gc.setFill(Color.BLACK);
        gc.setFont(Font.font("Arial", 16));

        if (firstVehicle != null) {
            gc.fillText(
                firstVehicle.getName() + " | Speed: " +
                Math.round(firstVehicle.getSpeed()) + " px/s",
                20, 30
            );
        }

        if (secondVehicle != null) {
            gc.fillText(
                secondVehicle.getName() + " | Speed: " +
                Math.round(secondVehicle.getSpeed()) + " px/s",
                20, 60
            );
        }
    }

    // Draws the countdown in the center.
    private void drawCountdown(GraphicsContext gc, String text) {

        gc.setFill(Color.WHITE);
        gc.setFont(Font.font("Arial", 64));

        gc.fillText(
            text,
            canvas.getWidth() / 2 - text.length() * 18,
            canvas.getHeight() / 2
        );
    }

    // Called when a player finishes the race.
    @Override
    public void onRaceFinished(player winner, double finishTimeSeconds) {

        if (winner == null) {
            return;
        }

        GraphicsContext gc = canvas.getGraphicsContext2D();

        // Draw a dark overlay.
        gc.setFill(Color.color(0, 0, 0, 0.7));
        gc.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());

        // Draw winner message.
        String message = winner.getPlayerName() + " WINS!";

        gc.setFill(Color.WHITE);
        gc.setFont(Font.font("Arial", 36));

        gc.fillText(
            message,
            canvas.getWidth() / 2 - message.length() * 10,
            canvas.getHeight() / 2
        );

        // Display finishing time.
        gc.setFont(Font.font("Arial", 20));

        gc.fillText(
            "Finish Time: " + String.format("%.1f", finishTimeSeconds) + " seconds",
            canvas.getWidth() / 2 - 120,
            canvas.getHeight() / 2 + 45
        );
    }
}
