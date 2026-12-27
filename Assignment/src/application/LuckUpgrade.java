package application;

public class LuckUpgrade extends Upgrades{
	
	public LuckUpgrade(String name, String desc, long baseCost, Currency costType, long power) {
		super(name, desc, baseCost, costType, power);
	}
	
	public LuckUpgrade(String name, String desc, long baseCost, Currency costType, long power, 
			long secondBaseCost, Currency secondCostType) {
    	super(name, desc, baseCost, costType, power, secondBaseCost, secondCostType);
    }
	
	@Override
	public void apply() {
		GameState.luck += getPower();
	}
}
