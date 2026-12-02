import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.geometry.Pos;

public class mainMenu {

    public Scene createScene() {

        Label title = new Label("Top-Down Racing Game");

        Label subtitle = new Label("Select Your Vehicles");

        VBox root = new VBox(20);

        root.setAlignment(Pos.CENTER);

        root.getChildren().add(title);
        root.getChildren().add(subtitle);

        Scene scene = new Scene(root, 900, 600);

        return scene;
    }
}