package ru.ollamacomp.client;

import net.minecraft.client.gui.screens.Screen;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import ru.ollamacomp.OllamaCompanion;
import ru.ollamacomp.client.renderer.CompanionRenderer;
import ru.ollamacomp.entity.ModEntities;

@Mod(value = OllamaCompanion.MOD_ID, dist = net.neoforged.api.distmarker.Dist.CLIENT)
public final class OllamaCompanionClient {
    public OllamaCompanionClient(IEventBus modBus, ModContainer container) {
        // This is what adds the Config button to the mod's entry in the Mods screen.
        container.registerExtensionPoint(
                IConfigScreenFactory.class,
                (minecraft, parent) -> new ConfigurationScreen(container, parent)
        );
        modBus.addListener(this::registerRenderers);
    }

    private void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.COMPANION.get(), CompanionRenderer::new);
    }
}
