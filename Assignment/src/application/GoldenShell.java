package application;

public class GoldenShell {

	// chance to get a golden shell
	private static final double BASE_CHANCE = 1.0;

	// chance for each luck point
	private static final double CHANCE_PER_LUCK = 0.1;
	
	// calculate golden shell chance 
	public static double getChancePercent() {

	    long luck = GameState.luck;

	    if (luck < 0) {
	        luck = 0;
	    }

	    double chance = BASE_CHANCE + (luck * CHANCE_PER_LUCK);

	    if (chance > 100) {
	        chance = 100;
	    }

	    return chance;
	}
	
	// current golden shell balance
	public static long getBalance() {
	    return GameState.wallet.getOrDefault(Currency.GOLDEN_SHELL, 0L);
	}
	
	// check player get golden shell
	public static boolean tryDrop() {

	    if (Math.random() * 100 < getChancePercent()) {

	        GameState.wallet.put(Currency.GOLDEN_SHELL, getBalance() + 1);

	        return true;
	    }

	    return false;
	}
	
}