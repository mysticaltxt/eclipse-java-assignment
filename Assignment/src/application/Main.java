package application;
	
import javafx.application.Application;
import javafx.stage.Stage;
import javafx.scene.Scene;
import java.util.ArrayList;
import javafx.fxml.FXMLLoader;

public class Main extends Application {
	public static ArrayList<Upgrades> upgrades = new ArrayList<>(); // stores upgrades
	
	
	public static ArrayList<Upgrades> setInitialState() {
		ArrayList<Upgrades> aList = new ArrayList<>();
		aList.add(new PassiveUpgrade("Clam Trap", "Traps clams somehow", 100, Currency.SHELL, 1, Currency.SHELL));
		aList.add(new PassiveUpgrade("Fishing Rod", "You can fish now!", 5000, Currency.SHELL, 1, Currency.FISH));
		aList.add(new PassiveUpgrade("Hire Fishermen", "Become a fishing boss", 100, Currency.FISH, 2, Currency.FISH));
		aList.add(new PassiveUpgrade("Fish for Driftwood", "There are trees on the sea, what?", 1000, Currency.FISH, 1, Currency.PLANKS));
		return aList;
	}
 	@Override
	public void start(Stage primaryStage) {
		try {
			
			
			primaryStage.setTitle("Shellbound");
			FXMLLoader loader = new FXMLLoader(getClass().getResource("/Main.fxml"));
		    primaryStage.setScene(new Scene(loader.load()));
		    primaryStage.setResizable(false);
			primaryStage.show();
			
		} 
		catch(Exception e) {
			e.printStackTrace();
		}
	}
	
	
	
	public static void main(String[] args) {
		launch(args);
	}
}
