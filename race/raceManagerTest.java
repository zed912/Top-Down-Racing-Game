package race;

import vehicles.*;
import track.*;
import objects.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Standalone verification suite for raceManager, player, inputSource,
 * polymorphic trackObjectContract handling, and Person 1 vehicle integration.
 */
public class raceManagerTest {

    private static class stubInputSource implements inputSource {
        private playerInput playerOneInput = playerInput.neutral();
        private playerInput playerTwoInput = playerInput.neutral();
        private boolean cleared = false;

        void setInputs(playerInput p1, playerInput p2) {
            this.playerOneInput = p1;
            this.playerTwoInput = p2;
        }

        @Override
        public playerInput getInputForPlayer(int playerNumber) {
            return (playerNumber == 1) ? playerOneInput : playerTwoInput;
        }

        @Override
        public void clearInputs() {
            cleared = true;
            playerOneInput = playerInput.neutral();
            playerTwoInput = playerInput.neutral();
        }
    }

    private static class stubObstacle implements trackObjectContract {
        private final double x;
        private final double y;
        private boolean active = true;

        stubObstacle(double x, double y) {
            this.x = x;
            this.y = y;
        }

        @Override
        public boolean intersects(vehicle targetVehicle) {
            return Math.hypot(targetVehicle.getX() - x, targetVehicle.getY() - y) < 25.0;
        }

        @Override
        public void applyEffect(vehicle targetVehicle) {
            targetVehicle.onCollision();
            active = false;
        }

        @Override
        public boolean isActive() {
            return active;
        }

        @Override
        public void reset() {
            active = true;
        }
    }

    private static class stubBoost implements trackObjectContract {
        private final double x;
        private final double y;
        private boolean padActive = true;
        private vehicle boostedVehicle;
        private double boostRemainingSeconds = 0.0;

        stubBoost(double x, double y) {
            this.x = x;
            this.y = y;
        }

        @Override
        public boolean intersects(vehicle targetVehicle) {
            return Math.hypot(targetVehicle.getX() - x, targetVehicle.getY() - y) < 25.0;
        }

        @Override
        public void applyEffect(vehicle targetVehicle) {
            targetVehicle.setSpeedMultiplier(1.5);
            boostedVehicle = targetVehicle;
            boostRemainingSeconds = 2.0;
            padActive = false;
        }

        @Override
        public void update(double deltaSeconds) {
            if (boostedVehicle != null && boostRemainingSeconds > 0.0) {
                boostRemainingSeconds -= deltaSeconds;
                if (boostRemainingSeconds <= 0.0) {
                    boostedVehicle.setSpeedMultiplier(1.0);
                    boostedVehicle = null;
                }
            }
        }

        @Override
        public boolean isActive() {
            return padActive;
        }

        @Override
        public void reset() {
            padActive = true;
            if (boostedVehicle != null) {
                boostedVehicle.setSpeedMultiplier(1.0);
                boostedVehicle = null;
            }
            boostRemainingSeconds = 0.0;
        }
    }

    private static class stubTrack implements raceTrackContract {
        private final List<trackObjectContract> objects = new ArrayList<>();
        private final double[][] checkpoints = {
            {300, 100},
            {500, 100},
            {500, 300},
            {300, 300}
        };
        private final double finishX = 100;
        private final double finishY = 100;

        void addObject(trackObjectContract obj) {
            objects.add(obj);
        }

        @Override
        public double getPlayerOneStartX() { return 80; }

        @Override
        public double getPlayerOneStartY() { return 90; }

        @Override
        public double getPlayerOneStartHeadingDegrees() { return 0; }

        @Override
        public double getPlayerTwoStartX() { return 80; }

        @Override
        public double getPlayerTwoStartY() { return 120; }

        @Override
        public double getPlayerTwoStartHeadingDegrees() { return 0; }

        @Override
        public void enforceBounds(vehicle targetVehicle) {
            double clampedX = Math.max(0, Math.min(800, targetVehicle.getX()));
            double clampedY = Math.max(0, Math.min(600, targetVehicle.getY()));
            targetVehicle.setPosition(clampedX, clampedY);
        }

        @Override
        public int getCheckpointCount() {
            return checkpoints.length;
        }

        @Override
        public boolean hasReachedCheckpoint(vehicle targetVehicle, int checkpointIndex) {
            double[] cp = checkpoints[checkpointIndex];
            return Math.hypot(targetVehicle.getX() - cp[0], targetVehicle.getY() - cp[1]) < 35.0;
        }

        @Override
        public boolean hasCrossedFinishLine(vehicle targetVehicle) {
            return Math.hypot(targetVehicle.getX() - finishX, targetVehicle.getY() - finishY) < 35.0;
        }

        @Override
        public List<? extends trackObjectContract> getTrackObjects() {
            return objects;
        }
    }

    public static void main(String[] args) {
        testCountdownBlocksMovement();
        testSimultaneousTwoPlayerMovement();
        testOrderedCheckpointsAndAntiCheat();
        testPolymorphicObjectsAndRestart();
        System.out.println("All raceManagerTest checks passed successfully!");
    }

    private static void testCountdownBlocksMovement() {
        player p1 = new player(1, "Player 1", new bmwCar());
        player p2 = new player(2, "Player 2", new truck());
        stubTrack track = new stubTrack();
        stubInputSource inputs = new stubInputSource();
        raceManager manager = new raceManager(p1, p2, track, inputs, 2);

        manager.startRace();
        inputs.setInputs(new playerInput(1, 0, 0), new playerInput(1, 0, 0));

        assertEqual("3", manager.getCountdownText(), "Initial countdown text should be 3");
        for (int i = 0; i < 20; i++) {
            manager.update(0.05); // 1.0s total
        }
        assertEqual("2", manager.getCountdownText(), "Countdown after 1s should be 2");
        assertTrue(p1.getAssignedVehicle().getX() == 80.0, "P1 must not move during countdown");
        assertTrue(p2.getAssignedVehicle().getX() == 80.0, "P2 must not move during countdown");

        for (int i = 0; i < 40; i++) {
            manager.update(0.05); // +2.0s => 3.0s total
        }
        assertTrue(manager.getCurrentState() == raceState.racing, "State should switch to racing");
        assertEqual("GO!", manager.getCountdownText(), "Countdown banner should show GO!");
    }

    private static void testSimultaneousTwoPlayerMovement() {
        player p1 = new player(1, "Player 1", new bmwCar());
        player p2 = new player(2, "Player 2", new motorcycle());
        stubTrack track = new stubTrack();
        stubInputSource inputs = new stubInputSource();
        raceManager manager = new raceManager(p1, p2, track, inputs, 1);

        manager.startRace();
        advanceSeconds(manager, 3.0);

        inputs.setInputs(new playerInput(1, 0, 0), new playerInput(1, 0, 0));
        advanceSeconds(manager, 0.5);

        assertTrue(p1.getAssignedVehicle().getX() > 80.0, "P1 BMW should move forward");
        assertTrue(p2.getAssignedVehicle().getX() > 80.0, "P2 Motorcycle should move simultaneously");
        assertTrue(p1.getAssignedVehicle().getSpeed() > p2.getAssignedVehicle().getSpeed(),
                "BMW has higher acceleration than Motorcycle");
    }

    private static void testOrderedCheckpointsAndAntiCheat() {
        player p1 = new player(1, "Player 1", new bmwCar());
        player p2 = new player(2, "Player 2", new truck());
        stubTrack track = new stubTrack();
        stubInputSource inputs = new stubInputSource();
        raceManager manager = new raceManager(p1, p2, track, inputs, 2);

        manager.startRace();
        advanceSeconds(manager, 3.0);

        // Attempt to cheat by driving directly onto finish line without checkpoints
        p1.getAssignedVehicle().setPosition(100, 100);
        manager.update(0.02);
        assertTrue(p1.getCompletedLaps() == 0, "Crossing finish without checkpoints must not count");

        // Attempt to skip checkpoint 0 and hit checkpoint 2
        p1.getAssignedVehicle().setPosition(500, 300);
        manager.update(0.02);
        assertTrue(p1.getCurrentCheckpointIndex() == 0, "Out-of-order checkpoint must not advance");

        // Cross checkpoints 0, 1, 2, 3 in order, then finish line => Lap 1 complete
        double[][] coords = {{300, 100}, {500, 100}, {500, 300}, {300, 300}};
        for (double[] cp : coords) {
            p1.getAssignedVehicle().setPosition(cp[0], cp[1]);
            manager.update(0.02);
        }
        assertTrue(p1.hasCompletedAllCheckpoints(4), "All 4 checkpoints should be marked complete");

        p1.getAssignedVehicle().setPosition(100, 100);
        manager.update(0.02);
        assertTrue(p1.getCompletedLaps() == 1, "Lap 1 should count after all ordered checkpoints");
        assertTrue(p1.getCurrentCheckpointIndex() == 0, "Checkpoint index resets for Lap 2");
        assertTrue(!manager.isRaceFinished(), "Race continues for Lap 2 of 2");

        // Complete Lap 2 => P1 wins
        for (double[] cp : coords) {
            p1.getAssignedVehicle().setPosition(cp[0], cp[1]);
            manager.update(0.02);
        }
        p1.getAssignedVehicle().setPosition(100, 100);
        manager.update(0.02);

        assertTrue(manager.isRaceFinished(), "Race should finish after required laps");
        assertTrue(manager.getWinner() == p1, "Player 1 should be declared winner");
        assertTrue(p1.getAssignedVehicle().getSpeed() == 0.0, "Vehicles stop when race ends");
        assertTrue(inputs.cleared, "Inputs are cleared when race ends");
    }

    private static void testPolymorphicObjectsAndRestart() {
        player p1 = new player(1, "Player 1", new bmwCar());
        player p2 = new player(2, "Player 2", new truck());
        stubTrack track = new stubTrack();
        stubObstacle obstacle = new stubObstacle(220, 90);
        stubBoost boost = new stubBoost(260, 90);
        track.addObject(obstacle);
        track.addObject(boost);

        stubInputSource inputs = new stubInputSource();
        raceManager manager = new raceManager(p1, p2, track, inputs, 1);
        manager.startRace();
        advanceSeconds(manager, 3.0);

        inputs.setInputs(new playerInput(1, 0, 0), new playerInput(0, 0, 0));
        advanceSeconds(manager, 0.5);
        double speedBeforeHit = p1.getAssignedVehicle().getSpeed();

        // Hit obstacle (BMW loses 40% speed + 0.5s steering control)
        p1.getAssignedVehicle().setPosition(220, 90);
        manager.update(0.02);
        assertTrue(!obstacle.isActive(), "Obstacle handled polymorphically");
        assertTrue(p1.getAssignedVehicle().getSpeed() < speedBeforeHit, "Obstacle slowed BMW");
        assertTrue(!p1.getAssignedVehicle().canSteer(), "BMW lost steering control after collision");

        // Hit boost pad, then let 2.1s elapse so boost timer expires
        p1.getAssignedVehicle().setPosition(260, 90);
        manager.update(0.02);
        assertTrue(p1.getAssignedVehicle().getSpeedMultiplier() == 1.5, "Boost multiplier applied");
        advanceSeconds(manager, 2.1);
        assertTrue(p1.getAssignedVehicle().getSpeedMultiplier() == 1.0, "Boost expired back to 1.0");

        // Restart race
        manager.restartRace();
        assertTrue(manager.getCurrentState() == raceState.countdown, "Restart returns to countdown");
        assertTrue(manager.getWinner() == null, "Winner cleared on restart");
        assertTrue(manager.getElapsedRaceSeconds() == 0.0, "Timer cleared on restart");
        assertTrue(p1.getCompletedLaps() == 0 && p1.getCurrentCheckpointIndex() == 0,
                "Player progress reset on restart");
        assertTrue(p1.getAssignedVehicle().getX() == 80.0 && p1.getAssignedVehicle().getSpeed() == 0.0,
                "Vehicle reset to starting line");
        assertTrue(obstacle.isActive() && boost.isActive(), "Track objects reset on restart");
    }

    private static void advanceSeconds(raceManager manager, double seconds) {
        int steps = (int) Math.round(seconds / 0.05);
        for (int i = 0; i < steps; i++) {
            manager.update(0.05);
        }
    }

    private static void assertTrue(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError("Test failed: " + message);
        }
    }

    private static void assertEqual(String expected, String actual, String message) {
        if (!expected.equals(actual)) {
            throw new AssertionError("Test failed: " + message + " (expected=" + expected + ", actual=" + actual + ")");
        }
    }
}
