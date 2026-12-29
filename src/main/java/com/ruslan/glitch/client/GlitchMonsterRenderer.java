package com.ruslan.glitch.client;

import com.ruslan.glitch.GlitchMod;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.render.entity.feature.EyesFeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.util.Identifier;

import java.util.Random;

/** Рендер чудовищ Глича: дрожание-сбои, светящиеся в темноте глаза и зубы, при желании два облика. */
public class GlitchMonsterRenderer<T extends MobEntity> extends MobEntityRenderer<T, GlitchMonsterModel<T>> {
    private static final Identifier TEXTURE = GlitchMod.id("textures/entity/monster.png");
    private static final Identifier GLOW = GlitchMod.id("textures/entity/monster_glow.png");

    private final float size;
    private final GlitchMonsterModel<T> first;
    private final GlitchMonsterModel<T> second;

    public GlitchMonsterRenderer(EntityRendererFactory.Context ctx, EntityModelLayer layer, EntityModelLayer alt, float size, float shadow) {
        super(ctx, new GlitchMonsterModel<T>(ctx.getPart(layer)), shadow);
        this.size = size;
        this.first = this.model;
        this.second = alt == null ? null : new GlitchMonsterModel<T>(ctx.getPart(alt));
        this.addFeature(new Glow<>(this));
    }

    @Override
    public void render(T entity, float yaw, float tickDelta, MatrixStack matrices, VertexConsumerProvider consumers, int light) {
        this.model = second != null && (entity.getId() & 1) == 1 ? second : first;
        matrices.push();
        Random r = new Random(entity.age / 2L * 31L + entity.getId());
        if (r.nextInt(100) < 9) { // на мгновение модель "рвётся"
            matrices.translate((r.nextDouble() - 0.5) * 0.35, 0, (r.nextDouble() - 0.5) * 0.35);
            matrices.scale(1f + (r.nextFloat() - 0.5f) * 0.35f, 1f + (r.nextFloat() - 0.3f) * 0.2f, 1f);
        }
        super.render(entity, yaw, tickDelta, matrices, consumers, light);
        matrices.pop();
    }

    @Override
    protected void scale(T entity, MatrixStack matrices, float amount) {
        matrices.scale(size, size, size);
    }

    @Override
    public Identifier getTexture(T entity) {
        return TEXTURE;
    }

    private static class Glow<T extends MobEntity> extends EyesFeatureRenderer<T, GlitchMonsterModel<T>> {
        Glow(FeatureRendererContext<T, GlitchMonsterModel<T>> context) {
            super(context);
        }

        @Override
        public RenderLayer getEyesTexture() {
            return RenderLayer.getEyes(GLOW);
        }
    }
}
