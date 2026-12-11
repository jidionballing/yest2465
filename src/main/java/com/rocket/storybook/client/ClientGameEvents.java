package com.rocket.storybook.client;

import com.rocket.storybook.Storybook;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

@EventBusSubscriber(modid = Storybook.MOD_ID, value = Dist.CLIENT)
public final class ClientGameEvents {
    @SubscribeEvent public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.screen != null) return;
        if (ClientModEvents.OPEN_KEY != null && ClientModEvents.OPEN_KEY.consumeClick()) mc.setScreen(new StoryScreen());
        if (ClientModEvents.EDITOR_KEY != null && ClientModEvents.EDITOR_KEY.consumeClick()) mc.setScreen(new StoryEditorScreen());
    }
}
