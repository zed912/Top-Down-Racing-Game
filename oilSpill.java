public class oilSpill implements trackObject {

    private final double durationSeconds;

    public oilSpill(double durationSeconds) {
        if (durationSeconds <= 0) {
            throw new IllegalArgumentException("Duration must be positive");
        }

        this.durationSeconds = durationSeconds;
    }

    @Override
    public void applyEffect(vehicle v) {
        v.loseControl(durationSeconds);
    }

    public double getDurationSeconds() {
        return durationSeconds;
    }
}