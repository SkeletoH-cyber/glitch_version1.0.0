package com.ruslan.glitch.client;

import com.ruslan.glitch.entity.GlitchDoubleEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;

/** Двойник выглядит в точности как игрок: берётся его собственный скин. */
public class GlitchDoubleRenderer extends MobEntityRenderer<GlitchDoubleEntity, PlayerEntityModel<GlitchDoubleEntity>> {
    public GlitchDoubleRenderer(EntityRendererFactory.Context ctx) {
        super(ctx, new PlayerEntityModel<>(ctx.getPart(EntityModelLayers.PLAYER), false), 0.5f);
    }

    @Override
    public void render(GlitchDoubleEntity entity, float yaw, float tickDelta, MatrixStack matrices, VertexConsumerProvider consumers, int light) {
        this.model.sneaking = entity.isInSneakingPose();
        super.render(entity, yaw, tickDelta, matrices, consumers, light);
    }

    @Override
    public Identifier getTexture(GlitchDoubleEntity entity) {
        var player = MinecraftClient.getInstance().player;
        return player != null ? player.getSkinTextures().texture() : Identifier.of("minecraft", "textures/entity/player/wide/steve.png");
    }
}
