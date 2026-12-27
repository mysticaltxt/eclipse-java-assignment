package application;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.util.Duration;

public class GameEvent {

    private static final long EVENT_COST = 100;
    private static final int EVENT_DURATION = 30;
    private static boolean active = false;
    private static Timeline eventTimer;

    // Buy and activate event
    public static boolean activate() {
        long balance = GoldenShell.getBalance();

        // Check if event is already active
        if (active) {
            return false;
        }

        // Check if player can afford it
        if (balance < EVENT_COST) {
            return false;
        }

        // Deduct golden shells
        GameState.wallet.put(Currency.GOLDEN_SHELL, balance - EVENT_COST);
        active = true;

        // Start 30-second timer
        eventTimer = new Timeline(new KeyFrame(Duration.seconds(EVENT_DURATION), e -> {
        active = false;
            })
        );
        eventTimer.play();
        return true;
    }

    // Check if event is active
    public static boolean isActive() {
        return active;
    }

    // Get click multiplier
    public static long getMultiplier() {
    	if (active) {
    	    return 2;
    	} else {
    	    return 1;
    	}
    }

    // Get remaining event time
    public static int getRemainingTime() {
        if (!active || eventTimer == null) {
            return 0;
        }
        return (int) Math.ceil(
            (EVENT_DURATION * 1000 - eventTimer.getCurrentTime().toMillis()) / 1000.0
        );
    }
    
 // Resets the event when the player rebirths
    public static void resetEvent() {

        // Stop the timer if an event is running
        if (eventTimer != null) {
            eventTimer.stop();
            eventTimer = null;
        }

        // Deactivate the event
        active = false;
    }
}