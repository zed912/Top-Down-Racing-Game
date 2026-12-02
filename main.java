import javafx.application.Application;
import javafx.stage.Stage;
import javafx.scene.Scene;

public class main extends Application {

    @Override
    public void start(Stage stage) {

        mainMenu menu = new mainMenu();

        stage.setTitle("Racing Game");

        Scene scene = menu.createScene();   
        stage.setScene(scene);

        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}