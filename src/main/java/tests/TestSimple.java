
package tests;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.stage.Stage;

public class TestSimple extends Application {
    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) {
        System.out.println("✅ JavaFX fonctionne!");
        stage.setScene(new Scene(new Label("Test réussi!"), 300, 200));
        stage.show();
    }
}