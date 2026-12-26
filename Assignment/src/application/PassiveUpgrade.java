package application;

// upgrade that generates passive income
public class PassiveUpgrade extends Upgrades {
    private Currency producesType;

    public PassiveUpgrade(String name, String desc, long baseCost, Currency costType, long power, 
    						Currency producesType) {
        super(name, desc, baseCost, costType, power);
        this.producesType = producesType;
    }
    
    public PassiveUpgrade(String name, String desc, long baseCost, Currency costType, long power, 
			long secondBaseCost, Currency secondCostType, Currency producesType) {
    	super(name, desc, baseCost, costType, power, secondBaseCost, secondCostType);
    	this.producesType = producesType;
    }

    public Currency getProducesType() { 
    	return producesType; 
    }

    @Override
    public long clickBonus() { 
    	return 0; 
    }

    @Override
    public long currencyPerSecond() { 
    	return (long) getPower() * getLevel(); 
    }
}