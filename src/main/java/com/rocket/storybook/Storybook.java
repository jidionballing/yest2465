package com.rocket.storybook;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.ModContainer;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.resources.ResourceLocation;

@Mod(Storybook.MOD_ID)
public class Storybook {
    public static final String MOD_ID = "storybook";
    public static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(Registries.SOUND_EVENT, MOD_ID);
    public static final java.util.function.Supplier<SoundEvent> TYPE = SOUNDS.register("type", () -> SoundEvent.createVariableRangeEvent(id("type")));
    public static final java.util.function.Supplier<SoundEvent> ADVANCE = SOUNDS.register("advance", () -> SoundEvent.createVariableRangeEvent(id("advance")));
    public static final java.util.function.Supplier<SoundEvent> CHOICE = SOUNDS.register("choice", () -> SoundEvent.createVariableRangeEvent(id("choice")));

    public Storybook(IEventBus modBus, ModContainer container) { SOUNDS.register(modBus); }
    public static ResourceLocation id(String path) { return ResourceLocation.fromNamespaceAndPath(MOD_ID, path); }
}
