package application;

public class Rebirth {

    // rebirth requirements
    public static final long SHELL_COST = 10000L;
    public static final long FISH_COST = 1000L;
    public static final long WOOD_COST = 500L;

    // get balance
    public static long balance(Currency currency) {
        return GameState.wallet.getOrDefault(currency, 0L);
    }

    // check requirements
    public static boolean canRebirth() {
        return balance(Currency.SHELL) >= SHELL_COST
            && balance(Currency.FISH) >= FISH_COST
            && balance(Currency.PLANKS) >= WOOD_COST;
    }

    // calculation coin reward
    public static long reward() {
        return (GameState.rebirth_count + 1) * 10;
    }

    // calculate click power
    public static long nextClickPower() {
        return GameState.rebirth_count + 2;
    }

    // perform rebirth
    public static boolean tryRebirth() {

        if (!canRebirth()) {
            return false;
        }

        // save coins
        long coins = balance(Currency.COINS) + reward();

        // reset currencies and income
        for (Currency c : Currency.values()) {
            GameState.wallet.put(c, 0L);
            GameState.income.put(c, 0L);
        }

        // reset upgrade
        for (Upgrades u : GameState.upgrades) {
            if (!(u instanceof RebirthUpgrade)) {
                u.resetLevel();
            }

            u.resetLevel();
        }

        // reset luck
        GameState.luck = 0;

        // rebirth rewards
        GameState.wallet.put(Currency.COINS, coins);
        GameState.shellsPerClick = nextClickPower();
        GameState.rebirth_count++;
        
        // reset event
        GameEvent.resetEvent();

        return true;
    }
}