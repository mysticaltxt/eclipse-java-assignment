package controller;

import javafx.animation.ScaleTransition;
import javafx.scene.control.Button;
import javafx.util.Duration;

public class Animations {
    public static void pop(Button button) {
        ScaleTransition anim = new ScaleTransition(Duration.millis(100), button);
        anim.setFromX(1);
        anim.setFromY(1);
        anim.setToX(1.10);
        anim.setToY(1.10);
        anim.setCycleCount(2);       // grow, then shrink
        anim.setAutoReverse(true);
        anim.playFromStart();
    }
}