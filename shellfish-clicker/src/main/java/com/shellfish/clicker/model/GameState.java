package com.shellfish.clicker.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Core game model. Original public methods are retained for compatibility. */
public class GameState {
    private static final double COST_GROWTH = 1.15;
    private static final double REBIRTH_REQUIREMENT = 10000.0;
    private static final double REBIRTH_BONUS = 0.25;
    private double shells, runEarned, lifetimeEarned, shellsPerClick = 1, shellsPerSecond;
    private int rebirths, rebirthPoints, clicks;
    private int rubies, emeralds, diamonds;
    private int permanentLevels;
    private int petLevel, bossDefeated, buildingLevel, questClaims;
    private double bossHp = 2500, questProgress;
    private final List<Upgrade> upgrades = new ArrayList<>();
    private final boolean[] achievements = new boolean[8];
    private final String[] achievementNames = {"First Treasure", "Click Maniac", "Pocket Aquarium", "Ruby Collector", "Emerald Explorer", "Diamond Diver", "Ocean Tycoon", "Rebirth Legend"};
    private static final String[] LEVEL_NAMES = {"Shallow Beach", "Coral Garden", "Tropical Reef", "Abyssal Trench", "Atlantis Kingdom"};
    private static final String[] WORLD_THEMES = {"☀ SUNLIT SHORES", "🪸 CORAL PARADISE", "🌋 VOLCANIC ABYSS", "🧊 FROZEN TRENCH", "🔱 LOST ATLANTIS"};
    private static final double[] LEVEL_REQUIREMENTS = {0, 500, 5000, 50000, 500000};
    private final Random random = new Random();
    private String eventName = "No event active";
    private String eventDescription = "The ocean is calm. Prepare your click power!";
    private String eventCurrency = "";
    private double eventMultiplier = 1;
    private double eventRemaining;
    private double eventCooldown = 8;
    private int eventProgress;
    private int eventGoal;
    private int eventTier;

    public GameState() {
        upgrades.add(new Upgrade("Stronger Click", "+1 shell per click", 25, COST_GROWTH, Upgrade.Type.CLICK, 1));
        upgrades.add(new Upgrade("Baby Clam", "+1 shell per second", 50, COST_GROWTH, Upgrade.Type.BABY_CLAM, 1));
        upgrades.add(new Upgrade("Pearl Farm", "+5 shells per second", 250, COST_GROWTH, Upgrade.Type.PEARL_FARM, 5));
        upgrades.add(new Upgrade("Golden Shell", "+5 shells per click", 500, COST_GROWTH, Upgrade.Type.GOLDEN_SHELL, 5));
        upgrades.add(new Upgrade("Turbo Octopus", "+25 shells per second", 1800, 1.18, Upgrade.Type.PEARL_FARM, 25));
        upgrades.add(new Upgrade("Ancient Trident", "+30 shells per click", 3500, 1.2, Upgrade.Type.GOLDEN_SHELL, 30));
    }

    public void click() {
        clicks++;
        if (bossHp > 0) { bossHp -= Math.max(1, getShellsPerClick() * 0.35); if (bossHp <= 0) { bossHp = 0; bossDefeated++; rubies += 3 + bossDefeated; addShells(2500 * bossDefeated); } }
        questProgress++;
        double amount = getShellsPerClick() * eventMultiplier * getWorldMultiplier();
        addShells(amount);
        if (isGemEvent()) eventProgress++;
        checkAchievements();
    }
    public void tick(double seconds) {
        if (seconds <= 0 || seconds >= 1) return;
        if (shellsPerSecond > 0) addShells(getShellsPerSecond() * eventMultiplier * getWorldMultiplier() * seconds);
        if (buildingLevel > 0) addShells(buildingLevel * 2.5 * seconds);
        if (bossHp <= 0) bossHp = 2500 + bossDefeated * 1250;
        if (eventRemaining > 0) {
            eventRemaining -= seconds;
            if (eventRemaining <= 0) finishEvent();
        } else {
            eventCooldown -= seconds;
            if (eventCooldown <= 0) startRandomEvent();
        }
        checkAchievements();
    }
    private void addShells(double amount) { if (!Double.isFinite(amount) || amount <= 0) return; shells += amount; runEarned += amount; lifetimeEarned += amount; }
    public boolean buy(Upgrade upgrade) {
        double cost = upgrade.getCurrentCost(); if (shells < cost) return false;
        shells -= cost; upgrade.purchase();
        switch (upgrade.getType()) { case CLICK, GOLDEN_SHELL -> shellsPerClick += upgrade.getEffect(); case BABY_CLAM, PEARL_FARM -> shellsPerSecond += upgrade.getEffect(); }
        return true;
    }
    public int getLevel() { int level=0; for(int i=0;i<LEVEL_REQUIREMENTS.length;i++) if(lifetimeEarned>=LEVEL_REQUIREMENTS[i]) level=i; return level; }
    public String getLevelName() { return LEVEL_NAMES[getLevel()]; }
    public String getWorldTheme() { return WORLD_THEMES[getLevel()]; }
    public double getNextLevelRequirement() { int n=getLevel()+1; return n<LEVEL_REQUIREMENTS.length?LEVEL_REQUIREMENTS[n]:-1; }
    public double getLevelProgress() { int l=getLevel(); if(l==LEVEL_REQUIREMENTS.length-1)return 1; double a=LEVEL_REQUIREMENTS[l],b=LEVEL_REQUIREMENTS[l+1]; return Math.max(0,Math.min(1,(lifetimeEarned-a)/(b-a))); }
    public boolean canRebirth() { return runEarned >= REBIRTH_REQUIREMENT; }
    public int performRebirth() {
        if(!canRebirth()) return 0; int gained=(int)Math.floor(runEarned/REBIRTH_REQUIREMENT); rebirths+=gained; rebirthPoints+=gained;
        shells=0; runEarned=0; shellsPerClick=1; shellsPerSecond=0; for(Upgrade u:upgrades)u.setOwned(0); return gained;
    }
    public double getRebirthMultiplier() { return 1.0 + rebirths*REBIRTH_BONUS + permanentLevels*0.20; }
    public boolean buyPermanentUpgrade() { int cost=getPermanentUpgradeCost(); if(rebirthPoints<cost)return false; rebirthPoints-=cost; permanentLevels++; return true; }
    public int getPermanentUpgradeCost() { return 1 + permanentLevels*2; }
    public double getPermanentMultiplier() { return 1.0 + permanentLevels*0.20; }
    public void restore(double s,double r,double l,int rb,int[] owned) { restore(s,r,l,rb,owned,0,0,0,0,0,0,new int[8]); }
    public void restore(double s,double r,double l,int rb,int[] owned,int rp,int ru,int em,int di,int pl,int cl,int[] ach) {
        shells=Math.max(0,s);runEarned=Math.max(0,r);lifetimeEarned=Math.max(0,l);rebirths=Math.max(0,rb);rebirthPoints=Math.max(0,rp);rubies=Math.max(0,ru);emeralds=Math.max(0,em);diamonds=Math.max(0,di);permanentLevels=Math.max(0,pl);clicks=Math.max(0,cl);
        for(int i=0;i<upgrades.size()&&i<owned.length;i++)upgrades.get(i).setOwned(owned[i]);
        if(ach!=null)for(int i=0;i<achievements.length&&i<ach.length;i++)achievements[i]=ach[i]!=0;
        recalculateUpgradeEffects();
    }
    private void recalculateUpgradeEffects(){shellsPerClick=1;shellsPerSecond=0;for(Upgrade u:upgrades){switch(u.getType()){case CLICK,GOLDEN_SHELL->shellsPerClick+=u.getOwned()*u.getEffect();case BABY_CLAM,PEARL_FARM->shellsPerSecond+=u.getOwned()*u.getEffect();}}}
    private void checkAchievements(){ unlock(0,lifetimeEarned>=100);unlock(1,clicks>=1000);unlock(2,lifetimeEarned>=10000);unlock(3,rubies>=10);unlock(4,emeralds>=5);unlock(5,diamonds>=1);unlock(6,lifetimeEarned>=500000);unlock(7,rebirths>=1); }
    private void unlock(int i,boolean condition){if(condition&&!achievements[i]){achievements[i]=true; if(i<3)rubies+=1;}}
    private boolean isGemEvent(){return eventCurrency.equals("RUBY")||eventCurrency.equals("EMERALD")||eventCurrency.equals("DIAMOND");}
    private void startRandomEvent(){int n=random.nextInt(4);eventTier=1+random.nextInt(3);eventRemaining=30+eventTier*6;eventProgress=0;eventGoal= n==1?20+eventTier*20:n==2?35+eventTier*25:50+eventTier*30;
        if(n==0){eventName="🌊 TSUNAMI SURGE";eventDescription="A massive wave! Shell gains multiplied by "+(eventTier+1)+"x for a limited time.";eventMultiplier=eventTier+1;eventCurrency="SHELL";}
        else if(n==1){eventName="💎 RUBY RUSH";eventDescription="Click " + eventGoal + " times before the timer ends to earn rubies.";eventMultiplier=1;eventCurrency="RUBY";}
        else if(n==2){eventName="🟢 EMERALD EXPEDITION";eventDescription="Click " + eventGoal + " times before the timer ends to earn emeralds.";eventMultiplier=1;eventCurrency="EMERALD";}
        else {eventName="🔷 DIAMOND ABYSS";eventDescription="Extreme challenge: click " + eventGoal + " times to claim a diamond.";eventMultiplier=1;eventCurrency="DIAMOND";}
    }
    private void finishEvent(){if(isGemEvent()&&eventProgress>=eventGoal){int reward=eventTier;switch(eventCurrency){case "RUBY"->rubies+=reward*3;case "EMERALD"->emeralds+=reward;case "DIAMOND"->diamonds+=1;}}eventName="No event active";eventDescription="Next ocean event is approaching...";eventCurrency="";eventMultiplier=1;eventRemaining=0;eventCooldown=12+random.nextInt(14);}
    public String getEventName(){return eventName;} public String getEventDescription(){return eventDescription;} public double getEventRemaining(){return Math.max(0,eventRemaining);} public double getEventMultiplier(){return eventMultiplier;} public int getEventProgress(){return eventProgress;} public int getEventGoal(){return eventGoal;} public int getEventTier(){return eventTier;} public boolean isEventActive(){return eventRemaining>0;} public String getEventDifficulty(){return eventTier==1?"EASY":eventTier==2?"HARD":"NIGHTMARE";}
    public String[] getAchievementNames(){return achievementNames.clone();} public boolean isAchievementUnlocked(int i){return achievements[i];} public int getAchievementCount(){int n=0;for(boolean b:achievements)if(b)n++;return n;}
    public double getWorldMultiplier(){return 1.0+getLevel()*0.15+petLevel*0.05;}
    public void restoreFeatures(int pet,int building,int defeated,double hp,double progress,int claims){petLevel=Math.max(0,pet);buildingLevel=Math.max(0,building);bossDefeated=Math.max(0,defeated);bossHp=Math.max(0,hp);questProgress=Math.max(0,progress);questClaims=Math.max(0,claims);}
    public int getPetLevel(){return petLevel;} public int getBuildingLevel(){return buildingLevel;}
    public int getBossDefeated(){return bossDefeated;} public double getBossHp(){return bossHp;} public double getBossMaxHp(){return 2500 + bossDefeated * 1250;}
    public double getQuestProgress(){return questProgress;} public int getQuestClaims(){return questClaims;}
    public boolean hatchPet(){int cost=5+petLevel*5;if(rubies<cost)return false;rubies-=cost;petLevel++;return true;}
    public boolean upgradeKingdom(){double cost=5000*Math.pow(2.1,buildingLevel);if(shells<cost)return false;shells-=cost;buildingLevel++;return true;}
    public boolean claimQuest(){if(questProgress<100)return false;questProgress-=100;questClaims++;emeralds+=2;addShells(1500);return true;}
    public double getPetCost(){return 5+petLevel*5;} public double getKingdomCost(){return 5000*Math.pow(2.1,buildingLevel);}
    public double getQuestFraction(){return Math.min(1,questProgress/100.0);}
    public double getShells(){return shells;} public double getRunEarned(){return runEarned;} public double getLifetimeEarned(){return lifetimeEarned;} public double getShellsPerClick(){return shellsPerClick*getRebirthMultiplier();} public double getBaseShellsPerClick(){return shellsPerClick;} public double getShellsPerSecond(){return shellsPerSecond*getRebirthMultiplier();} public int getRebirths(){return rebirths;} public double getRebirthRequirement(){return REBIRTH_REQUIREMENT;} public List<Upgrade> getUpgrades(){return upgrades;}
    public int getRebirthPoints(){return rebirthPoints;} public int getRubies(){return rubies;} public int getEmeralds(){return emeralds;} public int getDiamonds(){return diamonds;} public int getPermanentLevels(){return permanentLevels;} public int getClicks(){return clicks;} public int[] getOwnedCounts(){int[] a=new int[upgrades.size()];for(int i=0;i<a.length;i++)a[i]=upgrades.get(i).getOwned();return a;} public int[] getAchievementFlags(){int[] a=new int[achievements.length];for(int i=0;i<a.length;i++)a[i]=achievements[i]?1:0;return a;}
}
