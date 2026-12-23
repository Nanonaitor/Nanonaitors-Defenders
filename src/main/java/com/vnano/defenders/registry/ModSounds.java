package com.vnano.defenders.registry;

import com.vnano.defenders.DefendersMod;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, DefendersMod.MOD_ID);
    public static final RegistryObject<SoundEvent> PARRY = SOUNDS.register("parry",
        () -> SoundEvent.createVariableRangeEvent(Identifier.fromNamespaceAndPath(DefendersMod.MOD_ID, "parry")));
    private ModSounds() {}
}
