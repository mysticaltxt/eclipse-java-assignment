package application;

import application.Currency;

public class Upgrades {
	public String name;
	public String desc;
	public long baseCost;
	public long secondBaseCost;
	public Currency costType; // what type of currency to buy this upgrade\
	public Currency secondCostType;
	public long level; // current level of upgrade
	public long currencyPerSecond; // how much currency the upgrade generates per second
	
	public Upgrades(String name, String desc, long baseCost, Currency costType, long currencyPerSecond) {
		this.name = name;
		this.desc = desc;
		this.baseCost = baseCost;
		this.costType = costType;
		this.level = 0L;
		this.currencyPerSecond = currencyPerSecond;
	}
	
	public Upgrades(String name, String desc, long baseCost, Currency costType, long secondBaseCost, 
			Currency secondCostType, long currencyPerSecond) {
		this.name = name;
		this.desc = desc;
		this.baseCost = baseCost;
		this.costType = costType;
		this.secondBaseCost = secondBaseCost;
		this.secondCostType = secondCostType;
		this.level = 0L;
		this.currencyPerSecond = currencyPerSecond;
	}
}

