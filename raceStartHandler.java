/**
 * Callback triggered by {@link mainMenu} when both players and lap count are selected.
 */
@FunctionalInterface
public interface raceStartHandler {
    void onStartRace(vehicle playerOneVehicle, vehicle playerTwoVehicle, int totalLaps);
}
