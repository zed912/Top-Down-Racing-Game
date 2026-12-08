public class obstacle implements trackObject {

    @Override
    public void applyEffect(vehicle v) {
        v.onCollision();
    }

}