package application;

public class RebirthUpgrade extends Upgrades {

	public RebirthUpgrade(String name, String desc, long baseCost, Currency costType, long power) {
		super(name, desc, baseCost, costType, power);
	}

    @Override
    public void apply() {} // bonus is applied on startTimer
}
