package ru.ollamacomp;

import net.neoforged.fml.common.Mod;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.NeoForge;
import ru.ollamacomp.config.CompanionConfig;
import ru.ollamacomp.event.ModEvents;

@Mod(OllamaCompanion.MOD_ID)
public final class OllamaCompanion {
    public static final String MOD_ID = "ollama_companion";
    public OllamaCompanion(ModContainer container) {
        container.registerConfig(ModConfig.Type.COMMON, CompanionConfig.SPEC);
        NeoForge.EVENT_BUS.addListener(ModEvents::onRegisterCommands);
        NeoForge.EVENT_BUS.addListener(ModEvents::onServerChat);
        NeoForge.EVENT_BUS.addListener(ModEvents::onPlayerTick);
    }
}
