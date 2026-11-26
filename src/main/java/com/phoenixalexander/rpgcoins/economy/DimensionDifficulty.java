package com.phoenixalexander.rpgcoins.economy;

public record DimensionDifficulty(
        int hostility,
        int resourceScarcity,
        int accessibility,
        int survivalRequirements,
        int tagDifficulty
) {
    public DimensionDifficulty {
        hostility = clamp0To9(hostility);
        resourceScarcity = clamp0To9(resourceScarcity);
        accessibility = clamp0To9(accessibility);
        survivalRequirements = clamp0To9(survivalRequirements);
        tagDifficulty = clamp0To9(tagDifficulty);
    }

    public int totalScore() {
        return hostility + resourceScarcity + accessibility + survivalRequirements + tagDifficulty;
    }

    public double toMultiplier() {
        // Max DDS score is 45 (5 components * 9); scales smoothly from 1.0x up to 2.5x
        return 1.0 + (totalScore() / 45.0) * 1.5;
    }

    private static int clamp0To9(int value) {
        return Math.max(0, Math.min(9, value));
    }
}