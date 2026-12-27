package application;
	
import javafx.application.Application;
import javafx.stage.Stage;
import services.SaveManager;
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
		// Shells upgrade order
		aList.add(new ClickUpgrade("More!!!", "How much more? \n+1 Shells per click", 
									25, Currency.SHELL, 1));
		aList.add(new PassiveUpgrade("Clam Trap", "Traps clams somehow \n+1 Shells per second", 
									100, Currency.SHELL, 1, Currency.SHELL));
		aList.add(new LuckUpgrade("Beginner Luck", "Not so lucky there! \n+1 Luck per upgrade", 
				100, Currency.SHELL, 1));
		aList.add(new PassiveUpgrade("Fishing Spear", "You can fish now! \n+1 Fish per second", 
				5000, Currency.SHELL, 1, Currency.FISH));

		aList.add(new PassiveUpgrade("Trap Master", "Trapping with lest effort now huh \n +2 Shells per second",
									100, Currency.SHELL, 2, 200, Currency.FISH, Currency.SHELL));
		aList.add(new ClickUpgrade("More More More", "Shells overload!!!", 
									1000, Currency.SHELL, 2, 50, Currency.FISH));
		aList.add(new LuckUpgrade("Amateur Luck", "How about now? \n+2 Luck per upgrade", 
				5000, Currency.SHELL, 2, 100, Currency.FISH));
		

		// Fish upgrade order
		aList.add(new PassiveUpgrade("Hire Fishermen", "Go my minions! \n+2 Fish per second", 
									100, Currency.FISH, 2, Currency.FISH));
		aList.add(new PassiveUpgrade("Hire Fisher boat", "Become a fishing boss \n+3 Fish per second", 
									100, Currency.FISH, 3, 200, Currency.PLANKS, Currency.FISH));
		aList.add(new PassiveUpgrade("Fishing Rod", "Now we wait! \n+2 Fish per second", 
				5000, Currency.SHELL, 2, 5000, Currency.FISH, Currency.FISH));
		
		// planks upgrade order
		aList.add(new PassiveUpgrade("Fish for Driftwood", "There are trees on the sea, what? \n+1 Planks per second", 
									1000, Currency.FISH, 1, Currency.PLANKS));
		aList.add(new PassiveUpgrade("Tree Net", "The waves have been stealing trees lately! \n+2 Planks per second", 
									100, Currency.PLANKS, 2, Currency.PLANKS));
		aList.add(new PassiveUpgrade("Tree Catcher", "Is there a forest in the sea? \n+2 Planks per second", 
									1000, Currency.FISH, 2, 200, Currency.PLANKS, Currency.PLANKS));
		aList.add(new PassiveUpgrade("Tree Neater", "Neat \n+3 Planks per second", 
									100, Currency.PLANKS, 3, 200, Currency.PLANKS, Currency.PLANKS));
		
		// rebirth upgrade order
		aList.add(new RebirthUpgrade("Coin Fountain","All Gods blesses you \nAll currencies gets a 50% BOOST!!!",
									20, Currency.COINS,1));
		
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
