package com.rocket.storybook.client;

import com.google.gson.*;
import net.minecraft.client.Minecraft;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

public final class StoryData {
    public static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    public static Path ROOT = Minecraft.getInstance().gameDirectory.toPath().resolve("config/storybook");
    public static Settings settings = new Settings();
    public static Scene scene;

    public static void load() {
        try {
            Files.createDirectories(ROOT.resolve("scenes"));
            Path settingsFile = ROOT.resolve("settings.json");
            if (!Files.exists(settingsFile)) Files.writeString(settingsFile, GSON.toJson(settings), StandardCharsets.UTF_8);
            Settings loadedSettings = GSON.fromJson(Files.readString(settingsFile), Settings.class);
            settings = loadedSettings == null ? new Settings() : loadedSettings;
            Path sceneFile = ROOT.resolve("scenes/default.json");
            if (!Files.exists(sceneFile)) Files.writeString(sceneFile, exampleScene(), StandardCharsets.UTF_8);
            scene = GSON.fromJson(Files.readString(sceneFile), Scene.class);
            if (scene == null || scene.dialogue == null || scene.dialogue.isEmpty()) scene = GSON.fromJson(exampleScene(), Scene.class);
            normalize();
        } catch (Exception e) {
            System.err.println("[Storybook] Could not load story files: " + e.getMessage());
            scene = GSON.fromJson(exampleScene(), Scene.class);
            settings = new Settings();
            normalize();
        }
    }

    public static void normalize() {
        if (scene == null) scene = new Scene();
        if (scene.dialogue == null) scene.dialogue = new ArrayList<>();
        if (scene.characters == null) scene.characters = new ArrayList<>();
        if (scene.character == null) scene.character = new Character();
        if (scene.characters.isEmpty()) {
            Character legacy = scene.character;
            legacy.id = "main";
            scene.characters.add(legacy);
        }
        for (Character c : scene.characters) {
            if (c.expressions == null) c.expressions = new LinkedHashMap<>();
            if (c.id == null || c.id.isBlank()) c.id = "character" + scene.characters.indexOf(c);
        }
        for (Line line : scene.dialogue) {
            if (line.choices == null) line.choices = new ArrayList<>();
        }
    }

    public static Character characterFor(Line line) {
        normalize();
        if (line != null && line.characterId != null) {
            for (Character c : scene.characters) if (line.characterId.equals(c.id)) return c;
        }
        return scene.characters.get(0);
    }

    public static String portraitFor(Line line) {
        Character c = characterFor(line);
        if (line != null && line.portrait != null && !line.portrait.isBlank()) return cleanTextureId(line.portrait);
        if (line != null && line.expression != null && c.expressions.containsKey(line.expression))
            return cleanTextureId(c.expressions.get(line.expression));
        return cleanTextureId(c.portrait);
    }

    private static String cleanTextureId(String id) {
        if (id == null) return null;
        return id.endsWith(".png") ? id.substring(0, id.length() - 4) : id;
    }

    public static void save() {
        try {
            normalize();
            Files.createDirectories(ROOT.resolve("scenes"));
            Files.writeString(ROOT.resolve("scenes/default.json"), GSON.toJson(scene), StandardCharsets.UTF_8);
        } catch (Exception e) {
            System.err.println("[Storybook] Could not save scene: " + e.getMessage());
        }
    }

    private static String exampleScene() {
        return """
        {
          "title": "A little hello",
          "characters": [
            {"id":"mallow","name":"Mallow","portrait":"storybook:textures/characters/mallow_idle",
             "expressions":{"happy":"storybook:textures/characters/mallow_happy","surprised":"storybook:textures/characters/mallow_surprised"}},
            {"id":"pip","name":"Pip","portrait":"storybook:textures/characters/pip_idle",
             "expressions":{"happy":"storybook:textures/characters/pip_happy"}}
          ],
          "dialogue": [
            {"characterId":"mallow","speaker":"Mallow","text":"Oh! There you are. I was beginning to think you got lost.","expression":"happy","reaction":"bounce"},
            {"characterId":"pip","speaker":"Pip","text":"We have been waiting for you! <bold>It's exciting!</bold>","expression":"happy","reaction":"pulse"},
            {"characterId":"mallow","speaker":"Mallow","text":"Would you like to stay for a while?","reaction":"shake","choices":[{"text":"Of course!","goto":3},{"text":"Maybe another time.","goto":3}]},
            {"characterId":"mallow","speaker":"Mallow","text":"Then it's settled. Come back whenever you like!","expression":"happy","reaction":"bounce"}
          ]
        }
        """;
    }

    public static class Settings {
        public int textSpeedMs = 38;
        public int typeSoundEvery = 2;
        public float typeVolume = 0.28f;
        public float advanceVolume = 0.55f;
        public float typePitchMin = 0.88f;
        public float typePitchMax = 1.12f;
        public boolean typeSound = true;
        public boolean advanceSound = true;
        public boolean clickToAdvance = true;
        public boolean dimBackground = true;
        public int boxColor = 0xF5F0DFFF;
        public int borderColor = 0xFF604B39;
        public int textColor = 0xFF392B28;
        public int accentColor = 0xFFB96E65;
        public boolean animatedPortraits = true;
        public float portraitAnimationAmount = 3.0f;
    }
    public static class Scene {
        public String title = "Story";
        public Character character = new Character(); // backward compatibility with v1.0 scenes
        public List<Character> characters = new ArrayList<>();
        public List<Line> dialogue = new ArrayList<>();
    }
    public static class Character {
        public String id = "main";
        public String name = "Character";
        public String portrait = "";
        public Map<String, String> expressions = new LinkedHashMap<>();
    }
    public static class Line {
        public String characterId;
        public String speaker;
        public String text = "";
        public String expression;
        public String portrait;
        public String reaction = "none"; // none, bounce, shake, pulse
        public List<Choice> choices = new ArrayList<>();
    }
    public static class Choice {
        public String text = "Continue";
        @com.google.gson.annotations.SerializedName("goto") public int goTo = -1;
    }
}
