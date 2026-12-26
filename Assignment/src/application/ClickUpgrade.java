package application;

// upgrade that affects number of shells per click
public class ClickUpgrade extends Upgrades {
    public ClickUpgrade(String name, String desc, long baseCost, Currency costType, long power) {
        super(name, desc, baseCost, costType, power);
    }

    public ClickUpgrade(String name, String desc, long baseCost, Currency costType, long power, 
			long secondBaseCost, Currency secondCostType) {
    	super(name, desc, baseCost, costType, power, secondBaseCost, secondCostType);
    }

    @Override
    public long clickBonus() { 
    	return (long) getPower() * getLevel(); 
    }

    @Override
    public long currencyPerSecond() { 
    	return 0; 
    }
}
