package fr.citizen.tailleur.compat.epicfight;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import fr.citizen.tailleur.Garment;
import fr.citizen.tailleur.Outfit;
import fr.citizen.tailleur.Wardrobe;
import fr.citizen.tailleur.client.ClientState;
import fr.citizen.tailleur.client.ClothingModels;
import fr.citizen.tailleur.client.ClothingTextures;
import fr.citizen.tailleur.paint.ClothingStyles;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.world.entity.EntityType;
import net.minecraft.client.player.AbstractClientPlayer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import fr.citizen.tailleur.CitizenTailleur;
import yesman.epicfight.api.client.neoevent.PatchedRenderersEvent;
import yesman.epicfight.api.utils.math.MathUtils;
import yesman.epicfight.api.utils.math.OpenMatrix4f;
import yesman.epicfight.client.renderer.LayerRenderer;
import yesman.epicfight.client.renderer.patched.layer.PatchedLayer;
import yesman.epicfight.world.capabilities.entitypatch.LivingEntityPatch;
import yesman.epicfight.client.world.capabilites.entitypatch.player.AbstractClientPlayerPatch;

import java.util.EnumMap;

/**
 * Epic Fight 1.21.1 bridge. Epic Fight replaces the vanilla player renderer with a
 * patched renderer, so the regular CitizenTailleur RenderLayer is not enough.
 * This layer draws each garment part using the animated Epic Fight armature pose.
 */
@EventBusSubscriber(modid = CitizenTailleur.MODID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class EpicFightCompat {
    private EpicFightCompat() {}

    @SubscribeEvent
    @SuppressWarnings({"rawtypes", "unchecked"})
    public static void modifyPlayerRenderer(PatchedRenderersEvent.Modify event) {
        var renderer = event.get(EntityType.PLAYER);
        if (renderer instanceof LayerRenderer layerRenderer) {
            layerRenderer.addCustomLayer(new AnimatedClothingLayer());
        }
    }

    private static final class AnimatedClothingLayer extends PatchedLayer<
            AbstractClientPlayer,
            AbstractClientPlayerPatch<AbstractClientPlayer>,
            PlayerModel<AbstractClientPlayer>,
            RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>>> {

        private final EnumMap<Garment, PlayerModel<AbstractClientPlayer>> wideModels = new EnumMap<>(Garment.class);
        private final EnumMap<Garment, PlayerModel<AbstractClientPlayer>> slimModels = new EnumMap<>(Garment.class);

        @Override
        protected void renderLayer(
                AbstractClientPlayerPatch<AbstractClientPlayer> entitypatch,
                AbstractClientPlayer player,
                RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> vanillaLayer,
                PoseStack poseStack,
                MultiBufferSource buffer,
                int packedLight,
                OpenMatrix4f[] poses,
                float bob,
                float yRot,
                float xRot,
                float partialTicks) {

            if (player.isInvisible()) return;

            Outfit outfit = ClientState.outfit(player.getUUID());
            Minecraft mc = Minecraft.getInstance();
            Outfit preview = ClientState.preview();
            if (preview != null && mc.player != null && player.getUUID().equals(mc.player.getUUID())) {
                outfit = preview;
            }
            if (outfit.isEmpty()) return;

            boolean slim = player.getSkin().model() == PlayerSkin.Model.SLIM;
            int overlay = LivingEntityRenderer.getOverlayCoords(player, 0.0F);

            for (Garment garment : Garment.values()) {
                Wardrobe.Variant variant = Wardrobe.parse(garment, outfit.get(garment));
                if (variant == null) continue;

                ClothingStyles.Style style = variant.style();
                PlayerModel<AbstractClientPlayer> model = model(garment, slim);
                VertexConsumer consumer = buffer.getBuffer(RenderType.entityCutoutNoCull(ClothingTextures.get(garment, variant)));

                if (style.head()) {
                    renderPart(poseStack, model.head, "Head", entitypatch, poses, consumer, packedLight, overlay);
                }
                if (style.body()) {
                    renderPart(poseStack, model.body, "Chest", entitypatch, poses, consumer, packedLight, overlay);
                }
                if (style.arms()) {
                    renderPart(poseStack, model.rightArm, "Shoulder_R", entitypatch, poses, consumer, packedLight, overlay);
                    renderPart(poseStack, model.leftArm, "Shoulder_L", entitypatch, poses, consumer, packedLight, overlay);
                }
                if (style.legs()) {
                    renderPart(poseStack, model.rightLeg, "Thigh_R", entitypatch, poses, consumer, packedLight, overlay);
                    renderPart(poseStack, model.leftLeg, "Thigh_L", entitypatch, poses, consumer, packedLight, overlay);
                }
            }
        }

        private PlayerModel<AbstractClientPlayer> model(Garment garment, boolean slim) {
            EnumMap<Garment, PlayerModel<AbstractClientPlayer>> cache = slim ? slimModels : wideModels;
            return cache.computeIfAbsent(garment, g -> new PlayerModel<>(
                    Minecraft.getInstance().getEntityModels().bakeLayer(ClothingModels.layer(g, slim)), slim));
        }

        private static void renderPart(
                PoseStack poseStack,
                ModelPart part,
                String jointName,
                AbstractClientPlayerPatch<AbstractClientPlayer> entitypatch,
                OpenMatrix4f[] poses,
                VertexConsumer consumer,
                int packedLight,
                int overlay) {

            var joint = entitypatch.getArmature().searchJointByName(jointName);
            if (joint == null || joint.getId() < 0 || joint.getId() >= poses.length) return;

            poseStack.pushPose();
            MathUtils.mulStack(poseStack, poses[joint.getId()]);
            poseStack.scale(-1.0F, -1.0F, 1.0F);

            float x = part.x, y = part.y, z = part.z;
            float xRot = part.xRot, yRot = part.yRot, zRot = part.zRot;
            part.setPos(0.0F, 0.0F, 0.0F);
            part.xRot = part.yRot = part.zRot = 0.0F;
            part.render(poseStack, consumer, packedLight, overlay, -1);
            part.setPos(x, y, z);
            part.xRot = xRot;
            part.yRot = yRot;
            part.zRot = zRot;

            poseStack.popPose();
        }
    }
}
