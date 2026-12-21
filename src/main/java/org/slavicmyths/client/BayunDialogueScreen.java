package org.slavicmyths.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.network.PacketDistributor;
import org.slavicmyths.bayun.BayunNetwork;
import org.slavicmyths.bogatyr.HeroIntroductions;
import org.slavicmyths.guides.GuideQuests;

public final class BayunDialogueScreen extends Screen {
    private enum Tab { CARE, QUESTS, TALK }

    private static final int PAPER = 0xfff0e2c6;
    private static final int CARD = 0xffe6d4b0;
    private static final int AMBER = 0xffbd812e;
    private static final int MUTED = 0xff654b35;
    private static final int[] MILESTONES = {25, 60, 85};
    private static final ItemStack COD = new ItemStack(Items.COD);
    private static final ItemStack SALMON = new ItemStack(Items.SALMON);
    private static final ItemStack MILK = new ItemStack(Items.MILK_BUCKET);

    private BayunNetwork.Dialogue state;
    private Tab tab = Tab.CARE;
    private int sequence, left, top, panelWidth, panelHeight, lineOffset;

    public BayunDialogueScreen(BayunNetwork.Dialogue state) {
        super(Component.translatable("entity.slavicmyths.kot_bayun"));
        this.state = state;
    }

    public void answer(BayunNetwork.Dialogue updated) {
        boolean trustChanged = state.trust() != updated.trust();
        state = updated;
        lineOffset = 0;
        if (trustChanged && minecraft != null) init();
    }

    @Override protected void init() {
        clearWidgets();
        panelWidth = Math.min(380, width - 12);
        panelHeight = Math.min(236, height - 8);
        left = (width - panelWidth) / 2;
        top = (height - panelHeight) / 2;
        int tabWidth = (panelWidth - 28) / 3;
        for (Tab next : Tab.values()) {
            addRenderableWidget(FolkUi.button(left + 12 + next.ordinal() * (tabWidth + 2), top + 55,
                    tabWidth, 18, text("tab." + next.name().toLowerCase(java.util.Locale.ROOT)), tab == next,
                    button -> { tab = next; lineOffset = 0; init(); }));
        }
        if (tab == Tab.QUESTS) questButtons();
        if (tab == Tab.TALK) talkButtons();
    }

    private void questButtons() {
        int x = left + 12;
        int y = top + 80;
        int full = panelWidth - 24;
        int half = (full - 4) / 2;
        for (int i = 0; i < GuideQuests.TARGETS.length; i++) {
            int required = MILESTONES[i];
            var opponent = Component.translatable("entity.slavicmyths." + GuideQuests.TARGETS[i]);
            addAction(x, y + i * 19, full, text("quest", required, opponent), 7 + i, required);
        }
        addAction(x, y + 58, full, text("quest", 60, Component.translatable("bayun.dialogue.accessories")), 14, 60);
        for (int i = 0; i < HeroIntroductions.IDS.size(); i++) {
            var name = Component.translatable("entity.slavicmyths." + HeroIntroductions.IDS.get(i));
            addAction(x + i % 2 * (half + 4), y + 88 + i / 2 * 18, half, name, 10 + i, 25);
        }
    }

    private void talkButtons() {
        String[] actions = {"lore", "who", "where", "morozko", "karachun", "research"};
        int half = (panelWidth - 28) / 2;
        int y = top + panelHeight - 80;
        for (int i = 0; i < actions.length; i++) {
            addAction(left + 12 + i % 2 * (half + 4), y + i / 2 * 18, half,
                    Component.translatable("bayun.dialogue." + actions[i]), i < 3 ? i : i + 1, 0);
        }
        addAction(left + 12, y + 54, panelWidth - 24, Component.translatable("bayun.dialogue.bye"), 3, 0);
    }

    private void addAction(int x, int y, int width, Component label, int option, int required) {
        var button = FolkUi.button(x, y, width, 16, label, false, pressed -> {
            PacketDistributor.sendToServer(new BayunNetwork.Choice(state.entity(), state.token(), ++sequence, option));
            if (option == 3) onClose();
        });
        button.active = state.trust() >= required;
        if (!button.active) button.setTooltip(Tooltip.create(Component.translatable("guides.trust", required)));
        addRenderableWidget(button);
    }

    @Override public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        renderBackground(graphics, mouseX, mouseY, delta);
        graphics.fill(left - 2, top - 2, left + panelWidth + 2, top + panelHeight + 2, 0xe52c1d16);
        graphics.fill(left, top, left + panelWidth, top + panelHeight, PAPER);
        graphics.fill(left, top, left + panelWidth, top + 23, 0xff433026);
        graphics.drawString(font, title, left + 12, top + 8, FolkUi.GOLD, false);
        renderTrust(graphics);
        switch (tab) {
            case CARE -> renderCare(graphics);
            case QUESTS -> {
                FolkUi.text(graphics, font, text("heroes"), left + 12, top + 157,
                        panelWidth - 24, FolkUi.INK, 1);
                FolkUi.text(graphics, font, text("quest_reward"), left + 12, top + 207,
                        panelWidth - 24, MUTED, 2);
            }
            case TALK -> renderAnswer(graphics);
        }
        for (var widget : renderables) widget.render(graphics, mouseX, mouseY, delta);
    }

    private void renderTrust(GuiGraphics graphics) {
        int trust = state.trust();
        int grade = trust < 25 ? 0 : trust < 60 ? 1 : trust < 85 ? 2 : 3;
        int x = left + 12;
        int width = panelWidth - 24;
        var current = text("score", trust, Component.translatable("bayun.bond." + grade));
        graphics.drawString(font, current, x, top + 28, FolkUi.INK, false);
        graphics.fill(x, top + 38, x + width, top + 44, CARD);
        graphics.fill(x, top + 38, x + width * trust / 100, top + 44, AMBER);
        for (int threshold : MILESTONES) {
            int tick = x + width * threshold / 100;
            graphics.fill(tick, top + 37, tick + 1, top + 45, 0xff71533c);
            String label = Integer.toString(threshold);
            graphics.drawString(font, label, tick - font.width(label) / 2, top + 46, MUTED, false);
        }
    }

    private void renderCare(GuiGraphics graphics) {
        int x = left + 12;
        int width = panelWidth - 24;
        careCard(graphics, x, top + 80, width, text("feed"), state.nextGiftAt(),
                text("feed_help"), text("food_values"), COD, SALMON, MILK);
        careCard(graphics, x, top + 142, width, text("pet"), state.nextPetAt(),
                text("pet_help"), text("pet_value"));
        long now = minecraft.level == null ? 0 : minecraft.level.getGameTime();
        Component note = state.nextGiftAt() == 0 ? text("first_gift")
                : state.trust() < 85 && state.nextGiftAt() <= now ? text("renew_gift") : text("friend");
        FolkUi.text(graphics, font, note, x, top + 208, width, MUTED, 2);
    }

    private void careCard(GuiGraphics graphics, int x, int y, int width, Component heading,
                          long readyAt, Component instruction, Component values, ItemStack... icons) {
        graphics.fill(x, y, x + width, y + 56, CARD);
        graphics.fill(x, y, x + 2, y + 56, AMBER);
        graphics.drawString(font, heading, x + 7, y + 6, FolkUi.INK, false);
        long now = minecraft.level == null ? 0 : minecraft.level.getGameTime();
        long seconds = Math.max(0, readyAt - now + 19) / 20;
        var status = seconds == 0 ? text("ready") : text("wait", seconds / 60,
                String.format(java.util.Locale.ROOT, "%02d", seconds % 60));
        graphics.drawString(font, status, x + width - 7 - font.width(status), y + 6,
                seconds == 0 ? FolkUi.GREEN : MUTED, false);
        FolkUi.text(graphics, font, instruction, x + 7, y + 18, width - 14, FolkUi.INK, 2);
        int iconX = x + 6;
        for (var icon : icons) {
            graphics.renderItem(icon, iconX, y + 37);
            iconX += 18;
        }
        FolkUi.text(graphics, font, values, iconX + 3, y + 42, width - (iconX - x) - 9, MUTED, 1);
    }

    private void renderAnswer(GuiGraphics graphics) {
        int start = top + 80;
        int end = top + panelHeight - 84;
        var lines = font.split(Component.translatable(state.answer(),
                minecraft.player == null ? Component.empty() : minecraft.player.getName()), panelWidth - 36);
        int visible = Math.max(0, (end - start - 8) / 10);
        lineOffset = Math.clamp(lineOffset, 0, Math.max(0, lines.size() - visible));
        graphics.fill(left + 12, start, left + panelWidth - 12, end, CARD);
        for (int i = 0; i < visible && i + lineOffset < lines.size(); i++) {
            graphics.drawString(font, lines.get(i + lineOffset), left + 18, start + 5 + i * 10, FolkUi.INK, false);
        }
    }

    private static Component text(String key, Object... args) {
        return Component.translatable("bayun.ui." + key, args);
    }

    @Override public boolean mouseScrolled(double x, double y, double horizontal, double vertical) {
        if (tab != Tab.TALK || vertical == 0) return super.mouseScrolled(x, y, horizontal, vertical);
        lineOffset = Math.max(0, lineOffset + (vertical > 0 ? -2 : 2));
        return true;
    }

    @Override public boolean isPauseScreen() { return false; }
}
