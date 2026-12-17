package vehicles;

public class bmwCar extends vehicle {
    public bmwCar() {
        // Temporary drawing dimensions: length along x, thickness along y.
        super("BMW", 260, 160, 6, 130, 48, 26);
    }

    @Override
    public void onCollision() {
        reduceSpeed(0.45);  // Lose 40% of current speed.
        loseControl(0.5);   // Cannot steer for half a second.
    }

    @Override
    public String getSpecialBehavior() {
        return "Loses 40% speed and steering for 0.5s on collision";
    }
}

