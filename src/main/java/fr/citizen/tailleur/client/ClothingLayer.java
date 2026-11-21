package fr.citizen.tailleur.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import fr.citizen.tailleur.Garment;
import fr.citizen.tailleur.Outfit;
import fr.citizen.tailleur.Wardrobe;
import fr.citizen.tailleur.paint.ClothingStyles;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;

import java.util.EnumMap;

/** Dessine les vêtements par-dessus le skin (et par-dessous l'armure). */
public class ClothingLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    private final EnumMap<Garment, PlayerModel<AbstractClientPlayer>> models = new EnumMap<>(Garment.class);

    public ClothingLayer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent,
                         EntityModelSet modelSet, boolean slim) {
        super(parent);
        for (Garment g : Garment.values()) {
            models.put(g, new PlayerModel<>(modelSet.bakeLayer(ClothingModels.layer(g, slim)), slim));
        }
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
            Wardrobe.Variant v = Wardrobe.parse(g, outfit.get(g));
            if (v == null) continue;
            ClothingStyles.Style st = v.style();

            PlayerModel<AbstractClientPlayer> model = models.get(g);
            getParentModel().copyPropertiesTo(model);
            model.setAllVisible(false);
            model.head.visible = st.head();
            model.body.visible = st.body();
            model.rightArm.visible = st.arms();
            model.leftArm.visible = st.arms();
            model.rightLeg.visible = st.legs();
            model.leftLeg.visible = st.legs();

            VertexConsumer vc = buffer.getBuffer(RenderType.entityCutoutNoCull(ClothingTextures.get(g, v)));
            model.renderToBuffer(poseStack, vc, packedLight, overlay, -1);
        }
    }
}
