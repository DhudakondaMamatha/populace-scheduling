package com.populace.domain.enums;

public enum SkillLevel {
	
	L1(1), L2(2), L3(3);
    private final int numericLevel;
    SkillLevel(int numericLevel) { this.numericLevel = numericLevel; }
    public int getNumericLevel() { return numericLevel; }
    public boolean meetsOrExceeds(SkillLevel required) {
        if (required == null) return true;
        return this.numericLevel >= required.numericLevel;
    }

}
