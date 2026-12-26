package com.shellfish.clicker.model;

public class Upgrade {
    public enum Type { CLICK, BABY_CLAM, PEARL_FARM, GOLDEN_SHELL }

    private final String name;
    private final String description;
    private final double baseCost;
    private final double growthRate;
    private final Type type;
    private final double effect;
    private int owned;
    private Runnable uiRefresh = () -> {};

    public Upgrade(String name, String description, double baseCost,
                   double growthRate, Type type, double effect) {
        this.name = name;
        this.description = description;
        this.baseCost = baseCost;
        this.growthRate = growthRate;
        this.type = type;
        this.effect = effect;
    }

    public double getCurrentCost() {
        return Math.ceil(baseCost * Math.pow(growthRate, owned));
    }

    public void purchase() { owned++; uiRefresh.run(); }
    public void setUiRefresh(Runnable callback) { uiRefresh = callback; }
    public void refreshUi() { uiRefresh.run(); }

    public String getName() { return name; }
    public String getDescription() { return description; }
    public Type getType() { return type; }
    public double getEffect() { return effect; }
    public int getOwned() { return owned; }
    public void setOwned(int owned) { this.owned = Math.max(0, owned); }
}
