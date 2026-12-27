package controller;

import javafx.animation.ScaleTransition;
import javafx.animation.TranslateTransition;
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
    
    // animation for the tabs, hide means not fully hide but have it slightly peeking when hidden
    public static void slideOnHover(Button button, double hide) {
        TranslateTransition slide = new TranslateTransition(Duration.millis(150), button);
        button.setTranslateX(hide); // start hidden

        button.setOnMouseEntered(e -> {
            slide.stop();
            slide.setToX(0);
            slide.play();
        });
        
        button.setOnMouseExited(e -> {
            slide.stop();
            slide.setToX(hide);
            slide.play();
        });
    }
}