package application;
	
import javafx.application.Application;
import javafx.stage.Stage;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;


public class Main extends Application {
	private int testScore = 0;
	
	@Override
	public void start(Stage primaryStage) {
		try {
			Label scoreLabel = new Label("Test Score: 0");
			Button scoreButton = new Button("Click");
			
			scoreButton.setOnAction(new EventHandler<ActionEvent>() {
				@Override
				public void handle(ActionEvent e) {
					testScore++;
					scoreLabel.setText("Test Score: " + testScore);
				}
			});
			VBox root = new VBox(10, scoreLabel, scoreButton);
			
			Scene scene = new Scene(root,800,800);
			scene.getStylesheets().add(getClass().getResource("application.css").toExternalForm());
			primaryStage.setScene(scene);
			primaryStage.show();
		} catch(Exception e) {
			e.printStackTrace();
		}
	}
	
	
	
	public static void main(String[] args) {
		launch(args);
	}
}
