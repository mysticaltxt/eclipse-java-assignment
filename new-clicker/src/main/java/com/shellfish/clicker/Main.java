package com.shellfish.clicker;

import com.shellfish.clicker.controller.GameController;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Main extends Application {

    private GameController controller;


    @Override
    public void start(Stage stage) throws Exception {

        // Ngambil file FXML

        FXMLLoader loader = new FXMLLoader(

                getClass().getResource(
                        "/fxml/Game.fxml"
                )
        );

        Parent root = loader.load();


        // Load controller

        controller = loader.getController();


        // Tampilan game

        stage.setTitle(
                "Shellfish Clicker - Ocean Empire"
        );

        stage.setScene(
                new Scene(root)
        );

        stage.setResizable(false);

        stage.show();
    }


    @Override
    public void stop() {

        if (controller != null) {

            controller.tutup();
        }
    }


    public static void main(String[] args) {

        launch(args);
    }
}