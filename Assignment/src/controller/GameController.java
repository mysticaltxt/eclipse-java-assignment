package controller;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import application.GameState;

public class GameController {
	@FXML private Label scoreLabel;
	
	@FXML
	private void onShellClick() {
		GameState.currency_shell++;
		scoreLabel.setText("Shells: " + GameState.currency_shell);
	}
}
