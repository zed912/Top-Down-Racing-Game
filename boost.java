public class boost implements trackObject {

    private final double multiplier;
    private final double durationSeconds;

    public boost(double multiplier, double durationSeconds) {
        if (multiplier <= 1) {
            throw new IllegalArgumentException("Multiplier must be greater than 1");
        }

        if (durationSeconds <= 0) {
            throw new IllegalArgumentException("Duration must be positive");
        }

        this.multiplier = multiplier;
        this.durationSeconds = durationSeconds;
    }

    @Override
    public void applyEffect(vehicle v) {
        v.setSpeedMultiplier(multiplier);
    }

    public double getMultiplier() {
        return multiplier;
    }

    public double getDurationSeconds() {
        return durationSeconds;
    }
}