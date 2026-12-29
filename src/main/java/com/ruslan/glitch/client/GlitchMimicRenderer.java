package com.ruslan.glitch.client;

import com.ruslan.glitch.GlitchMod;
import com.ruslan.glitch.entity.GlitchMimicEntity;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.RotationAxis;

/** Пока мимик спит, рисуется самый настоящий ванильный сундук (с рамкой выделения). Проснувшись, он показывает пасть. */
public class GlitchMimicRenderer extends MobEntityRenderer<GlitchMimicEntity, GlitchMimicModel> {
    private static final Identifier TEXTURE = GlitchMod.id("textures/entity/glitch_mimic.png");

    public GlitchMimicRenderer(EntityRendererFactory.Context ctx) {
        super(ctx, new GlitchMimicModel(ctx.getPart(GlitchMimicModel.LAYER)), 0.0f);
    }

    @Override
    public void render(GlitchMimicEntity entity, float yaw, float tickDelta, MatrixStack matrices, VertexConsumerProvider consumers, int light) {
        if (entity.isAwake()) {
            this.shadowRadius = 0.5f;
            super.render(entity, yaw, tickDelta, matrices, consumers, light);
            return;
        }
        this.shadowRadius = 0.0f;
        float snapped = Math.round(entity.getYaw() / 90f) * 90f;
        matrices.push();
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180f - snapped));
        matrices.translate(-0.5, 0.0, -0.5);
        MinecraftClient.getInstance().getBlockRenderManager()
                .renderBlockAsEntity(Blocks.CHEST.getDefaultState(), matrices, consumers, light, OverlayTexture.DEFAULT_UV);
        matrices.pop();
        if (MinecraftClient.getInstance().targetedEntity == entity) { // такая же рамка, как у настоящего блока
            WorldRenderer.drawBox(matrices, consumers.getBuffer(RenderLayer.getLines()),
                    -0.4375, 0.0, -0.4375, 0.4375, 0.875, 0.4375, 0f, 0f, 0f, 0.4f);
        }
    }

    @Override
    public Identifier getTexture(GlitchMimicEntity entity) {
        return TEXTURE;
    }
}
