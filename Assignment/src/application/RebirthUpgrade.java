package application;

public class RebirthUpgrade extends Upgrades {

	public RebirthUpgrade(String name, String desc, long baseCost, Currency costType, long power) {
		super(name, desc, baseCost, costType, power);
	}

    @Override
    public void apply() {
        double multiplier = getLevel() * Constants.rebirthMultiplier;
        for (Currency c : Currency.values()) {
            long income = GameState.income.getOrDefault(c, 0L);
            GameState.income.put(c, (long) (income * multiplier));
        }
    }
}
