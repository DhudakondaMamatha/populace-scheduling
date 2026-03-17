package com.populace.dto.response;

public record RoleSummaryDto(
    Long id,
    String name,
    String skillLevel,
    String proficiencyLevel
) {
    public RoleSummaryDto(Long id, String name) {
        this(id, name, null, null);
    }

    public static RoleSummaryDto withSkillLevel(Long id, String name, String skillLevel) {
        String proficiency = mapSkillToProficiency(skillLevel);
        return new RoleSummaryDto(id, name, skillLevel, proficiency);
    }

    private static String mapSkillToProficiency(String skillLevel) {
        if (skillLevel == null) return null;
        return switch (skillLevel) {
            case "L1" -> "trainee";
            case "L2" -> "competent";
            case "L3" -> "expert";
            default -> null;
        };
    }
}
