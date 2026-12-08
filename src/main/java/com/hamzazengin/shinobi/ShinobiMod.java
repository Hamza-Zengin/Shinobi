package com.hamzazengin.shinobi;

import com.hamzazengin.shinobi.abilities.NarutoAbilities;
import com.hamzazengin.shinobi.block.NarutoBlockEntities;
import com.hamzazengin.shinobi.block.NarutoBlocks;
import com.hamzazengin.shinobi.capabilities.HiraishinMarkerTracker;
import com.hamzazengin.shinobi.capabilities.MissionDataManager;
import com.hamzazengin.shinobi.capabilities.NinjaCapabilityHandler;
import com.hamzazengin.shinobi.clans.NarutoClans;
import com.hamzazengin.shinobi.client.gui.NarutoInGameGUI;
import com.hamzazengin.shinobi.client.keybinds.NarutoKeyHandler;
import com.hamzazengin.shinobi.commands.NarutoCommands;
import com.hamzazengin.shinobi.config.NarutoConfig;
import com.hamzazengin.shinobi.entity.NarutoDataSerialisers;
import com.hamzazengin.shinobi.entity.NarutoEntities;
import com.hamzazengin.shinobi.events.JutsuLightManager;
import com.hamzazengin.shinobi.events.PlayerEvents;
import com.hamzazengin.shinobi.gamerules.NarutoGameRules;
import com.hamzazengin.shinobi.gametest.ShinobiModGameTests;
import com.hamzazengin.shinobi.item.NarutoDataComponents;
import com.hamzazengin.shinobi.item.NarutoItems;
import com.hamzazengin.shinobi.network.PacketHandler;
import com.hamzazengin.shinobi.network.ServerSecurityValidator;
import com.hamzazengin.shinobi.registries.NarutoRegistries;
import com.hamzazengin.shinobi.sounds.NarutoSounds;
import com.hamzazengin.shinobi.util.TemporaryLightManager;
import com.hamzazengin.shinobi.worldgen.NarutoStructures;
import net.minecraft.server.MinecraftServer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javax.annotation.Nullable;

/**
 * Main NeoForge entrypoint for Shinobi.
 * Wires all registries, configuration, network payloads, game tests,
 * server lifecycle cleanup, and dist-guarded client hooks.
 */
@Mod(ShinobiMod.MOD_ID)
public class ShinobiMod {

    public static final String MOD_ID = "shinobi";
    public static final Logger LOGGER = LogManager.getLogger("ShinobiMod");

    public ShinobiMod(IEventBus modEventBus, ModContainer modContainer) {
        modContainer.registerConfig(ModConfig.Type.LOCAL, NarutoConfig.MOD_CONFIG);

        modEventBus.addListener(PacketHandler::registerPayloads);
        modEventBus.addListener(NarutoRegistries::init);
        modEventBus.addListener(NarutoConfig::onLoad);
        modEventBus.addListener(NarutoConfig::onReload);
        modEventBus.addListener(NarutoEntities::entityAttributes);
        modEventBus.addListener(NarutoEntities::registerSpawnPlacements);
        modEventBus.addListener(NarutoItems::addCreativeTabContents);

        NarutoRegistries.register(modEventBus);
        NarutoDataSerialisers.register(modEventBus);
        NarutoSounds.register(modEventBus);
        NarutoDataComponents.register(modEventBus);
        NarutoEntities.register(modEventBus);
        NarutoAbilities.register(modEventBus);
        NarutoClans.register(modEventBus);
        NarutoBlocks.register(modEventBus);
        NarutoBlockEntities.register(modEventBus);
        NarutoItems.register(modEventBus);
        NarutoGameRules.register(modEventBus);
        NarutoStructures.register(modEventBus);
        NinjaCapabilityHandler.register(modEventBus);
        ShinobiModGameTests.register(modEventBus);

        NeoForge.EVENT_BUS.addListener(NarutoCommands::register);
        NeoForge.EVENT_BUS.addListener(MissionDataManager::onAddReloadListeners);
        NeoForge.EVENT_BUS.addListener(MissionDataManager::onDatapackSync);
        NeoForge.EVENT_BUS.addListener(ShinobiMod::onServerStarting);
        NeoForge.EVENT_BUS.addListener(ShinobiMod::onServerStopping);

        if (FMLEnvironment.getDist() == Dist.CLIENT) {
            modEventBus.addListener(NarutoKeyHandler::onRegisterKeyMappings);
            NeoForge.EVENT_BUS.register(new NarutoInGameGUI());
        }
    }

    @SubscribeEvent
    public static void onServerStarting(@Nullable ServerStartingEvent event) {
        HiraishinMarkerTracker.clearAll();
        ServerSecurityValidator.resetRateLimits();
        PlayerEvents.clearAllPlayerCaches();
        TemporaryLightManager.clearAll();
    }

    @SubscribeEvent
    public static void onServerStopping(@Nullable ServerStoppingEvent event) {
        MinecraftServer server = event != null ? event.getServer() : null;
        HiraishinMarkerTracker.clearAll();
        ServerSecurityValidator.resetRateLimits();
        PlayerEvents.clearAllPlayerCaches();
        TemporaryLightManager.clearAll(server);
        if (event != null) {
            JutsuLightManager.onServerStopping(event);
        }
    }
}
