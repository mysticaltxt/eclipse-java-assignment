package controller;

import javafx.animation.KeyFrame;
import javafx.animation.PauseTransition;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.util.Duration;

// application imports
import application.GoldenShell;
import application.Rebirth;
import application.RebirthUpgrade;
import application.GameEvent;
import application.Constants;
import application.Currency;
import application.GameState;
import application.Upgrades;

public class GameController {
	@FXML private VBox shopBox; // where all the upgrades reside
	@FXML private VBox tabBox; // small buttons beside the shop box for switching to other GUIs
	@FXML private Button shellButton;
	@FXML private Label shellLabel;
	@FXML private Label goldenShellLabel;
	@FXML private Label goldenChanceLabel;
	@FXML private Label fishLabel;
	@FXML private Label planksLabel;
	@FXML private Label coins;
	@FXML private Button eventButton;
	@FXML private Label eventMessageLabel;
	@FXML private Button rebirthButton;
	@FXML private Label rebirthLabel;
	@FXML private Label rebirthMessageLabel;
	@FXML private ProgressBar eventBar;
	private static Timeline timeline;
	private final Button backButton = new Button("Back to Menu");
	private Timeline barTimeline;
	PauseTransition wait = new PauseTransition(Duration.seconds(2));
	
	@FXML
	private void initialize() {
		String css = getClass().getResource("/shop.css").toExternalForm();
        shopBox.getStylesheets().add(css);
        tabBox.getStylesheets().add(css);
        eventBar.getStylesheets().add(css);
        
        Font.loadFont(getClass().getResourceAsStream("/fonts/Minecraft.ttf"), 10);
        
        // creates upgrade tabs for each currency type
        for (Currency c : Currency.values()) {

            if (c == Currency.GOLDEN_SHELL) {
                continue;
            }

            Button tab = new Button(c.toString());

            tab.setOnAction(e -> showShop(c));
            addTab(tab);

            // Back to menu button
            if (c == Currency.COINS) {
                backButton.setMinWidth(0);
                backButton.setWrapText(true);
                addTab(backButton);
            }
        }
        
        // Display the player's rebirth count when the game starts
        rebirthLabel.setText("Rebirths: " + GameState.rebirth_count);
        
        showShop(Currency.SHELL);
        updateScore();
        startIncome();
	}
	
	// return to main menu
	public void setBackToMenu(Runnable goBack) {

	    backButton.setOnAction(e -> {

	        // Stop passive income
	        if (timeline != null) {

	            timeline.stop();
	            timeline = null;

	        }

	        // Return to menu
	        goBack.run();

	    });
	}
	
	// this is to group upgrades with their production type
	private void showShop(Currency currency) {
	    shopBox.getChildren().clear(); // prevents buttons getting generated twice
	    
	    for (Upgrades u : GameState.upgrades) {
	        if (u.getCostType() != currency) {
	            continue; 
	        }
	        
	        Button button = new Button(buttonText(u));
	        Tooltip tooltip = new Tooltip(u.getDesc());
	        button.setTooltip(tooltip);
	        button.setMaxWidth(Double.MAX_VALUE);
	        button.setWrapText(true);
	        button.getStyleClass().add("shop-button");
	        button.setOnAction(e -> {
	            buy(u);
	            showShop(u.getCostType());
	        });
	        shopBox.getChildren().add(button);
	        
	        // this makes it so each upgrade only show after buying the previous upgrade
	        if (u.getLevel() == 0) {
	        	break;
	        }
	    }
	}
	
	// buy function for upgrades
    private void buy(Upgrades u) {

        long balance = GameState.wallet.getOrDefault(u.getCostType(), 0L);
        long secondBalance = 0;

        if (u.getSecondCostType() != null) {
            secondBalance = GameState.wallet.getOrDefault(u.getSecondCostType(), 0L);
        }
        // Check both currencies
        if (balance >= u.getCost() && (u.getSecondCostType() == null || secondBalance >= u.getSecondCost())) {
            GameState.wallet.put(u.getCostType(), balance - u.getCost());
            // Deduct second currency if required
            if (u.getSecondCostType() != null) {
                GameState.wallet.put(u.getSecondCostType(), secondBalance - u.getSecondCost());
            }
            u.levelUp();
            u.apply();
            updateScore();
        }
    }
	
	// texts for buttons
    private String buttonText(Upgrades u) {
        String text = u.getName() + " (Lv " + u.getLevel() + ")\n" + u.getCost() + " " + u.getCostType();

        if (u.getSecondCostType() != null) {
            text += " + " + u.getSecondCost() + " " + u.getSecondCostType();
        }
        return text;
    }
    
    
    // set button design and animation
    private void addTab(Button button) {
        button.setMaxWidth(Double.MAX_VALUE);
        button.getStyleClass().add("shop-button");
        tabBox.getChildren().add(button);
        Animations.slideOnHover(button, 70);
    }
	
    // ================== on clicks ==================
	@FXML
	private void onShellClick() {
		// updates the score based on current shellsPerClick
		Animations.pop(shellButton);
	    long clickAmount = GameState.shellsPerClick * GameEvent.getMultiplier();
		GameState.wallet.merge(Currency.SHELL, clickAmount, (a, b) -> a + b);
		
		GoldenShell.tryDrop();
		updateScore();
	}
	
	@FXML
	private void onEventClick() {
	    if (GameEvent.isActive()) {
	        eventMessageLabel.setText("Event is already active!");
	        return;
	    }

	    if (GameEvent.activate()) {
	    	startEventBar(30);
	        
	    } else {
	        eventMessageLabel.setText("Not enough Golden Shells! Need " + Constants.eventCost);

	        // gives the player time to read the message above
	        wait.setOnFinished(e -> {
	            eventMessageLabel.setText("2X Click Event (30 seconds)");
	        });
	        wait.play();
	        
	    }
	    updateScore();
	}
	
    @FXML
    private void onRebirthClick() {
    	rebirthMessageLabel.setWrapText(true);
    	rebirthMessageLabel.setMaxWidth(150);
    	
        // Attempt to perform rebirth
        if (Rebirth.tryRebirth()) {
        	if (GameState.rebirth_count == 1) {
        	    showFirstRebirthPopup();
        	}
            // Display successful rebirth message
            rebirthMessageLabel.setText("REBIRTH SUCCESSFUL!");
            
        } else {
            // Display insufficient currency message
            rebirthMessageLabel.setText("Need 100,000 Shells, 10,000 Fish and 1,000 Planks!");
            
	        wait.setOnFinished(e -> {
	        	rebirthMessageLabel.setAlignment(Pos.CENTER);
	            rebirthMessageLabel.setText("Rebirth");
	        });
	        wait.play();
        }
        
        // Update the rebirth count
        rebirthLabel.setText(
            "Rebirths: " + GameState.rebirth_count
        );
        updateScore();
        showShop(Currency.SHELL);
        updateEventDisplay();
    }
    // ===============================================
	
    

	// updates all labels
	private void updateScore() {
        shellLabel.setText("Shells: " + GameState.wallet.getOrDefault(Currency.SHELL, 0L));
        fishLabel.setText("Fish: " + GameState.wallet.getOrDefault(Currency.FISH, 0L));
        planksLabel.setText("Planks: " + GameState.wallet.getOrDefault(Currency.PLANKS, 0L));
        goldenChanceLabel.setText(
	            "Golden Chance: " + GoldenShell.getChancePercent() + "%");
	    goldenShellLabel.setText(
	            "Golden Shells: " + GoldenShell.getBalance());
	    coins.setText("Coins: " + GameState.wallet.getOrDefault(Currency.COINS, 0L));
	    
    }
	
	private void updateEventDisplay() {
	    if (GameEvent.isActive()) {
	    	eventMessageLabel.setText("2X CLICK EVENT: " + GameEvent.getRemainingTime() + "s");
	    	
	    } else {
	    	eventMessageLabel.setText("2X Click Event (30 seconds)");
	    }
	}
	
	// start earning passive income
    private void startIncome() {
    	if (timeline != null) {
    		timeline.stop();
    	}
    	// fetches global multiplier from rebirth upgrades
    	double bonus = 1;
    	for (Upgrades u : GameState.upgrades) {
    	    if (u instanceof RebirthUpgrade) {
    	        bonus += u.getLevel() * Constants.rebirthMultiplier;
    	    }
    	}
    	final double multiplier = bonus;
    	
        timeline = new Timeline(new KeyFrame(Duration.seconds(1), e -> {
            GameState.income.forEach((c, amount) ->
                    GameState.wallet.merge(c, (long) (amount * multiplier), (a, b) -> a + b));
            updateScore();
        }));
        timeline.setCycleCount(Timeline.INDEFINITE);
        timeline.play();
    }
    
    private void startEventBar(int seconds) {
        if (barTimeline != null) {
        	barTimeline.stop();
        }

        eventBar.setProgress(1);   // start full
        eventBar.setVisible(true);

        int steps = seconds * 10;  // 10 updates per second

        barTimeline = new Timeline(new KeyFrame(Duration.millis(100), e -> {
            eventBar.setProgress(eventBar.getProgress() - 1.0 / steps);
            updateEventDisplay();
        }));
        barTimeline.setCycleCount(steps);
        barTimeline.play();
    }
    
    private void showFirstRebirthPopup() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("A New Tide");
        alert.setHeaderText("You escaped... but something happened...");
        alert.setContentText("You offered your offerings to Helios and gained his approval, you may leave \n"
                + "But... you have yet to please Poseidon...\n"
        		+ "Let's do this again.");
        alert.show();
    }
    
}