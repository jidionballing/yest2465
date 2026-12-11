package com.rocket.storybook.client;

import com.rocket.storybook.Storybook;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import org.lwjgl.glfw.GLFW;

@EventBusSubscriber(modid = Storybook.MOD_ID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public final class ClientModEvents {
    public static KeyMapping OPEN_KEY;
    public static KeyMapping EDITOR_KEY;
    @SubscribeEvent public static void registerKeys(RegisterKeyMappingsEvent event) {
        OPEN_KEY = new KeyMapping("key.storybook.open", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_K, "key.categories.storybook");
        event.register(OPEN_KEY);
        EDITOR_KEY = new KeyMapping("key.storybook.editor", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_J, "key.categories.storybook");
        event.register(EDITOR_KEY);
    }
}
