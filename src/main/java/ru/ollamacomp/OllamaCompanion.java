package ru.ollamacomp;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.fml.config.ModConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.ollamacomp.config.CompanionConfig;
import ru.ollamacomp.event.ModEvents;
@Mod(OllamaCompanion.MOD_ID)
public final class OllamaCompanion {
 public static final String MOD_ID="ollama_companion";
 public static final Logger LOGGER=LoggerFactory.getLogger(MOD_ID);
 public OllamaCompanion(ModContainer container) {
  container.registerConfig(ModConfig.Type.COMMON,CompanionConfig.SPEC);
  NeoForge.EVENT_BUS.addListener(ModEvents::onRegisterCommands);
  NeoForge.EVENT_BUS.addListener(ModEvents::onServerChat);
  NeoForge.EVENT_BUS.addListener(ModEvents::onPlayerTick);
  LOGGER.info("Ollama Companion loaded.");
 }
}
