package com.lay.rotomation.rotoms;

public abstract class BaseRotom {

    protected int loyalty; // Mostly in cooperating in tools
    protected int motivation;  // How much machines can it handle
    protected int endurance; // How efficient the rotom will consume energy

    protected boolean overclocker = false; // Can handle overclocks
    protected boolean shiny = false; // Determines if it is shiny (Subject to change)
    protected boolean industryReady; // Determines if it can handle parallel machines

    public boolean isShiny() {
        return shiny;
    }

    public boolean canOverclock(){
        return overclocker;
    }

    public boolean isIndustryReady(){
        return industryReady;
    }

    public int getEndurance(){
        return endurance;
    }

    public int getMotivation(){
        return motivation;
    }

    public int getLoyalty(){
        return loyalty;
    }

}
