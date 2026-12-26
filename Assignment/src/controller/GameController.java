package controller;

import application.GoldenShell;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import application.Currency;
import application.GameState;

public class GameController {
	@FXML private Label scoreLabel;
	@FXML private Label goldenShellLabel;
	@FXML private Label goldenChanceLabel;
	@FXML private Label goldenMessageLabel;
	
	@FXML
	private void initialize() {
		 // current shell balance
	    long shells = GameState.wallet.getOrDefault(Currency.SHELL, 0L);

	    // display shell balance
	    scoreLabel.setText("Shells: " + shells);

	    // display golden shell 
	    updateGoldenShellDisplay();
	}
	
	@FXML
	private void onShellClick() {
		// updates the score based on current shellsPerClick
		GameState.wallet.merge(Currency.SHELL, GameState.shellsPerClick, (a, b) -> a + b);
		scoreLabel.setText("Shells: " + GameState.wallet.getOrDefault(Currency.SHELL, 0L));
		
		// Check for golden shell
		checkGoldenShell();
	}

	// update golden shell information
	private void updateGoldenShellDisplay() {

	    goldenShellLabel.setText(
	            "Golden Shells: " + GoldenShell.getBalance());

	    goldenChanceLabel.setText(
	            "Golden Shell Chance: "
	            + GoldenShell.getChancePercent() + "%");
	}
	
	// check golden shell reward
	private void checkGoldenShell() {

	    if (GoldenShell.tryDrop()) {

	        goldenMessageLabel.setText(
	                "+1 Golden Shell!");

	    } else {

	        goldenMessageLabel.setText("");
	    }

	    updateGoldenShellDisplay();
	}
}
