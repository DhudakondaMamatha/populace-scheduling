package com.populace.domain.enums;

public enum ProficiencyLevel {
	
	trainee(1), competent(2), expert(3);
    private final int level;
    ProficiencyLevel(int level) { this.level = level; }
    public int getLevel() { return level; }
    public boolean meetsOrExceeds(ProficiencyLevel required) {
        if (required == null) return true;
        return this.level >= required.level;

}
}
