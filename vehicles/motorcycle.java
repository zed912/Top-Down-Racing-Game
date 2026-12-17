package vehicles;

public class motorcycle extends vehicle {
    public motorcycle() {
        super("Motorcycle", 200, 110, 9, 115, 38, 16);
    }

    @Override
    public void onCollision() {
        reduceSpeed(0.28); // Lose 60% of current speed.
    }

    @Override
    public String getSpecialBehavior() {
        return "Loses 60% speed on collision";
    }
}

