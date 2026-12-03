package com.phoenixalexander.rpgcoins.economy;

import com.phoenixalexander.rpgcoins.metallurgy.CoinTier;
import org.jetbrains.annotations.Nullable;

public enum BankerQuest {
    POCKET_FOR_COIN(
            0,
            "A Pocket for Coin",
            "Craft or hold a Coin Pouch, then speak to a Banker.",
            "Every coin you carry adds up—a leather pouch keeps your change sorted and ready."
    ),
    CURSE_OF_WOODEN_NICKEL(
            0,
            "Curse of the Wooden Nickel",
            "Speak to a Banker while carrying your Wooden Nickel in hand, on your hotbar, or in a curio slot.",
            "Hold on now—what is that glinting in your hand? Didn't your mama ever tell you not to take any wooden nickels?! That thing's got a stubborn hex on it... won't let you toss it, won't let you lock it away, and brings a strange kind of luck to whoever's stuck carrying it."
    ),
    MINTERS_TRUST(
            1,
            "The Minter's Trust",
            "Earn positive Banker reputation, craft or place a Coin Mint, and return to a Banker.",
            "Earn the guild's trust first, then set up a base Coin Mint of your own."
    ),
    PLATE_CC(
            2,
            "Copper Minting Plate",
            "Find the Copper Plate Schematic, craft and install the Copper Plate, mint a CC, and report to a Banker.",
            "Abandoned shafts and buried rails—look where old miners left their tools."
    ),
    PLATE_SC(
            3,
            "Silver Minting Plate",
            "Find the Silver Plate Schematic, craft and install the Silver Plate, mint an SC, and report to a Banker.",
            "Sunken halls beneath cold waves—search forgotten hulls and buried caches."
    ),
    PLATE_GC(
            4,
            "Gold Minting Plate",
            "Find the Gold Plate Schematic, craft and install the Gold Plate, mint a GC, and report to a Banker.",
            "Desert tombs, jungle shrines, and watchtowers where raiders hoard their spoils."
    ),
    PLATE_PC(
            5,
            "Platinum Minting Plate",
            "Find the Platinum Plate Schematic, craft and install the Platinum Plate, mint a PC, and report to a Banker.",
            "Gilded fortresses of the Nether—watch your step among piglin strongholds."
    ),
    PLATE_MC(
            6,
            "Mithril Minting Plate",
            "Find the Mithril Plate Schematic, craft and install the Mithril Plate, mint an MC, and report to a Banker.",
            "An ancient, darkened city in the deep—tread softly where the Warden listens."
    ),
    PLATE_VC(
            7,
            "Veridium Alloy Minting Plate",
            "Find the Veridium Plate Schematic, craft and install the Veridium Plate, mint a VC, and report to a Banker.",
            "Shattered portals and subterranean libraries deep beneath the earth."
    ),
    PLATE_AC(
            8,
            "Adamantine Minting Plate",
            "Find the Adamantine Plate Schematic, craft and install the Adamantine Plate, mint an AC, and report to a Banker.",
            "Floating spires beyond the void—seek the high towers of the End."
    ),
    PLATE_OC(
            9,
            "Orichalcum Alloy Minting Plate",
            "Find the Orichalcum Plate Schematic, craft and install the Orichalcum Plate, mint an OC, and report to a Banker.",
            "Where fallen stars are forged anew—only the Star Forge and masterwork can crown the ladder."
    );

    private final int questTier;
    private final String title;
    private final String objective;
    private final String dialogueOrLore;

    BankerQuest(int questTier, String title, String objective, String dialogueOrLore) {
        this.questTier = questTier;
        this.title = title;
        this.objective = objective;
        this.dialogueOrLore = dialogueOrLore;
    }

    public int getQuestTier() {
        return questTier;
    }

    public String getTitle() {
        return title;
    }

    public String getObjective() {
        return objective;
    }

    public String getDialogueOrLore() {
        return dialogueOrLore;
    }

    public int getBaseXp() {
        return 10 + (questTier * questTier * 10);
    }

    public int getAwardedXp(double multiplier) {
        double clampedMult = Math.max(0.01, Math.min(100.0, multiplier));
        return Math.max(1, (int) Math.round(getBaseXp() * clampedMult));
    }

    public @Nullable CoinTier getAssociatedCoinTier() {
        return switch (this) {
            case PLATE_CC -> CoinTier.CC;
            case PLATE_SC -> CoinTier.SC;
            case PLATE_GC -> CoinTier.GC;
            case PLATE_PC -> CoinTier.PC;
            case PLATE_MC -> CoinTier.MC;
            case PLATE_VC -> CoinTier.VC;
            case PLATE_AC -> CoinTier.AC;
            case PLATE_OC -> CoinTier.OC;
            default -> null;
        };
    }

    public @Nullable BankerQuest next() {
        int nextOrd = ordinal() + 1;
        BankerQuest[] values = values();
        return nextOrd < values.length ? values[nextOrd] : null;
    }
}