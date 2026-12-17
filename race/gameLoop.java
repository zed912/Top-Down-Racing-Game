package race;

import vehicles.*;
import track.*;
import objects.*;

import javafx.animation.AnimationTimer;

/**
 * Drives the real-time JavaFX game loop using AnimationTimer.
 * Computes clamped deltaSeconds, updates raceManager, and triggers HUD/view rendering.
 */
public class gameLoop {
    private static final double maxDeltaSeconds = 0.05;
    private static final double nanosPerSecond = 1_000_000_000.0;

    private final raceManager manager;
    private final raceViewContract raceView;
    private final AnimationTimer timer;

    private long lastFrameNanos = 0L;
    private boolean running = false;
    private boolean finishNotified = false;

    public gameLoop(raceManager manager, raceViewContract raceView) {
        if (manager == null) {
            throw new IllegalArgumentException("manager must not be null.");
        }
        this.manager = manager;
        this.raceView = raceView;
        this.timer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                onFrame(now);
            }
        };
    }

    /**
     * Starts the race and begins the AnimationTimer loop.
     */
    public void start() {
        manager.startRace();
        finishNotified = false;
        lastFrameNanos = 0L;
        if (raceView != null) {
            raceView.render(manager);
        }
        running = true;
        timer.start();
    }

    /**
     * Restarts the race from the beginning and ensures the loop is running.
     */
    public void restart() {
        timer.stop();
        manager.restartRace();
        finishNotified = false;
        lastFrameNanos = 0L;
        if (raceView != null) {
            raceView.render(manager);
        }
        running = true;
        timer.start();
    }

    /**
     * Stops the AnimationTimer and halts active race motion (e.g., Back to Menu).
     */
    public void stop() {
        timer.stop();
        running = false;
        lastFrameNanos = 0L;
        manager.stopRace();
    }

    private void onFrame(long nowNanos) {
        if (lastFrameNanos == 0L) {
            lastFrameNanos = nowNanos;
            return;
        }

        double rawDeltaSeconds = (nowNanos - lastFrameNanos) / nanosPerSecond;
        lastFrameNanos = nowNanos;
        double deltaSeconds = Math.max(0.0, Math.min(rawDeltaSeconds, maxDeltaSeconds));

        manager.update(deltaSeconds);

        if (raceView != null) {
            raceView.render(manager);
        }

        if (manager.isRaceFinished() && !finishNotified) {
            finishNotified = true;
            timer.stop();
            running = false;
            if (raceView != null) {
                raceView.onRaceFinished(manager.getWinner(), manager.getElapsedRaceSeconds());
            }
        }
    }

    public boolean isRunning() {
        return running;
    }

    public raceManager getManager() {
        return manager;
    }
}
