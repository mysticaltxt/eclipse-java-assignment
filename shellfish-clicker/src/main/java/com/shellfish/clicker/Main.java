package com.shellfish.clicker;

import com.shellfish.clicker.controller.GameController;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Main extends Application {
    @Override
    public void start(Stage stage) {
        GameController controller = new GameController();
        Scene scene = new Scene(controller.createView(), 1100, 720);
        scene.getStylesheets().add(
            getClass().getResource("/styles.css").toExternalForm()
        );
        stage.setTitle("Shellfish Clicker - Ocean Empire");
        stage.setMinWidth(900);
        stage.setMinHeight(650);
        stage.setScene(scene);
        stage.setOnCloseRequest(e -> controller.saveAndStop());
        stage.show();
        controller.startGameLoop();
    }

    @Override
    public void stop() {
        // The controller saves automatically while playing and on exit.
    }

    public static void main(String[] args) {
        launch(args);
    }
}
