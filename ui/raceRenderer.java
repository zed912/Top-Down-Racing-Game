package ui;

import vehicles.*;
import track.*;
import objects.*;
import race.*;


import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.TextAlignment;
import java.util.function.BiConsumer;

public class raceRenderer implements raceViewContract {

    // The canvas is where we draw the race.
    private final Canvas canvas;
    private BiConsumer<player, Double> raceFinishedHandler;
    private boolean debugMode = false;

    // Constructor.
    public raceRenderer(double width, double height) {
        canvas = new Canvas(width, height);
    }
    
    // Toggles checkpoint visibility for debugging.
    public void toggleDebugMode() {
        debugMode = !debugMode;
    }

    public void setRaceFinishedHandler(
            BiConsumer<player, Double> handler) {

        this.raceFinishedHandler = handler;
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
        // Draw the actual racing track.
        drawTrack(gc, manager.getTrack());
        // Draw track objects above the road, below the vehicles.
        drawTrackObjects(gc, manager.getTrack());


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
    }// Draws the oval racing track.

    private void drawTrack(GraphicsContext gc, raceTrackContract trackInfo) {

        // Make sure the actual track implementation is available.
        if (!(trackInfo instanceof track)) {
            return;
        }

        track ovalTrack = (track) trackInfo;

        // Get track dimensions and coordinates.
        double centerX = ovalTrack.getCenterX();
        double centerY = ovalTrack.getCenterY();

        double outerX = ovalTrack.getOuterRadiusX();
        double outerY = ovalTrack.getOuterRadiusY();

        double innerX = ovalTrack.getInnerRadiusX();
        double innerY = ovalTrack.getInnerRadiusY();

        // Draw the outer road.
        gc.setFill(Color.DARKSLATEGRAY);

        gc.fillOval(
                centerX - outerX,
                centerY - outerY,
                outerX * 2,
                outerY * 2
        );

        // Draw the green grass inside the circuit.
        gc.setFill(Color.FORESTGREEN);

        gc.fillOval(
                centerX - innerX,
                centerY - innerY,
                innerX * 2,
                innerY * 2
        );

        // Draw white road boundaries.
        gc.setStroke(Color.WHITE);
        gc.setLineWidth(4);

        gc.strokeOval(
                centerX - outerX,
                centerY - outerY,
                outerX * 2,
                outerY * 2
        );

        gc.strokeOval(
                centerX - innerX,
                centerY - innerY,
                innerX * 2,
                innerY * 2
        );

        // Draw the middle road marking.
        double middleX = (outerX + innerX) / 2;
        double middleY = (outerY + innerY) / 2;

        gc.setStroke(Color.LIGHTGRAY);
        gc.setLineWidth(2);

        gc.strokeOval(
                centerX - middleX,
                centerY - middleY,
                middleX * 2,
                middleY * 2
        );

       // Draw checkpoints only when debug mode is enabled.
        if (debugMode) {

            gc.setFill(Color.color(1, 0.85, 0, 0.35));
            gc.setStroke(Color.GOLD);
            gc.setLineWidth(2);

            for (checkpoint gate : ovalTrack.getCheckpoints()) {

                double x = gate.getCenterX() - gate.getWidth() / 2;
                double y = gate.getCenterY() - gate.getHeight() / 2;

                gc.fillRect(
                        x,
                        y,
                        gate.getWidth(),
                        gate.getHeight()
                );

                gc.strokeRect(
                        x,
                        y,
                        gate.getWidth(),
                        gate.getHeight()
                );
            }
        }

        // Draw the finish line using black and white squares.
        checkpoint finish = ovalTrack.getFinishLine();

        double finishX = finish.getCenterX() - finish.getWidth() / 2;
        double finishY = finish.getCenterY() - finish.getHeight() / 2;

        double tileWidth = finish.getWidth() / 2;
        double tileHeight = finish.getHeight() / 12;

        for (int row = 0; row < 12; row++) {

            for (int col = 0; col < 2; col++) {

                if ((row + col) % 2 == 0) {
                    gc.setFill(Color.WHITE);
                } else {
                    gc.setFill(Color.BLACK);
                }

                gc.fillRect(
                        finishX + col * tileWidth,
                        finishY + row * tileHeight,
                        tileWidth,
                        tileHeight
                );
            }
        }
    }

// Draws all interactive objects on the track.
private void drawTrackObjects(
        GraphicsContext gc,
        raceTrackContract trackInfo) {

    if (trackInfo == null || trackInfo.getTrackObjects() == null) {
        return;
    }

    for (trackObjectContract object : trackInfo.getTrackObjects()) {

        if (object == null || !object.isActive()) {
            continue;
        }

        if (object instanceof boost) {
            boost item = (boost) object;
            drawBoost(gc, item.getX(), item.getY(),
                    item.getWidth(), item.getHeight());

        } else if (object instanceof obstacle) {
            obstacle item = (obstacle) object;
            drawObstacle(gc, item.getX(), item.getY(),
                    item.getWidth(), item.getHeight());

        } else if (object instanceof oilSpill) {
            oilSpill item = (oilSpill) object;
            drawOilSpill(gc, item.getX(), item.getY(),
                    item.getWidth(), item.getHeight());
        }
    }
}

// Draws a green speed boost.
private void drawBoost(GraphicsContext gc,
        double x, double y, double width, double height) {

    gc.save();

    gc.setFill(Color.DARKGREEN);
    gc.fillRoundRect(x - width / 2, y - height / 2,
            width, height, 8, 8);

    gc.setStroke(Color.LIGHTGREEN);
    gc.setLineWidth(2);
    gc.strokeRoundRect(x - width / 2, y - height / 2,
            width, height, 8, 8);

    gc.setFill(Color.WHITE);
    gc.setFont(Font.font("Arial", 18));
    gc.setTextAlign(TextAlignment.CENTER);
    gc.fillText(">>", x, y + 6);

    gc.restore();
}

// Draws a red and white obstacle.
private void drawObstacle(GraphicsContext gc,
        double x, double y, double width, double height) {

    gc.save();

    double left = x - width / 2;
    double top = y - height / 2;

    gc.setFill(Color.DARKRED);
    gc.fillRoundRect(left, top, width, height, 5, 5);

    gc.setStroke(Color.WHITE);
    gc.setLineWidth(1.5);
    gc.strokeRoundRect(left, top, width, height, 5, 5);

    gc.setFill(Color.WHITE);

    double stripeWidth = width / 7;

    for (int i = 0; i < 3; i++) {
        gc.fillRect(left + 5 + i * stripeWidth * 2,
                top + 4, stripeWidth, height - 8);
    }

    gc.restore();
}

// Draws a dark oil spill.
private void drawOilSpill(GraphicsContext gc,
        double x, double y, double width, double height) {

    gc.save();

    double left = x - width / 2;
    double top = y - height / 2;

    gc.setFill(Color.rgb(15, 17, 20, 0.95));
    gc.fillOval(left, top, width, height);

    gc.setFill(Color.rgb(42, 45, 49, 0.9));

    gc.fillOval(x - width * 0.30, y - height * 0.35,
            width * 0.45, height * 0.60);

    gc.fillOval(x + width * 0.05, y - height * 0.25,
            width * 0.30, height * 0.45);

    gc.setStroke(Color.GRAY);
    gc.setLineWidth(1);
    gc.strokeOval(left, top, width, height);

    gc.restore();
}


    // Draws one vehicle.
    private void drawVehicle(GraphicsContext gc, vehicle car, Color playerColor) {

        if (car == null) {
            return;
        }

        gc.save();

        // Move to the actual vehicle position.
        gc.translate(car.getX(), car.getY());

        // Rotate with the actual vehicle heading.
        gc.rotate(car.getHeadingDegrees());

        double width = car.getWidth();
        double height = car.getHeight();

        // Choose the design based on the selected vehicle.
        if (car instanceof bmwCar) {
            drawSportsCar(gc, playerColor, width, height);
        } else if (car instanceof motorcycle) {
            drawMotorcycle(gc, playerColor, width, height);
        } else if (car instanceof truck) {
            drawTruck(gc, playerColor, width, height);
        } else {
            drawGenericVehicle(gc, playerColor, width, height);
        }

        gc.restore();
    }

// Draws the wheels used by cars and trucks.
    private void drawWheel(
            GraphicsContext gc,
            double x,
            double y,
            double width,
            double height) {

        gc.setFill(Color.BLACK);
        gc.fillRoundRect(x, y, width, height, 3, 3);

        gc.setFill(Color.DARKGRAY);
        gc.fillRoundRect(
                x + width * 0.3,
                y + height * 0.15,
                width * 0.4,
                height * 0.7,
                2, 2
        );
    }

// Draws a sports car, such as the BMW.
    private void drawSportsCar(
            GraphicsContext gc,
            Color color,
            double width,
            double height) {

        double wheelW = width * 0.19;
        double wheelH = height * 0.25;

        // Four wheels.
        drawWheel(gc, -width * 0.31, -height * 0.49, wheelW, wheelH);
        drawWheel(gc, width * 0.22, -height * 0.49, wheelW, wheelH);
        drawWheel(gc, -width * 0.31, height * 0.25, wheelW, wheelH);
        drawWheel(gc, width * 0.22, height * 0.25, wheelW, wheelH);

        // Main car body.
        gc.setFill(color);
        gc.fillRoundRect(
                -width * 0.46, -height * 0.39,
                width * 0.92, height * 0.78,
                height * 0.55, height * 0.55
        );

        // Body outline.
        gc.setStroke(Color.BLACK);
        gc.setLineWidth(1.2);
        gc.strokeRoundRect(
                -width * 0.46, -height * 0.39,
                width * 0.92, height * 0.78,
                height * 0.55, height * 0.55
        );

        // Front hood.
        gc.setFill(color.brighter());
        gc.fillRoundRect(
                width * 0.17, -height * 0.29,
                width * 0.22, height * 0.58,
                4, 4
        );

        // Front and rear windows.
        gc.setFill(Color.rgb(25, 45, 65));
        gc.fillRoundRect(
                -width * 0.20, -height * 0.29,
                width * 0.40, height * 0.58,
                5, 5
        );

        gc.setStroke(Color.LIGHTGRAY);
        gc.setLineWidth(0.8);
        gc.strokeLine(
                width * 0.02, -height * 0.29,
                width * 0.02, height * 0.29
        );

        // Headlights.
        gc.setFill(Color.LIGHTYELLOW);
        gc.fillRoundRect(
                width * 0.39, -height * 0.31,
                width * 0.06, height * 0.19,
                3, 3
        );
        gc.fillRoundRect(
                width * 0.39, height * 0.12,
                width * 0.06, height * 0.19,
                3, 3
        );

        // Rear lights.
        gc.setFill(Color.RED);
        gc.fillRoundRect(
                -width * 0.45, -height * 0.31,
                width * 0.05, height * 0.19,
                2, 2
        );
        gc.fillRoundRect(
                -width * 0.45, height * 0.12,
                width * 0.05, height * 0.19,
                2, 2
        );
    }

// Draws a motorcycle with two wheels and a rider.
    private void drawMotorcycle(
            GraphicsContext gc,
            Color color,
            double width,
            double height) {

        // Rear and front wheels.
        gc.setFill(Color.BLACK);
        gc.fillRoundRect(
                -width * 0.47, -height * 0.20,
                width * 0.27, height * 0.40,
                4, 4
        );

        gc.fillRoundRect(
                width * 0.20, -height * 0.20,
                width * 0.27, height * 0.40,
                4, 4
        );

        // Wheels' metallic centers.
        gc.setFill(Color.LIGHTGRAY);
        gc.fillOval(
                -width * 0.44, -height * 0.10,
                width * 0.20, height * 0.20
        );
        gc.fillOval(
                width * 0.24, -height * 0.10,
                width * 0.20, height * 0.20
        );

        // Main motorcycle body.
        gc.setFill(color);
        gc.fillRoundRect(
                -width * 0.18, -height * 0.27,
                width * 0.42, height * 0.54,
                5, 5
        );

        // Rider's seat.
        gc.setFill(Color.DARKSLATEGRAY);
        gc.fillRoundRect(
                -width * 0.12, -height * 0.15,
                width * 0.20, height * 0.30,
                4, 4
        );

        // Rider's helmet.
        gc.setFill(Color.WHITE);
        gc.fillOval(
                width * 0.04, -height * 0.20,
                height * 0.32, height * 0.40
        );

        // Handlebar.
        gc.setStroke(Color.SILVER);
        gc.setLineWidth(1.5);
        gc.strokeLine(
                width * 0.28, -height * 0.34,
                width * 0.28, height * 0.34
        );

        // Front headlight.
        gc.setFill(Color.LIGHTYELLOW);
        gc.fillOval(
                width * 0.36, -height * 0.12,
                width * 0.09, height * 0.24
        );
    }

// Draws a truck with a cargo section and cabin.
    private void drawTruck(
            GraphicsContext gc,
            Color color,
            double width,
            double height) {

        double wheelW = width * 0.17;
        double wheelH = height * 0.27;

        // Four wheels.
        drawWheel(gc, -width * 0.32, -height * 0.49, wheelW, wheelH);
        drawWheel(gc, width * 0.27, -height * 0.49, wheelW, wheelH);
        drawWheel(gc, -width * 0.32, height * 0.22, wheelW, wheelH);
        drawWheel(gc, width * 0.27, height * 0.22, wheelW, wheelH);

        // Cargo section.
        gc.setFill(color.darker());
        gc.fillRoundRect(
                -width * 0.43, -height * 0.40,
                width * 0.53, height * 0.80,
                4, 4
        );

        gc.setStroke(Color.BLACK);
        gc.setLineWidth(1.2);
        gc.strokeRoundRect(
                -width * 0.43, -height * 0.40,
                width * 0.53, height * 0.80,
                4, 4
        );

        // Cargo panel divisions.
        gc.setStroke(Color.LIGHTGRAY);
        gc.setLineWidth(0.8);

        gc.strokeLine(
                -width * 0.30, -height * 0.34,
                -width * 0.30, height * 0.34
        );

        // Driver cabin.
        gc.setFill(color);
        gc.fillRoundRect(
                width * 0.08, -height * 0.42,
                width * 0.36, height * 0.84,
                5, 5
        );

        gc.setStroke(Color.BLACK);
        gc.strokeRoundRect(
                width * 0.08, -height * 0.42,
                width * 0.36, height * 0.84,
                5, 5
        );

        // Windshield.
        gc.setFill(Color.rgb(25, 45, 65));
        gc.fillRoundRect(
                width * 0.29, -height * 0.30,
                width * 0.12, height * 0.60,
                3, 3
        );

        // Headlights.
        gc.setFill(Color.LIGHTYELLOW);
        gc.fillRoundRect(
                width * 0.42, -height * 0.30,
                width * 0.05, height * 0.18,
                2, 2
        );

        gc.fillRoundRect(
                width * 0.42, height * 0.12,
                width * 0.05, height * 0.18,
                2, 2
        );
    }

// Fallback for any vehicle type not recognized above.
    private void drawGenericVehicle(
            GraphicsContext gc,
            Color color,
            double width,
            double height) {

        gc.setFill(Color.BLACK);
        gc.fillRoundRect(
                -width * 0.48, -height * 0.48,
                width * 0.96, height * 0.96,
                6, 6
        );

        gc.setFill(color);
        gc.fillRoundRect(
                -width * 0.40, -height * 0.40,
                width * 0.80, height * 0.80,
                6, 6
        );

        gc.setFill(Color.LIGHTBLUE);
        gc.fillRoundRect(
                width * 0.05, -height * 0.27,
                width * 0.25, height * 0.54,
                4, 4
        );
    }

    // Draws the real race HUD.
    private void drawHud(
            GraphicsContext gc,
            raceManager manager,
            player playerOne,
            player playerTwo) {
        int totalLaps = manager.getTotalLaps();
        int totalCheckpoints = manager.getTrack().getCheckpointCount();
        gc.save();

        double width = canvas.getWidth();

        // Draw the two player information panels.
        drawPlayerHud(
                gc, playerOne, "PLAYER 1",
                Color.DODGERBLUE, 12, 8, totalLaps, totalCheckpoints
        );

        drawPlayerHud(
                gc, playerTwo, "PLAYER 2",
                Color.ORANGERED, width - 257, 8, totalLaps, totalCheckpoints
        );

        // Draw the central race timer panel.
        double timerWidth = 150;
        double timerX = (width - timerWidth) / 2;

        gc.setFill(Color.color(0.03, 0.05, 0.07, 0.92));
        gc.fillRoundRect(timerX, 8, timerWidth, 44, 10, 10);

        gc.setTextAlign(TextAlignment.CENTER);

        gc.setFill(Color.LIGHTGRAY);
        gc.setFont(Font.font("Arial", 9));
        gc.fillText("RACE TIME", width / 2, 23);

        gc.setFill(Color.WHITE);
        gc.setFont(Font.font("Arial", 17));
        gc.fillText(
                manager.getFormattedRaceTime(),
                width / 2,
                43
        );

        gc.setTextAlign(TextAlignment.LEFT);

        gc.restore();
    }

// Draws an individual player's HUD panel.
    private void drawPlayerHud(
        GraphicsContext gc,
        player targetPlayer,
        String label,
        Color accent,
        double x,
        double y,
        int totalLaps,
        int totalCheckpoints
    ) {

        vehicle car = targetPlayer.getAssignedVehicle();

        double panelWidth = 245;
        double panelHeight = 60;

        // Dark translucent panel.
        gc.setFill(Color.color(0.03, 0.05, 0.07, 0.92));

        gc.fillRoundRect(
                x, y,
                panelWidth, panelHeight,
                10, 10
        );

        // Player colour accent.
        gc.setFill(accent);

        gc.fillRoundRect(
                x, y + 7,
                5, panelHeight - 14,
                5, 5
        );

        // Player and vehicle name.
        gc.setFill(Color.WHITE);
        gc.setFont(Font.font("Arial", 12));

        gc.fillText(
                label + "  |  "
                + targetPlayer.getPlayerName() + "  |  "
                + car.getName(),
                x + 13,
                y + 17
        );

        // Speed and lap information.
        gc.setFill(Color.LIGHTGRAY);
        gc.setFont(Font.font("Arial", 11));

        gc.fillText(
                "SPEED: "
                + Math.round(Math.abs(car.getSpeed()))
                + " px/s     LAP: "
                + targetPlayer.getDisplayLap(totalLaps)
                + "/" + totalLaps,
                x + 13,
                y + 35
        );

        // Checkpoint progress for the current player.
        gc.setFill(Color.GOLD);
        gc.setFont(Font.font("Arial", 11));

        gc.fillText(
                "CHECKPOINTS: "
                + targetPlayer.getCurrentCheckpointIndex()
                + "/" + totalCheckpoints,
                x + 13,
                y + 51
        );
    }    // Draws the countdown in the center.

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

        if (raceFinishedHandler != null) {
            raceFinishedHandler.accept(winner, finishTimeSeconds);
        }
    }
}
