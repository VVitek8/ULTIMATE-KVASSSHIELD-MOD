package com.example.emotemod.client;

import com.example.emotemod.ModBlocks;
import com.example.emotemod.PianoEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

/** Рисует модель блока block/piano (16x16x16), растянутую до 3x2x3 блоков. */
public class PianoRenderer extends EntityRenderer<PianoEntity> {
    private static final ResourceLocation UNUSED = ResourceLocation.withDefaultNamespace("textures/misc/white.png");

    public PianoRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.0f;
    }

    @Override
    public ResourceLocation getTextureLocation(PianoEntity entity) {
        return UNUSED;
    }

    @Override
    public void render(PianoEntity entity, float entityYaw, float partialTick, PoseStack ps,
                       MultiBufferSource buffer, int packedLight) {
        ps.pushPose();
        ps.mulPose(Axis.YP.rotationDegrees(-entity.getYRot()));
        ps.translate(-1.5, 0.0, -1.5);
        ps.scale(3.0f, 2.0f, 3.0f);
        Minecraft.getInstance().getBlockRenderer().renderSingleBlock(
                ModBlocks.PIANO.get().defaultBlockState(), ps, buffer, packedLight, OverlayTexture.NO_OVERLAY);
        ps.popPose();
        super.render(entity, entityYaw, partialTick, ps, buffer, packedLight);
    }
}
