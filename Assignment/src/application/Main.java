package application;
	

import java.io.IOException;
import java.util.ArrayList;
import java.util.prefs.Preferences;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBase;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.ToggleButton;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.stage.Stage;

import services.SaveManager;
import controller.GameController;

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
 			e.printStackTrace();
 	        new Alert(Alert.AlertType.ERROR,
 	                "Failed to load game.").showAndWait();
 	        return;
 	    }
				
 			primaryStage.setTitle("Shellbound");

 			showMenu(primaryStage);
		    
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
 	
 	
 	// main menu
 	private void showMenu(Stage stage) {

 	    Font.loadFont(getClass().getResourceAsStream("/fonts/Minecraft.ttf"), 16);

 	    // menu button
 	    Button start = new Button("Start Game");
 	    Button tutorial = new Button("Tutorial");
 	    ToggleButton dark = new ToggleButton("Dark Mode: OFF");
 	    Button reset = new Button("Reset Game");

 	    // button 
 	    for (ButtonBase b : new ButtonBase[]{start, tutorial, dark, reset}) {
 	        b.getStyleClass().add("shop-button");
 	    }

 	    // menu layout
 	    VBox menu = new VBox(14, new Label("SHELLBOUND"),
 	            start, tutorial, dark, reset);

 	    menu.setAlignment(Pos.CENTER);
 	    menu.setId("menu");
 	    reset.setId("reset");

 	    StackPane screen = new StackPane(menu);
 	    screen.getStyleClass().add("beach");

 	    Scene scene = new Scene(screen, 1000, 600);
 	    scene.getStylesheets().add(getClass().getResource("/shop.css").toExternalForm());
 	    stage.setScene(scene);

 	    // start game
 	    start.setOnAction(e -> {
 	       try {
 	           FXMLLoader loader = new FXMLLoader(
 	                   getClass().getResource("/Main.fxml"));
 	           Parent game = loader.load();

 	           GameController controller = loader.getController();
 	           controller.setBackToMenu(() -> screen.getChildren().setAll(menu));

 	           game.setStyle("");
 	           screen.getChildren().setAll(game);

 	       } catch (IOException ex) {
 	           ex.printStackTrace();
 	       }
 	    });

 	    // main story and tutorial
 	    tutorial.setOnAction(e -> {

 		  // story title
 		  Label title = new Label("Main Story");

 		  title.setStyle(
 		          "-fx-font-family: 'Minecraft';"
 		        + "-fx-font-size: 28px;"
 		        + "-fx-text-fill: #222222;"
 		  );

 	       Label text = new Label("""
 	               You find yourself stranded on a mysterious island. The only way to escape is to gather enough offerings for Helios, the God of the Sun.

 	               Scattered across the shores of the island are countless shells that can be collected and offered to Helios.

 	               To gather shells faster, you can trade some of them with Hephaestus, the God of Blacksmiths, in exchange for powerful tools and upgrades.

 	               During your journey, you may discover rare, shiny Golden Shells. Offering these precious shells to Helios may trigger an unexpected event.

 	               Will you gather enough offerings to earn your freedom?""");

 	       Button next = new Button("Continue");

 	       // design
 	       title.setStyle("-fx-font-family: 'Minecraft'; -fx-font-size: 28px; -fx-text-fill: gold;");

 	       text.setWrapText(true);
 	       text.setStyle( "-fx-font-size: 17px;" + "-fx-text-fill: #222222;" );

 	       next.getStyleClass().add("shop-button");
 	       next.setPrefWidth(220);
 	       next.setStyle("-fx-alignment: center;");

 	       // layout
 	       VBox page = new VBox(20, title, text, next);
 	       page.setAlignment(Pos.CENTER);
 	       page.setMaxSize(650, VBox.USE_PREF_SIZE);
 	       page.setStyle( "-fx-background-color: #000000, #777777, #e0e0e0, #ffffff;" + "-fx-background-insets: 0, 2, 2 5 5 2, 5;" + "-fx-background-radius: 3;" + "-fx-padding: 30;" );

 	       screen.getChildren().setAll(page);

 	       // tutorial
 	       next.setOnAction(event -> {

 	           title.setText("Tutorial");

 	           text.setText("""
 	                   1. Click the shell to collect Shells.

 	                   2. Purchase upgrades to increase your click power and passive income.

 	                   3. Collect Fish and Plank through production upgrades.

 	                   4. Discover rare Golden Shells and increase your Luck.

 	                   5. Spend 5 Golden Shells to activate a 2X Click Event for 30 seconds.

 	                   6. Perform a Rebirth to earn Coins and permanent click power.""");

 	           next.setText("Back to Menu");

 	           // return menu
 	           next.setOnAction(back -> screen.getChildren().setAll(menu));
 	       });
 	});
 	   

 	    // dark mode
 	    Preferences prefs = Preferences.userNodeForPackage(Main.class);

 	    dark.selectedProperty().addListener((obs, old, on) -> {
 	        screen.setId(on ? "night" : "day");
 	        dark.setText("Dark Mode: " + (on ? "ON" : "OFF"));
 	        prefs.putBoolean("dark", on);
 	    });

 	    dark.setSelected(prefs.getBoolean("dark", false));

 	    // reset game
 	    reset.setOnAction(e -> resetGame());
 	}
 	
 	
 	// reset game
 	private void resetGame() {

 	    Alert ask = new Alert(Alert.AlertType.CONFIRMATION,
 	            "Delete all progress, including Coins and Rebirths?",
 	            ButtonType.CANCEL, ButtonType.YES);

 	    if (ask.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.YES)
 	        return;

 	    // reset currencie and income
 	    GameState.wallet.clear();
 	    GameState.income.clear();

 	    // reset upgrade
 	    for (Upgrades u : GameState.upgrades)
 	        u.resetLevel();

 	    // reset stat
 	    GameState.luck = 0;
 	    GameState.rebirth_count = 0;
 	    GameState.shellsPerClick = 1;

 	    // save game
 	    try {
 	        SaveManager.save();
 	        new Alert(Alert.AlertType.INFORMATION,
 	                "Game reset successfully!").showAndWait();
 	    } catch (IOException e) {
 	        new Alert(Alert.AlertType.ERROR,
 	                "Reset applied, but saving failed.").showAndWait();
 	    }
 	}
 	
 	
	public static void main(String[] args) {
		launch(args);
	}
}
