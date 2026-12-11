package com.rocket.storybook.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import java.util.UUID;

/**
 * Lightweight in-game scene and character editor. The JSON files remain available
 * for advanced editing, but ordinary dialogue and portrait changes can be made here.
 */
public final class StoryEditorScreen extends Screen {
    private EditBox characterName, characterPortrait, speaker, dialogue, expression, reaction, expressionPortrait;
    private int lineIndex = 0;
    private int characterIndex = 0;

    public StoryEditorScreen() {
        super(Component.literal("Storybook Studio"));
        StoryData.load();
    }

    @Override protected void init() {
        StoryData.normalize();
        lineIndex = Math.max(0, Math.min(lineIndex, StoryData.scene.dialogue.size() - 1));
        characterIndex = Math.max(0, Math.min(characterIndex, StoryData.scene.characters.size() - 1));
        int left = Math.max(12, (width - 620) / 2);
        int top = Math.max(8, (height - 350) / 2);

        characterName = new EditBox(font, left + 16, top + 53, 190, 20, Component.literal("Character name"));
        characterName.setMaxLength(48);
        characterPortrait = new EditBox(font, left + 216, top + 53, 388, 20, Component.literal("Default portrait resource location"));
        characterPortrait.setMaxLength(180);
        speaker = new EditBox(font, left + 16, top + 111, 190, 20, Component.literal("Speaker name"));
        speaker.setMaxLength(48);
        expression = new EditBox(font, left + 216, top + 111, 190, 20, Component.literal("Expression key"));
        expression.setMaxLength(48);
        reaction = new EditBox(font, left + 416, top + 111, 188, 20, Component.literal("Reaction animation"));
        reaction.setMaxLength(24);
        expressionPortrait = new EditBox(font, left + 216, top + 140, 388, 20, Component.literal("Expression portrait resource location"));
        expressionPortrait.setMaxLength(180);
        dialogue = new EditBox(font, left + 16, top + 185, 588, 20, Component.literal("Dialogue text"));
        dialogue.setMaxLength(500);

        addRenderableWidget(characterName);
        addRenderableWidget(characterPortrait);
        addRenderableWidget(speaker);
        addRenderableWidget(expression);
        addRenderableWidget(reaction);
        addRenderableWidget(expressionPortrait);
        addRenderableWidget(dialogue);

        addRenderableWidget(Button.builder(Component.literal("‹ Character"), b -> {
            commitFields();
            characterIndex = Math.floorMod(characterIndex - 1, StoryData.scene.characters.size());
            StoryData.scene.dialogue.get(lineIndex).speaker = StoryData.scene.characters.get(characterIndex).name;
            loadFields();
        }).bounds(left + 16, top + 82, 104, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Character ›"), b -> {
            commitFields();
            characterIndex = (characterIndex + 1) % StoryData.scene.characters.size();
            StoryData.scene.dialogue.get(lineIndex).speaker = StoryData.scene.characters.get(characterIndex).name;
            loadFields();
        }).bounds(left + 126, top + 82, 104, 20).build());
        addRenderableWidget(Button.builder(Component.literal("+ Character"), b -> addCharacter(left, top)).bounds(left + 240, top + 82, 110, 20).build());

        addRenderableWidget(Button.builder(Component.literal("‹ Line"), b -> {
            commitFields();
            lineIndex = Math.max(0, lineIndex - 1);
            syncCharacterToLine();
            loadFields();
        }).bounds(left + 16, top + 214, 90, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Line ›"), b -> {
            commitFields();
            lineIndex = Math.min(StoryData.scene.dialogue.size() - 1, lineIndex + 1);
            syncCharacterToLine();
            loadFields();
        }).bounds(left + 112, top + 214, 90, 20).build());
        addRenderableWidget(Button.builder(Component.literal("+ Dialogue line"), b -> {
            commitFields();
            StoryData.Line line = new StoryData.Line();
            line.characterId = StoryData.scene.characters.get(characterIndex).id;
            line.speaker = StoryData.scene.characters.get(characterIndex).name;
            line.text = "Write your dialogue here...";
            StoryData.scene.dialogue.add(line);
            lineIndex = StoryData.scene.dialogue.size() - 1;
            loadFields();
        }).bounds(left + 208, top + 214, 140, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Delete line"), b -> {
            if (StoryData.scene.dialogue.size() > 1) {
                StoryData.scene.dialogue.remove(lineIndex);
                lineIndex = Math.min(lineIndex, StoryData.scene.dialogue.size() - 1);
                syncCharacterToLine();
                loadFields();
            }
        }).bounds(left + 354, top + 214, 110, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Save scene"), b -> {
            commitFields();
            StoryData.save();
        }).bounds(left + 470, top + 214, 134, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Preview"), b -> {
            commitFields();
            StoryData.save();
            minecraft.setScreen(new StoryScreen());
        }).bounds(left + 470, top + 246, 134, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Done"), b -> {
            commitFields();
            StoryData.save();
            onClose();
        }).bounds(left + 470, top + 278, 134, 20).build());

        loadFields();
    }

    private void addCharacter(int left, int top) {
        commitFields();
        StoryData.Character c = new StoryData.Character();
        c.id = "character_" + UUID.randomUUID().toString().substring(0, 8);
        c.name = "New character";
        c.portrait = "";
        StoryData.scene.characters.add(c);
        characterIndex = StoryData.scene.characters.size() - 1;
        StoryData.Line line = StoryData.scene.dialogue.get(lineIndex);
        line.characterId = c.id;
        line.speaker = c.name;
        loadFields();
    }

    private void syncCharacterToLine() {
        StoryData.Line line = StoryData.scene.dialogue.get(lineIndex);
        if (line.characterId != null) {
            for (int i = 0; i < StoryData.scene.characters.size(); i++) {
                if (line.characterId.equals(StoryData.scene.characters.get(i).id)) {
                    characterIndex = i;
                    return;
                }
            }
        }
    }

    private void loadFields() {
        if (characterName == null) return;
        StoryData.normalize();
        StoryData.Character c = StoryData.scene.characters.get(characterIndex);
        characterName.setValue(safe(c.name));
        characterPortrait.setValue(safe(c.portrait));
        StoryData.Line line = StoryData.scene.dialogue.get(lineIndex);
        speaker.setValue(safe(line.speaker));
        dialogue.setValue(safe(line.text));
        expression.setValue(safe(line.expression));
        reaction.setValue(safe(line.reaction));
        expressionPortrait.setValue(line.expression == null ? "" : safe(c.expressions.get(line.expression)));
    }

    private void commitFields() {
        if (characterName == null) return;
        StoryData.Character c = StoryData.scene.characters.get(characterIndex);
        c.name = characterName.getValue();
        c.portrait = characterPortrait.getValue();
        StoryData.Line line = StoryData.scene.dialogue.get(lineIndex);
        line.characterId = c.id;
        line.speaker = speaker.getValue();
        line.text = dialogue.getValue();
        line.expression = expression.getValue().isBlank() ? null : expression.getValue();
        if (line.expression != null && !expressionPortrait.getValue().isBlank())
            c.expressions.put(line.expression, expressionPortrait.getValue());
        line.reaction = reaction.getValue().isBlank() ? "none" : reaction.getValue();
    }

    private static String safe(String value) { return value == null ? "" : value; }

    @Override public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        renderBackground(g, mouseX, mouseY, partialTick);
        int left = Math.max(12, (width - 620) / 2);
        int top = Math.max(8, (height - 350) / 2);
        g.fill(left, top, left + 620, top + 350, 0xF5F0DFFF);
        g.fill(left, top, left + 620, top + 3, 0xFFB96E65);
        g.drawCenteredString(font, "STORYBOOK STUDIO", width / 2, top + 12, 0xFF604B39);
        g.drawString(font, "CHARACTER  " + (characterIndex + 1) + "/" + StoryData.scene.characters.size(), left + 16, top + 39, 0xFF604B39, false);
        g.drawString(font, "Name", left + 16, top + 43, 0xFF604B39, false);
        g.drawString(font, "Default portrait (namespace:path, no .png)", left + 216, top + 43, 0xFF604B39, false);
        g.drawString(font, "Speaker", left + 16, top + 101, 0xFF604B39, false);
        g.drawString(font, "Expression key", left + 216, top + 101, 0xFF604B39, false);
        g.drawString(font, "Reaction: none / bounce / shake / pulse", left + 416, top + 101, 0xFF604B39, false);
        g.drawString(font, "Expression portrait (saved to this character's expression map)", left + 216, top + 130, 0xFF604B39, false);
        g.drawString(font, "Dialogue text (supports <bold>, <italic>, <color=#RRGGBB>)", left + 16, top + 173, 0xFF604B39, false);
        g.drawString(font, "Portrait paths omit .png. Example: storybook:textures/characters/mallow_happy", left + 16, top + 260, 0xFF8A7163, false);
        g.drawString(font, "Reactions: none, bounce, shake, pulse. Styled tags: <bold>, <italic>, <color=#RRGGBB>.", left + 16, top + 276, 0xFF8A7163, false);
        super.render(g, mouseX, mouseY, partialTick);
    }

    @Override public void onClose() {
        commitFields();
        StoryData.save();
        super.onClose();
    }

    @Override public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == 256) { onClose(); return true; }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }
}
