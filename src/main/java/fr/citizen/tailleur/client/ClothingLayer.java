package fr.citizen.tailleur.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import fr.citizen.tailleur.CitizenTailleur;
import fr.citizen.tailleur.Garment;
import fr.citizen.tailleur.Outfit;
import fr.citizen.tailleur.Wardrobe;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;

/** Dessine les vêtements par-dessus le skin (et par-dessous l'armure). */
public class ClothingLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    private static final Map<String, ResourceLocation> TEXTURES = new HashMap<>();

    private final EnumMap<Garment, PlayerModel<AbstractClientPlayer>> models = new EnumMap<>(Garment.class);

    public ClothingLayer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent,
                         EntityModelSet modelSet, boolean slim) {
        super(parent);
        for (Garment g : Garment.values()) {
            models.put(g, new PlayerModel<>(modelSet.bakeLayer(ClothingModels.layer(g, slim)), slim));
        }
    }

    private static ResourceLocation texture(Garment g, String fabric) {
        return TEXTURES.computeIfAbsent(g.id + "_" + fabric, k -> CitizenTailleur.id(Wardrobe.texturePath(g, fabric)));
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, AbstractClientPlayer player,
                       float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks,
                       float netHeadYaw, float headPitch) {
        if (player.isInvisible()) return;

        Outfit outfit = ClientState.outfit(player.getUUID());
        Minecraft mc = Minecraft.getInstance();
        Outfit preview = ClientState.preview();
        if (preview != null && mc.player != null && player.getUUID().equals(mc.player.getUUID())) outfit = preview;
        if (outfit.isEmpty()) return;

        int overlay = LivingEntityRenderer.getOverlayCoords(player, 0.0F);
        for (Garment g : Garment.values()) {
            String fabric = outfit.get(g);
            if (fabric == null || Wardrobe.fabric(fabric) == null) continue;

            PlayerModel<AbstractClientPlayer> model = models.get(g);
            getParentModel().copyPropertiesTo(model);
            model.setAllVisible(false);
            model.head.visible = g.head;
            model.body.visible = g.body;
            model.rightArm.visible = g.arms;
            model.leftArm.visible = g.arms;
            model.rightLeg.visible = g.legs;
            model.leftLeg.visible = g.legs;

            VertexConsumer vc = buffer.getBuffer(RenderType.entityCutoutNoCull(texture(g, fabric)));
            model.renderToBuffer(poseStack, vc, packedLight, overlay, -1);
        }
    }
}
