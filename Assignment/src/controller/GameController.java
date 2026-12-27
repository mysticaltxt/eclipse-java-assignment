package controller;

import java.io.IOException;

import application.Currency;
import application.GameState;
import application.GoldenShell;
import application.Rebirth;
import application.SaveManager;
import application.SwitchScene;
import application.Upgrades;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.util.Duration;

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
	
	@FXML private Button rebirthButton;
	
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
	            button.setText(buttonText(u));
	        });
	        shopBox.getChildren().add(button);
	    }
	}
	
	// buy function for upgrades
    private void buy(Upgrades u) {
        long balance = GameState.wallet.getOrDefault(u.getCostType(), 0L);
        if (balance >= u.getCost()) {
            GameState.wallet.put(u.getCostType(), balance - u.getCost());
            u.levelUp();
            u.apply();
            updateScore();
        }
    }
	
	// texts for buttons
    private String buttonText(Upgrades u) {
        return u.getName() + " (Lv " + u.getLevel() + ")\n"
                + u.getCost() + " " + u.getCostType();
    }
	
	@FXML
	private void onShellClick() {
		// updates the score based on current shellsPerClick
		Animations.pop(shellButton);
		GameState.wallet.merge(Currency.SHELL, GameState.shellsPerClick, (a, b) -> a + b);
		
		// Check for golden shell
		checkGoldenShell();
		updateScore();
	}
	
	// check golden shell reward
	private void checkGoldenShell() {

	    if (GoldenShell.tryDrop()) {

	        goldenMessageLabel.setText(
	                "+1 Golden Shell!");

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
	    
	 // display coins and click power
	    coins.setText("Coins: " + Rebirth.balance(Currency.COINS)
	            + "\nShells per click: " + GameState.shellsPerClick);

	    // update rebirth button
	    updateRebirthButton();
	    
    }
	
	// update rebirth button 
	private void updateRebirthButton() {

	    rebirthButton.setText(
	        "Rebirth (Lv " + GameState.rebirth_count + ")\n"
	        + Rebirth.SHELL_COST + " SHELL\n"
	        + Rebirth.FISH_COST + " FISH\n"
	        + Rebirth.WOOD_COST + " WOOD\n"
	        + "Reward: +" + Rebirth.reward() + " COINS\n"
	        + "Next: " + Rebirth.nextClickPower() + " SHELL/click"
	    );

	    rebirthButton.setDisable(!Rebirth.canRebirth());
	}
	
	// rebirth
	@FXML
	private void onRebirth() {

	    // check rebirth requirements
	    if (!Rebirth.canRebirth()) {
	        return;
	    }

	    // confirm rebirth
	    Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
	    confirm.initOwner(rebirthButton.getScene().getWindow());
	    confirm.setTitle("Confirm Rebirth");
	    confirm.setHeaderText("Are you sure you want to rebirth?");
	    confirm.setContentText(
	        "All resources, Luck, upgrades and passive income will reset.\n"
	        + "Your existing Coins will be kept.\n\n"
	        + "Rewards:\n"
	        + "+" + Rebirth.reward() + " Coins\n"
	        + Rebirth.nextClickPower() + " Shells per click"
	    );

	    // cancel rebirth
	    if (confirm.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
	        return;
	    }

	    // reset game
	    if (Rebirth.tryRebirth()) {
	        goldenMessageLabel.setText("");
	        showShop(Currency.SHELL);
	        updateScore();

	        // auto save
	        try {
	            SaveManager.save();
	        } catch (IOException e) {
	            new Alert(Alert.AlertType.ERROR, "Failed to save game.").showAndWait();
	        }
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
