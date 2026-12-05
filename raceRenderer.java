
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

public class raceRenderer {

    // The canvas is where we draw the race.
    private final Canvas canvas;

    // Constructor: creates the drawing area.
    public raceRenderer(double width, double height) {
        canvas = new Canvas(width, height);
    }

    // Allows other classes to access the canvas.
    public Canvas getCanvas() {
        return canvas;
    }

    // Draws both vehicles.
    public void render(vehicle firstVehicle, vehicle secondVehicle) {

        GraphicsContext gc = canvas.getGraphicsContext2D();

        // Draw the background.
        gc.setFill(Color.LIGHTGREEN);
        gc.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());

        // Draw the first vehicle in blue.
        drawVehicle(gc, firstVehicle, Color.BLUE);

        // Draw the second vehicle in red.
        drawVehicle(gc, secondVehicle, Color.RED);
        drawHud(gc, firstVehicle, secondVehicle);
    }
// Draw the HUD information.
private void drawHud(GraphicsContext gc, vehicle firstVehicle, vehicle secondVehicle) {

    gc.setFill(Color.BLACK);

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
            20, 55
        );
    }
}
    // Draws one vehicle using its information.
    private void drawVehicle(GraphicsContext gc, vehicle car, Color color) {

        if (car == null) {
            return;
        }

        // Save the current drawing settings.
        gc.save();

        // Move to the vehicle's center position.
        gc.translate(car.getX(), car.getY());

        // Rotate according to the vehicle's heading.
        gc.rotate(car.getHeadingDegrees());

        // Choose the vehicle's color.
        gc.setFill(color);

        // Draw the vehicle around its center.
        gc.fillRect(
            -car.getWidth() / 2,
            -car.getHeight() / 2,
            car.getWidth(),
            car.getHeight()
        );

        // Restore the previous drawing settings.
        gc.restore();
    }
}
