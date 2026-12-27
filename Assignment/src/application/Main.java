package application;
	
import javafx.application.Application;
import javafx.stage.Stage;
import javafx.scene.Scene;
import java.util.ArrayList;
import javafx.fxml.FXMLLoader;
import java.io.IOException;
import javafx.scene.control.Alert;

public class Main extends Application {
	
	// auto save
	private boolean saveOnExit = false;
	
	public static ArrayList<Upgrades> upgrades = new ArrayList<>(); // stores upgrades
	
	
	public static ArrayList<Upgrades> setInitialState() {
		ArrayList<Upgrades> aList = new ArrayList<>();
		aList.add(new ClickUpgrade("More!!!", "How much more?", 25, Currency.SHELL, 1));
		aList.add(new PassiveUpgrade("Clam Trap", "Traps clams somehow", 100, Currency.SHELL, 1, Currency.SHELL));
		aList.add(new PassiveUpgrade("Trap Master", "Trapping with lest effort now huh", 100, Currency.SHELL, 2, 200, Currency.FISH, Currency.SHELL));
		aList.add(new ClickUpgrade("More More More", "Shells overload!!!", 1000, Currency.SHELL, 2, 50, Currency.FISH));
		
		aList.add(new PassiveUpgrade("Fishing Rod", "Now we wait!", 5000, Currency.SHELL, 2, 5000, Currency.FISH, Currency.FISH));
		aList.add(new PassiveUpgrade("Fishing Spear", "You can fish now!", 5000, Currency.SHELL, 1, Currency.FISH));
		aList.add(new PassiveUpgrade("Hire Fishermen", "Go my minions!", 100, Currency.FISH, 2, Currency.FISH));
		aList.add(new PassiveUpgrade("Hire Fisher boat", "Become a fishing boss", 100, Currency.FISH, 3, 200, Currency.PLANKS, Currency.FISH));
		
		aList.add(new PassiveUpgrade("Fish for Driftwood", "There are trees on the sea, what?", 1000, Currency.FISH, 1, Currency.PLANKS));
		aList.add(new PassiveUpgrade("Tree Net", "The waves have been stealing trees lately!", 100, Currency.PLANKS, 2, Currency.PLANKS));
		aList.add(new PassiveUpgrade("Tree Catcher", "Is there a forest in the sea?", 1000, Currency.FISH, 2, 200, Currency.PLANKS, Currency.PLANKS));
		aList.add(new PassiveUpgrade("Tree Neater", "Neat", 100, Currency.PLANKS, 3, 200, Currency.PLANKS, Currency.PLANKS));


		aList.add(new LuckUpgrade("Beginner Luck", "Not so lucky there!", 100, Currency.SHELL, 1, 0.05));
		aList.add(new LuckUpgrade("Amateur Luck", "How about now?", 5000, Currency.SHELL, 2, 100, Currency.FISH, 0.10));
		

		
		return aList;
	}
	
 	@Override
	public void start(Stage primaryStage) throws IOException {
		
 		// load game before
 		try {
 			SaveManager.load();
 			
 		} catch (IOException | IllegalArgumentException e) {
 	        new Alert(Alert.AlertType.ERROR,
 	                "Failed to load game.").showAndWait();
 	        return;
 	    }
				
			primaryStage.setTitle("Shellbound");
			FXMLLoader loader = new FXMLLoader(getClass().getResource("/Main.fxml"));
		    primaryStage.setScene(new Scene(loader.load()));
		    
		    // save game when close
		    primaryStage.setOnCloseRequest(event -> {
		        try {
		            SaveManager.save();
		            
		            saveOnExit = false;
		            
		        } catch (IOException e) {
		            event.consume();
		            new Alert(Alert.AlertType.ERROR,
		                    "Failed to save game.").showAndWait();
		        }
		    });
		    
		    primaryStage.setResizable(false);
			primaryStage.show();
			
			//backup save
			saveOnExit = true;
			
		} 
 	
 	// backup autosave
 	@Override
 	public void stop() throws IOException {

 	    if (saveOnExit) {

 	        SaveManager.save();
 	    }
 	}
 	
	
	public static void main(String[] args) {
		launch(args);
	}
}
