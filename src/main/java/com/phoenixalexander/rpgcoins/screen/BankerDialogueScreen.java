package com.phoenixalexander.rpgcoins.screen;

import com.phoenixalexander.rpgcoins.economy.BankerQuest;
import com.phoenixalexander.rpgcoins.economy.BankerQuestSavedData.QuestState;
import com.phoenixalexander.rpgcoins.item.WoodenNickelItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.Consumer;

public class BankerDialogueScreen extends Screen {
    private static final int PANEL_WIDTH = 264;
    private static final int PANEL_HEIGHT = 166;

    private static final int BG_COLOR = 0xFF23221F;
    private static final int BORDER_COLOR = 0xFF5A462C;
    private static final int HEADER_BG = 0xFF332E25;

    public record QuestView(
            @Nullable BankerQuest quest,
            QuestState state,
            int awardedXp,
            int reputation,
            boolean hasNickelGreeting
    ) {}

    public enum ActionType {
        OPEN_TRADES,
        OPEN_VAULT,
        ACCEPT_QUEST,
        CLAIM_QUEST
    }

    private static Consumer<ActionType> clientActionHandler = action -> {};

    private final Villager banker;
    private final QuestView questView;
    private String mode = "DIALOG";
    private int loreIndex = 0;
    private Button questActionButton;

    public BankerDialogueScreen(Villager banker, QuestView questView) {
        super(Component.literal("Guild Banker"));
        this.banker = banker;
        this.questView = questView;
    }

    public static void setClientActionHandler(Consumer<ActionType> handler) {
        clientActionHandler = handler != null ? handler : action -> {};
    }

    @Override
    protected void init() {
        int left = (this.width - PANEL_WIDTH) / 2;
        int top = (this.height - PANEL_HEIGHT) / 2;
        int btnW = 58;
        int gap = 4;
        int startX = left + 10;
        int rowY = top + 28;

        addRenderableWidget(Button.builder(Component.literal("Trade"), btn -> {
            mode = "DIALOG";
            clientActionHandler.accept(ActionType.OPEN_TRADES);
        }).bounds(startX, rowY, btnW, 18).build());

        addRenderableWidget(Button.builder(Component.literal("Vault"), btn -> {
            mode = "DIALOG";
            clientActionHandler.accept(ActionType.OPEN_VAULT);
        }).bounds(startX + (btnW + gap), rowY, btnW, 18).build());

        addRenderableWidget(Button.builder(Component.literal("Quests"), btn -> {
            mode = "QUESTS";
            refreshQuestActionButton();
        }).bounds(startX + (btnW + gap) * 2, rowY, btnW, 18).build());

        addRenderableWidget(Button.builder(Component.literal("Lore"), btn -> {
            mode = "LORE";
            loreIndex = (loreIndex + 1) % BankerQuest.values().length;
            refreshQuestActionButton();
        }).bounds(startX + (btnW + gap) * 3, rowY, btnW, 18).build());

        questActionButton = Button.builder(Component.literal("Accept"), btn -> {
            if (questView.state() == QuestState.UNLOCKED) {
                clientActionHandler.accept(ActionType.ACCEPT_QUEST);
                onClose();
            } else if (questView.state() == QuestState.READY_TO_TURN_IN) {
                clientActionHandler.accept(ActionType.CLAIM_QUEST);
                onClose();
            }
        }).bounds(left + 10, top + PANEL_HEIGHT - 24, 120, 18).build();
        addRenderableWidget(questActionButton);

        addRenderableWidget(Button.builder(Component.literal("Close"), btn -> onClose())
                .bounds(left + PANEL_WIDTH - 64, top + PANEL_HEIGHT - 24, 54, 18).build());

        refreshQuestActionButton();
    }

    private void refreshQuestActionButton() {
        if (questActionButton == null) {
            return;
        }
        if ("QUESTS".equals(mode) && questView.quest() != null) {
            if (questView.state() == QuestState.UNLOCKED) {
                questActionButton.setMessage(Component.literal("Accept Quest"));
                questActionButton.active = true;
                questActionButton.visible = true;
                return;
            }
            if (questView.state() == QuestState.READY_TO_TURN_IN) {
                questActionButton.setMessage(Component.literal("Turn In (" + questView.awardedXp() + " XP)"));
                questActionButton.active = true;
                questActionButton.visible = true;
                return;
            }
        }
        questActionButton.visible = false;
        questActionButton.active = false;
    }

    private String buildBodyText() {
        Player player = Minecraft.getInstance().player;
        if ("LORE".equals(mode)) {
            if (questView.quest() != null && (questView.state() == QuestState.ACTIVE || questView.state() == QuestState.READY_TO_TURN_IN)) {
                return "Lead on [" + questView.quest().getTitle() + "]:\n" + questView.quest().getDialogueOrLore();
            }
            BankerQuest rumor = BankerQuest.values()[loreIndex];
            return "Guild Rumor:\n" + rumor.getDialogueOrLore();
        }

        if ("QUESTS".equals(mode)) {
            if (questView.quest() == null) {
                if (questView.reputation() <= 0) {
                    return "No active ledger entry right now. Build positive standing with the guild (reputation > 0) to unlock Base Coin Mint work.";
                }
                return "All available Banker ledgers are caught up for now. Check Lore for rumors on schematics and the Star Forge.";
            }
            BankerQuest q = questView.quest();
            return q.getTitle() + " [Tier " + q.getQuestTier() + " | " + questView.awardedXp() + " XP]\n"
                    + "Status: " + questView.state().name() + "\n"
                    + q.getObjective();
        }

        if (player != null && WoodenNickelItem.hasVisibleWoodenNickel(player)) {
            return BankerQuest.CURSE_OF_WOODEN_NICKEL.getDialogueOrLore();
        }

        return "Welcome to the exchange. Mind your coin, check your vault, or ask about guild ledgers and rumors.";
    }

    @Override
    public void render(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics, mouseX, mouseY, partialTick);

        int left = (this.width - PANEL_WIDTH) / 2;
        int top = (this.height - PANEL_HEIGHT) / 2;

        graphics.fill(left, top, left + PANEL_WIDTH, top + PANEL_HEIGHT, BORDER_COLOR);
        graphics.fill(left + 2, top + 2, left + PANEL_WIDTH - 2, top + PANEL_HEIGHT - 2, BG_COLOR);
        graphics.fill(left + 6, top + 6, left + PANEL_WIDTH - 6, top + 22, HEADER_BG);

        graphics.drawString(this.font, this.title, left + 10, top + 10, 0xF0DFB6, false);

        String body = buildBodyText();
        List<FormattedCharSequence> lines = this.font.split(Component.literal(body), PANEL_WIDTH - 24);
        int y = top + 54;
        for (FormattedCharSequence line : lines) {
            if (y > top + PANEL_HEIGHT - 32) {
                break;
            }
            graphics.drawString(this.font, line, left + 12, y, 0xE6E0D2, false);
            y += 10;
        }

        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    public Villager getBanker() {
        return banker;
    }
}