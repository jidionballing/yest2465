package com.rocket.storybook.client;

import com.rocket.storybook.Storybook;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import java.util.List;

public class StoryScreen extends Screen {
    private int lineIndex = 0;
    private int shown = 0;
    private int tickCounter = 0;
    private int lastSoundChar = 0;
    private long openedAt;
    private int boxX, boxY, boxW, boxH;
    private int portraitX, portraitY, portraitSize;
    private int choiceStartY;
    private int animationTick = 0;

    public StoryScreen() {
        super(Component.literal("Storybook"));
        StoryData.load();
    }

    @Override public boolean isPauseScreen() { return false; }

    private StoryData.Line current() {
        if (StoryData.scene == null || StoryData.scene.dialogue.isEmpty()) return new StoryData.Line();
        lineIndex = Math.max(0, Math.min(lineIndex, StoryData.scene.dialogue.size() - 1));
        return StoryData.scene.dialogue.get(lineIndex);
    }

    @Override public void tick() {
        super.tick();
        animationTick++;
        String text = current().text == null ? "" : current().text;
        if (shown < text.length()) {
            tickCounter++;
            int speed = Math.max(1, StoryData.settings.textSpeedMs);
            int ticksPerChar = Math.max(1, Math.round(speed / 50.0f));
            if (tickCounter >= ticksPerChar) {
                tickCounter = 0;
                shown = Math.min(text.length(), shown + 1);
                int every = Math.max(1, StoryData.settings.typeSoundEvery);
                char c = text.charAt(shown - 1);
                if (StoryData.settings.typeSound && shown - lastSoundChar >= every && !Character.isWhitespace(c)) {
                    float min = StoryData.settings.typePitchMin;
                    float max = Math.max(min, StoryData.settings.typePitchMax);
                    float pitch = min + (float)Math.random() * (max - min);
                    Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(Storybook.TYPE.get(), pitch, StoryData.settings.typeVolume));
                    lastSoundChar = shown;
                }
            }
        }
    }

    private void advance() {
        String full = current().text == null ? "" : current().text;
        if (shown < full.length()) { shown = full.length(); return; }
        List<StoryData.Choice> choices = current().choices;
        if (choices != null && !choices.isEmpty()) return;
        if (lineIndex + 1 >= StoryData.scene.dialogue.size()) { onClose(); return; }
        lineIndex++;
        resetLine();
        playAdvance();
    }

    private void resetLine() { shown = 0; tickCounter = 0; lastSoundChar = 0; }
    private void playAdvance() {
        if (StoryData.settings.advanceSound)
            Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(Storybook.ADVANCE.get(), 1.0f, StoryData.settings.advanceVolume));
    }

    @Override public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        if (StoryData.settings.dimBackground) g.fill(0, 0, width, height, 0x990B0A12);
        else g.fill(0, 0, width, height, 0x660B0A12);

        int margin = Math.max(18, width / 18);
        portraitSize = Math.min(210, Math.max(128, height / 3));
        portraitX = margin + 8;
        portraitY = Math.max(28, height / 2 - portraitSize / 2 - 30);
        boxW = Math.min(width - margin * 2, 850);
        boxH = Math.min(176, Math.max(145, height / 4));
        boxX = (width - boxW) / 2;
        boxY = height - boxH - Math.max(18, height / 18);

        // Portrait frame and optional custom character texture.
        StoryData.Line line = current();
        String portrait = StoryData.portraitFor(line);
        int animX = 0;
        int animY = 0;
        float animScale = 1.0f;
        if (StoryData.settings.animatedPortraits && line.reaction != null) {
            float phase = animationTick * 0.22f;
            float amount = Math.max(0.0f, StoryData.settings.portraitAnimationAmount);
            if ("bounce".equalsIgnoreCase(line.reaction)) animY = -(int)(Math.abs(Math.sin(phase)) * amount * 2.0f);
            else if ("shake".equalsIgnoreCase(line.reaction)) animX = (int)(Math.sin(phase * 2.7f) * amount);
            else if ("pulse".equalsIgnoreCase(line.reaction)) animScale = 1.0f + (float)Math.sin(phase) * 0.025f;
        }
        if (portrait != null && !portrait.isBlank()) {
            ResourceLocation texture = ResourceLocation.tryParse(portrait);
            if (texture != null) {
                g.fill(portraitX - 5 + animX, portraitY + animY - 5, portraitX + portraitSize + 5 + animX, portraitY + animY + portraitSize + 5, StoryData.settings.borderColor);
                g.fill(portraitX + animX, portraitY + animY, portraitX + portraitSize + animX, portraitY + animY + portraitSize, 0xFFEEE4D8);
                g.pose().pushPose();
                if (animScale != 1.0f) {
                    float cx = portraitX + portraitSize / 2.0f + animX;
                    float cy = portraitY + portraitSize / 2.0f;
                    g.pose().translate(cx, cy, 0);
                    g.pose().scale(animScale, animScale, 1.0f);
                    g.pose().translate(-cx, -cy, 0);
                }
                g.blit(texture, portraitX + animX, portraitY + animY, 0, 0, portraitSize, portraitSize, portraitSize, portraitSize);
                g.pose().popPose();
            }
        } else {
            g.fill(portraitX - 5, portraitY - 5, portraitX + portraitSize + 5, portraitY + portraitSize + 5, StoryData.settings.borderColor);
            g.fill(portraitX, portraitY, portraitX + portraitSize, portraitY + portraitSize, 0xFFE6D8C9);
            String initial = (line.speaker == null ? StoryData.characterFor(line).name : line.speaker);
            initial = initial == null || initial.isEmpty() ? "?" : initial.substring(0, 1).toUpperCase();
            g.drawCenteredString(font, initial, portraitX + portraitSize / 2, portraitY + portraitSize / 2 - 5, StoryData.settings.accentColor);
        }

        // Visual-novel dialogue panel.
        g.fill(boxX - 3, boxY - 3, boxX + boxW + 3, boxY + boxH + 3, StoryData.settings.borderColor);
        g.fill(boxX, boxY, boxX + boxW, boxY + boxH, StoryData.settings.boxColor);
        g.fill(boxX + 7, boxY + 7, boxX + boxW - 7, boxY + 10, StoryData.settings.accentColor);

        String speaker = line.speaker;
        if (speaker == null || speaker.isBlank()) speaker = StoryData.characterFor(line).name;
        g.drawString(font, Component.literal(speaker == null ? "" : speaker), boxX + 22, boxY + 20, StoryData.settings.accentColor, false);
        String visible = (line.text == null ? "" : line.text.substring(0, Math.min(shown, line.text.length())));
        int textWidth = boxW - 44;
        List<net.minecraft.util.FormattedCharSequence> wrapped = font.split(styledText(visible), textWidth);
        int textY = boxY + 43;
        for (int i = 0; i < Math.min(wrapped.size(), 3); i++) g.drawString(font, wrapped.get(i), boxX + 22, textY + i * 14, StoryData.settings.textColor, false);

        List<StoryData.Choice> choices = line.choices;
        choiceStartY = boxY - 4;
        if (choices != null && !choices.isEmpty() && shown >= (line.text == null ? 0 : line.text.length())) {
            int buttonW = Math.min(240, (boxW - 36) / Math.min(choices.size(), 3));
            int gap = 8;
            int total = Math.min(choices.size(), 3) * buttonW + (Math.min(choices.size(), 3) - 1) * gap;
            int startX = width / 2 - total / 2;
            choiceStartY = boxY - 42;
            for (int i = 0; i < Math.min(choices.size(), 3); i++) {
                int bx = startX + i * (buttonW + gap);
                boolean hover = mouseX >= bx && mouseX <= bx + buttonW && mouseY >= choiceStartY && mouseY <= choiceStartY + 32;
                g.fill(bx, choiceStartY, bx + buttonW, choiceStartY + 32, hover ? StoryData.settings.accentColor : StoryData.settings.borderColor);
                g.fill(bx + 2, choiceStartY + 2, bx + buttonW - 2, choiceStartY + 30, hover ? 0xFFFFE8D9 : StoryData.settings.boxColor);
                g.drawCenteredString(font, choices.get(i).text, bx + buttonW / 2, choiceStartY + 12, StoryData.settings.textColor);
            }
        }
        String hint = choices != null && !choices.isEmpty() ? "Choose a response" : (shown < (line.text == null ? 0 : line.text.length()) ? "Click to reveal" : "Click to continue  ›");
        g.drawString(font, hint, boxX + boxW - font.width(hint) - 18, boxY + boxH - 19, 0xFF8A7163, false);
        super.render(g, mouseX, mouseY, partialTick);
    }

    // Inline text tags: <bold>, <italic>, and <color=#RRGGBB>.
    private Component styledText(String input) {
        Component result = Component.empty();
        java.util.regex.Pattern pattern = java.util.regex.Pattern.compile("<(bold|italic|color=#?[0-9a-fA-F]{6})>(.*?)</\\1>", java.util.regex.Pattern.DOTALL);
        java.util.regex.Matcher matcher = pattern.matcher(input);
        int cursor = 0;
        while (matcher.find()) {
            if (matcher.start() > cursor) result.append(Component.literal(input.substring(cursor, matcher.start())));
            String tag = matcher.group(1);
            net.minecraft.network.chat.Style style = net.minecraft.network.chat.Style.EMPTY;
            if ("bold".equals(tag)) style = style.withBold(true);
            else if ("italic".equals(tag)) style = style.withItalic(true);
            else if (tag.startsWith("color=")) {
                String hex = tag.substring(6).replace("#", "");
                try { style = style.withColor(net.minecraft.network.chat.TextColor.fromRgb(Integer.parseInt(hex, 16))); }
                catch (NumberFormatException ignored) {}
            }
            result.append(Component.literal(matcher.group(2)).withStyle(style));
            cursor = matcher.end();
        }
        if (cursor < input.length()) result.append(Component.literal(input.substring(cursor)));
        return result;
    }

    @Override public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0) return super.mouseClicked(mouseX, mouseY, button);
        StoryData.Line line = current();
        List<StoryData.Choice> choices = line.choices;
        if (choices != null && !choices.isEmpty() && shown >= (line.text == null ? 0 : line.text.length())) {
            int count = Math.min(choices.size(), 3);
            int buttonW = Math.min(240, (boxW - 36) / count);
            int gap = 8;
            int total = count * buttonW + (count - 1) * gap;
            int startX = width / 2 - total / 2;
            for (int i = 0; i < count; i++) {
                int bx = startX + i * (buttonW + gap);
                if (mouseX >= bx && mouseX <= bx + buttonW && mouseY >= choiceStartY && mouseY <= choiceStartY + 32) {
                    int target = choices.get(i).goTo;
                    lineIndex = target >= 0 ? Math.min(target, StoryData.scene.dialogue.size() - 1) : Math.min(lineIndex + 1, StoryData.scene.dialogue.size() - 1);
                    resetLine();
                    Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(Storybook.CHOICE.get(), 1.0f, 0.6f));
                    return true;
                }
            }
            return true;
        }
        if (StoryData.settings.clickToAdvance) { advance(); return true; }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == 256) { onClose(); return true; }
        if (keyCode == 32 || keyCode == 257 || keyCode == 335) { advance(); return true; }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }
}
