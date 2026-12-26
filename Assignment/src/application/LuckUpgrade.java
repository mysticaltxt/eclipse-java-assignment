package application;

public class LuckUpgrade extends Upgrades{
	private double luck;
	
	public LuckUpgrade(String name, String desc, long baseCost, Currency costType, long power,
						double luck) {
		super(name, desc, baseCost, costType, power);
		this.luck = luck;
	}
	
	public LuckUpgrade(String name, String desc, long baseCost, Currency costType, long power, 
			long secondBaseCost, Currency secondCostType, double luck) {
    	super(name, desc, baseCost, costType, power, secondBaseCost, secondCostType);
    	this.luck = luck;
    }
	
	@Override
	public void apply() {
		GameState.luck += getPower();
	}
}
