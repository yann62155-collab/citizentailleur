package fr.citizen.tailleur.client;

import com.mojang.blaze3d.platform.InputConstants;
import fr.citizen.tailleur.CitizenTailleur;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import org.lwjgl.glfw.GLFW;

public final class ClientEvents {
    public static final KeyMapping CHANGER = new KeyMapping(
            "key.citizentailleur.changer",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_K,
            "key.categories.citizentailleur");

    private ClientEvents() {}

    @EventBusSubscriber(modid = CitizenTailleur.MODID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static final class ModBus {
        @SubscribeEvent
        public static void onKeys(RegisterKeyMappingsEvent event) {
            event.register(CHANGER);
        }

        @SubscribeEvent
        public static void onLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
            ClothingModels.registerLayers(event);
        }

        @SubscribeEvent
        public static void onAddLayers(EntityRenderersEvent.AddLayers event) {
            for (PlayerSkin.Model skin : event.getSkins()) {
                EntityRenderer<? extends Player> renderer = event.getSkin(skin);
                if (renderer instanceof PlayerRenderer pr) {
                    pr.addLayer(new ClothingLayer(pr, event.getEntityModels(), skin == PlayerSkin.Model.SLIM));
                }
            }
        }

        @SubscribeEvent
        public static void onClientSetup(FMLClientSetupEvent event) {
            if (!ModList.get().isLoaded("epicfight")) return;
            event.enqueueWork(() -> {
                try {
                    // Isolate Epic Fight references in a class that is loaded only when Epic Fight is installed.
                    Class<?> compat = Class.forName("fr.citizen.tailleur.compat.epicfight.EpicFightCompat");
                    compat.getMethod("register").invoke(null);
                    CitizenTailleur.LOGGER.info("[Citizen Tailleur] Compatibilité Epic Fight activée.");
                } catch (ReflectiveOperationException | LinkageError error) {
                    CitizenTailleur.LOGGER.error("[Citizen Tailleur] Impossible d'activer la compatibilité Epic Fight.", error);
                }
            });
        }

        @SubscribeEvent
        public static void onGuiLayers(RegisterGuiLayersEvent event) {
            event.registerAboveAll(CitizenTailleur.id("tailleur_hud"), TailleurHud::render);
        }
    }

    @EventBusSubscriber(modid = CitizenTailleur.MODID, value = Dist.CLIENT)
    public static final class GameBus {
        @SubscribeEvent
        public static void onTick(ClientTickEvent.Post event) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null) return;
            while (CHANGER.consumeClick()) {
                if (mc.screen == null && ClientState.inZone()) mc.setScreen(new WardrobeScreen());
            }
            if (mc.screen instanceof WardrobeScreen && !ClientState.inZone()) mc.setScreen(null);
        }

        @SubscribeEvent
        public static void onLogout(ClientPlayerNetworkEvent.LoggingOut event) {
            ClientState.reset();
        }
    }
}
