package controller;

import application.GoldenShell;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.util.Duration;

import java.io.IOException;

import application.Rebirth;
import application.GameEvent;
import application.Currency;
import application.GameState;
import application.SwitchScene;
import application.Upgrades;

public class GameController {
	@FXML private VBox shopBox; // where all the upgrades reside
	@FXML private VBox tabBox; // small buttons beside the shop box for switching to other GUIs
	@FXML private Button shellButton;
	@FXML private Label shellLabel;
	@FXML private Label goldenShellLabel;
	@FXML private Label goldenChanceLabel;
	@FXML private Label goldenMessageLabel;
	@FXML private Label fishLabel;
	@FXML private Label planksLabel;
	@FXML private Label coins;
	@FXML private Button eventButton;
	@FXML private Label eventMessageLabel;
	@FXML private Button rebirthButton;
	@FXML private Label rebirthLabel;
	@FXML private Label rebirthMessageLabel;
	private SwitchScene switcher = new SwitchScene();
	private static Timeline timeline;
	
	@FXML
	private void initialize() {
		String css = getClass().getResource("/shop.css").toExternalForm();
        shopBox.getStylesheets().add(css);
        tabBox.getStylesheets().add(css);
        Font.loadFont(getClass().getResourceAsStream("/fonts/Minecraft.ttf"), 10);
        
        // creates upgrade tabs for each currency type
        for (Currency c : Currency.values()) {
            Button tab = new Button(c.toString());
            tab.setMaxWidth(Double.MAX_VALUE);
            tab.getStyleClass().add("shop-button");
            tab.setOnAction(e -> showShop(c));
            tabBox.getChildren().add(tab);
        }
        
     // Display the player's rebirth count when the game starts
        rebirthLabel.setText("Rebirths: " + GameState.rebirth_count);
        
        showShop(Currency.SHELL);
        updateScore();
        startIncome();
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
	
	@FXML
	private void onShellClick() {
		// updates the score based on current shellsPerClick
		Animations.pop(shellButton);
	    long clickAmount = GameState.shellsPerClick * GameEvent.getMultiplier();
		GameState.wallet.merge(Currency.SHELL, clickAmount, (a, b) -> a + b);
		
		// Check for golden shell
		checkGoldenShell();
		updateScore();
	}
	
	@FXML
	private void onEventClick() {

	    if (GameEvent.isActive()) {
	        eventMessageLabel.setText("Event is already active!");
	        return;
	    }

	    if (GameEvent.activate()) {
	        eventMessageLabel.setText("2X Click Event Activated! 30 seconds!");
	        
	    } else {
	        eventMessageLabel.setText("Not enough Golden Shells! Need 5.");
	    }
	    updateScore();
	}
	
    @FXML
    private void onRebirthClick() {
        // Attempt to perform rebirth
        if (Rebirth.tryRebirth()) {
            // Display successful rebirth message
            rebirthMessageLabel.setText("REBIRTH SUCCESSFUL!");
            
        } else {
            // Display insufficient currency message
            rebirthMessageLabel.setText("Need 100,000 Shells, 10,000 Fish and 1,000 Planks!");
        }
        
        // Update the rebirth count
        rebirthLabel.setText(
            "Rebirths: " + GameState.rebirth_count
        );
        updateScore();
        showShop(Currency.SHELL);
        updateEventDisplay();
    }
	
	// check golden shell reward
	private void checkGoldenShell() {
	    if (GoldenShell.tryDrop()) {
	    	goldenMessageLabel.setText("+1 Golden Shell!");

	    } else {
	    	goldenMessageLabel.setText("");
	    }
	}
	
	// updates all labels
	private void updateScore() {
        shellLabel.setText("Shells: " + GameState.wallet.getOrDefault(Currency.SHELL, 0L));
        fishLabel.setText("Fish: " + GameState.wallet.getOrDefault(Currency.FISH, 0L));
        planksLabel.setText("Wood: " + GameState.wallet.getOrDefault(Currency.PLANKS, 0L));
        goldenChanceLabel.setText(
	            "Golden Chance: " + GoldenShell.getChancePercent() + "%");
	    goldenShellLabel.setText(
	            "Golden Shells: " + GoldenShell.getBalance());
	    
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
    	
        timeline = new Timeline(new KeyFrame(Duration.seconds(1), e -> {
            GameState.income.forEach((c, amount) ->
                    GameState.wallet.merge(c, amount, (a, b) -> a + b));
            updateScore();
            updateEventDisplay();
        }));
        timeline.setCycleCount(Timeline.INDEFINITE);
        timeline.play();
    }
    
    // switches UIs 
    @FXML
    private void onUpgradeClick(ActionEvent event) throws IOException {
        switcher.switchtoSceneUpgrade(event);
    }

    @FXML
    private void onProductionClick(ActionEvent event) throws IOException {
        switcher.switchtoSceneProduction(event);
    }
}