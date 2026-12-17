package track;

import vehicles.*;
import objects.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

/**
 * A closed oval circuit with four ordered checkpoint gates, a finish line, a
 * starting grid, and grass/wall bounds. Coordinates use the vehicle centre; +x
 * points right and +y points down.
 */
public final class track implements raceTrackContract {

    private static final double defaultWidth = 900.0;
    private static final double defaultHeight = 600.0;
    private static final double outerRadiusXRatio = 0.44;
    private static final double outerRadiusYRatio = 0.40;
    private static final double innerRadiusXRatio = 0.22;
    private static final double innerRadiusYRatio = 0.16;
    private static final double finishLineHalfWidth = 8.0;

    private final double width;
    private final double height;
    private final double centerX;
    private final double centerY;
    private final double outerRadiusX;
    private final double outerRadiusY;
    private final double innerRadiusX;
    private final double innerRadiusY;
    private final double middleRadiusX;
    private final double middleRadiusY;
    private final double startX;
    private final double startYOne;
    private final double startYTwo;
    private final checkpoint finishLine;
    private final List<checkpoint> checkpoints;
    private final List<trackObjectContract> trackObjects;
    private final Map<vehicle, double[]> lastFinishLinePositions;

    public track() {
        this(defaultWidth, defaultHeight);
    }

    public track(double width, double height) {
        requirePositive(width, "width");
        requirePositive(height, "height");
        if (width < 500 || height < 400) {
            throw new IllegalArgumentException("Track needs a canvas at least 500 by 400 pixels.");
        }

        this.width = width;
        this.height = height;
        centerX = width / 2.0;
        centerY = height / 2.0;
        outerRadiusX = width * outerRadiusXRatio;
        outerRadiusY = height * outerRadiusYRatio;
        innerRadiusX = width * innerRadiusXRatio;
        innerRadiusY = height * innerRadiusYRatio;
        middleRadiusX = (outerRadiusX + innerRadiusX) / 2.0;
        middleRadiusY = (outerRadiusY + innerRadiusY) / 2.0;

        startX = centerX - 42.0;
        startYOne = centerY - middleRadiusY - 18.0;
        startYTwo = centerY - middleRadiusY + 18.0;

        List<checkpoint> gates = new ArrayList<>();
        // Travel clockwise: right side, bottom, left side, then the top gate.
        gates.add(new checkpoint("Checkpoint 1", centerX + middleRadiusX,
                centerY, outerRadiusX - innerRadiusX, 42.0));
        gates.add(new checkpoint("Checkpoint 2", centerX,
                centerY + middleRadiusY, 70.0, outerRadiusY - innerRadiusY));
        gates.add(new checkpoint("Checkpoint 3", centerX - middleRadiusX,
                centerY, outerRadiusX - innerRadiusX, 42.0));
        double checkpointFourX = centerX - 105.0;
        double checkpointFourOffsetX = (checkpointFourX - centerX) / middleRadiusX;
        double checkpointFourY = centerY - middleRadiusY
                * Math.sqrt(1.0 - checkpointFourOffsetX * checkpointFourOffsetX);
        gates.add(new checkpoint("Checkpoint 4", checkpointFourX,
                checkpointFourY, 28.0, outerRadiusY - innerRadiusY));
        checkpoints = Collections.unmodifiableList(gates);

        finishLine = new checkpoint("Finish Line", centerX,
                centerY - middleRadiusY, finishLineHalfWidth * 2.0,
                outerRadiusY - innerRadiusY);
        trackObjects = new ArrayList<>();
        lastFinishLinePositions = new IdentityHashMap<>();

        // Calculate three positions around the oval road.
        double diagonalX = middleRadiusX * Math.sqrt(0.5);
        double diagonalY = middleRadiusY * Math.sqrt(0.5);

        // Add a boost on the lower-right section of the road.
        addTrackObject(new boost(
                centerX + diagonalX,
                centerY + diagonalY,
                48,
                30,
                1.5,
                3.0
        ));

        // Add an obstacle on the lower-left section.
        addTrackObject(new obstacle(
                centerX - diagonalX,
                centerY + diagonalY,
                36,
                36
        ));

        // Add an oil spill on the upper-left section.
        addTrackObject(new oilSpill(
                centerX - diagonalX,
                centerY - diagonalY,
                56,
                32,
                2.0
        ));
    }

    @Override
    public double getPlayerOneStartX() {
        return startX;
    }

    @Override
    public double getPlayerOneStartY() {
        return startYOne;
    }

    @Override
    public double getPlayerOneStartHeadingDegrees() {
        return 0.0;
    }

    @Override
    public double getPlayerTwoStartX() {
        return startX;
    }

    @Override
    public double getPlayerTwoStartY() {
        return startYTwo;
    }

    @Override
    public double getPlayerTwoStartHeadingDegrees() {
        return 0.0;
    }

    @Override
    public void enforceBounds(vehicle targetVehicle) {
        if (targetVehicle == null) {
            return;
        }

        double halfWidth = targetVehicle.getWidth() / 2.0;
        double halfHeight = targetVehicle.getHeight() / 2.0;
        double x = clamp(targetVehicle.getX(), halfWidth, width - halfWidth);
        double y = clamp(targetVehicle.getY(), halfHeight, height - halfHeight);
        boolean hitBoundary = x != targetVehicle.getX() || y != targetVehicle.getY();
        if (hitBoundary) {
            targetVehicle.setPosition(x, y);
        }

        double angleRad = Math.toRadians(targetVehicle.getHeadingDegrees());
        double cos = Math.abs(Math.cos(angleRad));
        double sin = Math.abs(Math.sin(angleRad));
        double halfLength = targetVehicle.getWidth() / 2.0;
        double halfThickness = targetVehicle.getHeight() / 2.0;

        double halfExtentX = halfLength * cos + halfThickness * sin;
        double halfExtentY = halfLength * sin + halfThickness * cos;

        double outerScale = ellipseScale(x, y, outerRadiusX - halfExtentX, outerRadiusY - halfExtentY);
        double innerScale = ellipseScale(x, y, innerRadiusX + halfExtentX, innerRadiusY + halfExtentY);
        boolean onGrass = outerScale > 1.0 || innerScale < 1.0;
        if (!onGrass && !hitBoundary) {
            return;
        }

        // Grass slows the vehicle slightly on contact
        targetVehicle.reduceSpeed(0.985);

        if (outerScale > 1.0) {
            placeOnEllipse(targetVehicle, outerRadiusX - halfExtentX, outerRadiusY - halfExtentY, 1.0);
        } else if (innerScale < 1.0) {
            placeOnEllipse(targetVehicle, innerRadiusX + halfExtentX, innerRadiusY + halfExtentY, 1.0);
        }
    }

    @Override
    public int getCheckpointCount() {
        return checkpoints.size();
    }

    @Override
    public boolean hasReachedCheckpoint(vehicle targetVehicle, int checkpointIndex) {
        if (targetVehicle == null || checkpointIndex < 0
                || checkpointIndex >= checkpoints.size()) {
            return false;
        }
        return checkpoints.get(checkpointIndex).intersects(targetVehicle);
    }

    /**
     * Counts only a left-to-right crossing of the finish gate, preventing
     * reverse-line lap farming.
     */
    @Override
    public boolean hasCrossedFinishLine(vehicle targetVehicle) {
        if (targetVehicle == null) {
            return false;
        }
        double currentX = targetVehicle.getX();
        double currentY = targetVehicle.getY();
        double[] previous = lastFinishLinePositions.put(targetVehicle,
                new double[]{currentX, currentY});
        if (previous == null || previous[0] >= centerX || currentX < centerX || currentX <= previous[0]) {
            return false;
        }

        double fraction = (centerX - previous[0]) / (currentX - previous[0]);
        double crossingY = previous[1] + fraction * (currentY - previous[1]);
        return Math.abs(crossingY - finishLine.getCenterY())
                <= finishLine.getHeight() / 2.0 + targetVehicle.getHeight() / 2.0;
    }

    @Override
    public List<? extends trackObjectContract> getTrackObjects() {
        return Collections.unmodifiableList(trackObjects);
    }

    /**
     * Adds an obstacle/boost supplied by the member responsible for track
     * objects.
     */
    public void addTrackObject(trackObjectContract trackObject) {
        if (trackObject == null) {
            throw new IllegalArgumentException("trackObject must not be null.");
        }
        trackObjects.add(trackObject);
    }

    @Override
    public void resetTrack() {
        raceTrackContract.super.resetTrack();
        lastFinishLinePositions.clear();
    }

    public double getWidth() {
        return width;
    }

    public double getHeight() {
        return height;
    }

    public double getCenterX() {
        return centerX;
    }

    public double getCenterY() {
        return centerY;
    }

    public double getOuterRadiusX() {
        return outerRadiusX;
    }

    public double getOuterRadiusY() {
        return outerRadiusY;
    }

    public double getInnerRadiusX() {
        return innerRadiusX;
    }

    public double getInnerRadiusY() {
        return innerRadiusY;
    }

    public List<checkpoint> getCheckpoints() {
        return checkpoints;
    }

    public checkpoint getFinishLine() {
        return finishLine;
    }

    /**
     * Returns whether a point lies on the road ring (useful for the
     * renderer/debug mode).
     */
    public boolean isPointOnRoad(double x, double y) {
        return ellipseScale(x, y, outerRadiusX, outerRadiusY) <= 1.0
                && ellipseScale(x, y, innerRadiusX, innerRadiusY) >= 1.0;
    }

    private void placeOnEllipse(vehicle targetVehicle, double radiusX,
            double radiusY, double targetScale) {
        double dx = targetVehicle.getX() - centerX;
        double dy = targetVehicle.getY() - centerY;
        double scale = ellipseScale(targetVehicle.getX(), targetVehicle.getY(), radiusX, radiusY);
        if (scale == 0.0) {
            targetVehicle.setPosition(centerX, centerY - radiusY * targetScale);
            return;
        }
        double factor = targetScale / scale;
        targetVehicle.setPosition(centerX + dx * factor, centerY + dy * factor);
    }

    private double ellipseScale(double x, double y, double radiusX, double radiusY) {
        double normalizedX = (x - centerX) / radiusX;
        double normalizedY = (y - centerY) / radiusY;
        return Math.sqrt(normalizedX * normalizedX + normalizedY * normalizedY);
    }

    private static double clamp(double value, double minimum, double maximum) {
        return Math.max(minimum, Math.min(value, maximum));
    }

    private static void requirePositive(double value, String name) {
        if (!Double.isFinite(value) || value <= 0.0) {
            throw new IllegalArgumentException(name + " must be finite and positive.");
        }
    }
      }
