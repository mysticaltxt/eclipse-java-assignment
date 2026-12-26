package application;

public abstract class Upgrades {
	private String name;
	private String desc;
	private long baseCost;
	private long secondBaseCost;
	private Currency costType; // what type of currency to buy this upgrade\
	private Currency secondCostType;
	private double power; // strength of upgrade
	private long level = 0; // current level of upgrade
	
	public Upgrades(String name, String desc, long baseCost, Currency costType, long power) {
		this.name = name;
		this.desc = desc;
		this.baseCost = baseCost;
		this.costType = costType;
		this.power = power;
	}
	
	public Upgrades(String name, String desc, long baseCost, Currency costType, long power, 
					long secondBaseCost, Currency secondCostType) {
		this.name = name;
		this.desc = desc;
		this.baseCost = baseCost;
		this.costType = costType;
		this.secondBaseCost = secondBaseCost;
		this.secondCostType = secondCostType;
		this.power = power;
	}
	
	public long getCost() {
		return (long) (baseCost * (1 + Multipliers.upgradeCost  * getLevel()));
	}
	
	public abstract void apply();
	
	public String getName() { 
		return name; 
	}
	
    public String getDesc() { 
    	return desc; 
    
    }
    public long getBaseCost() { 
    	return baseCost; 
    }
    
    public Currency getCostType() { 
    	return costType; 
    }
    
    public long getPower() { 
    	return (long) power; 
    }
    
    public long getLevel() { 
    	return level; 
    }
    
    public void levelUp() { 
    	level++; 
    } 
    
    public void resetLevel() { 
    	level = 0; 
    }
    
    // restore level from saved game
    public void restoreLevel(long savedLevel) {
        this.level = savedLevel;
    }
    
}

