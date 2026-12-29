package com.ruslan.glitch.client;

import com.ruslan.glitch.GlitchMod;
import com.ruslan.glitch.entity.GlitchEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;

/** Глич: обычный облик, а в финальном бою превращается в титана. */
public class GlitchSwitchRenderer extends EntityRenderer<GlitchEntity> {
    private final GlitchRenderer<GlitchEntity> normal;
    private final GlitchMonsterRenderer<GlitchEntity> titan;

    public GlitchSwitchRenderer(EntityRendererFactory.Context ctx) {
        super(ctx);
        this.normal = new GlitchRenderer<>(ctx, GlitchMod.id("textures/entity/glitch.png"), 30);
        this.titan = new GlitchMonsterRenderer<>(ctx, GlitchMonsterModel.TITAN, null, 0.85f, 1.2f);
    }

    @Override
    public void render(GlitchEntity entity, float yaw, float tickDelta, MatrixStack matrices, VertexConsumerProvider consumers, int light) {
        if (entity.isBossForm()) titan.render(entity, yaw, tickDelta, matrices, consumers, light);
        else normal.render(entity, yaw, tickDelta, matrices, consumers, light);
    }

    @Override
    public Identifier getTexture(GlitchEntity entity) {
        return entity.isBossForm() ? titan.getTexture(entity) : normal.getTexture(entity);
    }
}
