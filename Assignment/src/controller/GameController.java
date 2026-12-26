package controller;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import application.Currency;
import application.GameState;

public class GameController {
	@FXML private Label scoreLabel;
	
	@FXML
	private void onShellClick() {
		// updates the score based on current shellsPerClick
		GameState.wallet.merge(Currency.SHELL, GameState.shellsPerClick, (a, b) -> a + b);
		scoreLabel.setText("Shells: " + GameState.wallet.getOrDefault(Currency.SHELL, 0L));
	}
}
