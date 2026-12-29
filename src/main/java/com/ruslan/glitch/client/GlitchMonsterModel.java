package com.ruslan.glitch.client;

import com.ruslan.glitch.GlitchMod;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.render.entity.model.SinglePartEntityModel;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;

/**
 * Общая модель для существ Глича: чёрно-фиолетовая "шахматка", длинные когти, огромные пасти, парящие осколки.
 * Шесть обликов: когтистый, паучий, зверь на четвереньках, с пустой рамкой вместо головы, "голова", громила и титан (босс).
 * Ноги всегда стоят на y = 24. Светящиеся части (глаза и зубы) берут белую полосу текстуры.
 */
public class GlitchMonsterModel<T extends Entity> extends SinglePartEntityModel<T> {
    public static final EntityModelLayer CLAW = layer("monster_claw");
    public static final EntityModelLayer SPIDER = layer("monster_spider");
    public static final EntityModelLayer BEAST = layer("monster_beast");
    public static final EntityModelLayer FRAME = layer("monster_frame");
    public static final EntityModelLayer HEAD = layer("monster_head");
    public static final EntityModelLayer BRUTE = layer("monster_brute");
    public static final EntityModelLayer TITAN = layer("monster_titan");

    private final ModelPart root;
    private final ModelPart head;
    private final ModelPart jaw;
    private final ModelPart armR;
    private final ModelPart armL;
    private final ModelPart legR;
    private final ModelPart legL;
    private final ModelPart bits;
    private final ModelPart[] limbs = new ModelPart[4];

    private static EntityModelLayer layer(String name) {
        return new EntityModelLayer(GlitchMod.id(name), "main");
    }

    public GlitchMonsterModel(ModelPart root) {
        this.root = root;
        this.head = root.getChild("head");
        this.jaw = head.getChild("jaw");
        this.armR = root.getChild("arm_r");
        this.armL = root.getChild("arm_l");
        this.legR = root.getChild("leg_r");
        this.legL = root.getChild("leg_l");
        this.bits = root.getChild("bits");
        for (int i = 0; i < 4; i++) limbs[i] = root.getChild("limb" + i);
    }

    @Override
    public ModelPart getPart() {
        return root;
    }

    @Override
    public void setAngles(T entity, float limbAngle, float limbDistance, float t, float headYaw, float headPitch) {
        root.traverse().forEach(ModelPart::resetTransform);
        if (entity instanceof com.ruslan.glitch.entity.GlitchStalkerEntity s && s.isFrozen()) { // застыл, пока смотрят
            head.roll += 0.4f;
            armR.pitch -= 1.3f;
            armL.pitch -= 1.3f;
            jaw.pitch += 0.4f;
            return;
        }
        float move = Math.min(1f, limbDistance);
        float twitch = ((entity.age / 4) % 17 == 0) ? 1f : 0f; // резкие "сбои" позы
        head.yaw += headYaw * 0.017453292f * 0.7f + twitch * 0.35f;
        head.pitch += headPitch * 0.017453292f * 0.5f;
        head.roll += 0.14f * MathHelper.sin(t * 0.06f) + twitch * 0.5f;
        jaw.pitch += 0.22f + 0.2f * MathHelper.sin(t * 0.21f) + move * 0.25f;
        float swing = MathHelper.sin(limbAngle * 0.66f) * move;
        legR.pitch += swing * 0.9f;
        legL.pitch -= swing * 0.9f;
        armR.pitch += -swing * 0.7f - move * 0.35f + 0.08f * MathHelper.sin(t * 0.09f);
        armL.pitch += swing * 0.7f - move * 0.35f + 0.08f * MathHelper.cos(t * 0.11f);
        armR.roll += 0.05f * MathHelper.sin(t * 0.07f) + twitch * 0.25f;
        armL.roll -= 0.05f * MathHelper.sin(t * 0.08f) + twitch * 0.25f;
        if (this.handSwingProgress > 0f) { // удар когтями
            float a = MathHelper.sin(this.handSwingProgress * (float) Math.PI);
            armR.pitch -= a * 1.6f;
            armL.pitch -= a * 1.2f;
            jaw.pitch += a * 0.5f;
        }
        for (int i = 0; i < 4; i++) {
            float phase = t * (0.12f + 0.12f * move) + i * 1.7f;
            limbs[i].roll += 0.16f * MathHelper.sin(phase) * (i < 2 ? 1f : -1f);
            limbs[i].yaw += 0.2f * MathHelper.cos(phase * 0.8f);
        }
        bits.pivotY += MathHelper.sin(t * 0.08f) * 1.6f;
        bits.yaw += MathHelper.sin(t * 0.025f) * 0.35f;
        if (twitch > 0f) bits.pivotX += 1.5f;
    }

    // ------------------------------------------------------------------ построение

    private static ModelPartBuilder b() {
        return ModelPartBuilder.create();
    }

    private static ModelPartBuilder body(ModelPartBuilder p, float x, float y, float z, float w, float h, float d) {
        return p.uv(0, 0).cuboid(x, y, z, w, h, d);
    }

    private static ModelPartBuilder lit(ModelPartBuilder p, float x, float y, float z, float w, float h, float d) {
        return p.uv(0, 112).cuboid(x, y, z, w, h, d);
    }

    private static ModelPartData part(ModelPartData parent, String name, ModelPartBuilder p, float x, float y, float z) {
        return parent.addChild(name, p, ModelTransform.pivot(x, y, z));
    }

    private static ModelPartData part(ModelPartData parent, String name, ModelPartBuilder p, float x, float y, float z,
                                      float pitch, float yaw, float roll) {
        return parent.addChild(name, p, ModelTransform.of(x, y, z, pitch, yaw, roll));
    }

    /** Ряд острых зубов: вниз (dir = 1) или вверх (dir = -1). */
    private static ModelPartBuilder teeth(ModelPartBuilder p, float x0, float x1, float y, float z, int len, int dir) {
        int i = 0;
        for (float x = x0; x < x1; x += 2f, i++) {
            float l = len - (i % 3);
            lit(p, x, dir > 0 ? y : y - l, z, 1f, l, 1f);
        }
        return p;
    }

    private static ModelPartBuilder claws(ModelPartBuilder p, float y, int count, float len, float spread) {
        for (int i = 0; i < count; i++) {
            float x = -spread / 2f + i * spread / Math.max(1, count - 1) - 0.5f;
            body(p, x, y, -2.5f, 1f, len - Math.abs(i - count / 2f), 1f);
            body(p, x, y + len - 2f, -4f, 1f, 1f, 2f);
        }
        return p;
    }

    private static void floating(ModelPartData root, float radius, float top, float bottom, int count) {
        ModelPartBuilder p = b();
        for (int i = 0; i < count; i++) {
            float a = i * 2.39996f;
            float r = radius * (0.7f + 0.3f * ((i * 7) % 5) / 4f);
            float s = 1f + (i * 3) % 3;
            body(p, MathHelper.cos(a) * r, top + (bottom - top) * ((i * 13) % count) / (float) count, MathHelper.sin(a) * r * 0.6f, s, s, s);
        }
        part(root, "bits", p, 0f, 0f, 0f);
    }

    private static void noLimbs(ModelPartData root) {
        for (int i = 0; i < 4; i++) part(root, "limb" + i, b(), 0f, 0f, 0f).addChild("tip", b(), ModelTransform.NONE);
    }

    private static void arm(ModelPartData root, String name, float side, float x, float y, float z,
                            float upper, float fore, float thick, int fingers, float clawLen) {
        ModelPartData a = part(root, name, body(b(), -thick / 2f, -1f, -thick / 2f, thick, upper, thick),
                x, y, z, -0.1f, 0f, -0.28f * side);
        ModelPartBuilder f = body(b(), -thick / 2f + 0.5f, 0f, -thick / 2f + 0.5f, thick - 1f, fore, thick - 1f);
        body(f, -thick, fore - 1f, -thick / 2f - 1f, thick * 2f, 3f, thick + 1f);
        claws(f, fore + 2f, fingers, clawLen, thick * 2f - 1f);
        part(a, "fore", f, 0f, upper - 2f, 0f, -0.45f, 0f, 0.1f * side);
    }

    private static void leg(ModelPartData root, String name, float x, float y, float thick, float length) {
        ModelPartBuilder p = body(b(), -thick / 2f, 0f, -thick / 2f, thick, length, thick);
        body(p, -thick / 2f - 1f, length - 2f, -thick / 2f - 3f, thick + 2f, 2f, thick + 4f);
        part(root, name, p, x, y, 0f);
    }

    private static TexturedModelData done(ModelData data) {
        return TexturedModelData.of(data, 128, 128);
    }

    /** Когтистый: тощий, с огромной пастью и руками до земли. */
    public static TexturedModelData claw() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        part(root, "torso", body(body(b(), -3f, -6f, -2f, 6f, 7f, 4f), -6f, -14f, -3f, 12f, 8f, 6f), 0f, 6f, 0f);
        ModelPartBuilder h = body(b(), -4f, -10f, -5f, 8f, 11f, 8f);
        lit(h, -3f, -7f, -5.3f, 2f, 1f, 0.5f);
        lit(h, 1f, -7f, -5.3f, 2f, 1f, 0.5f);
        teeth(h, -3.5f, 4f, -4f, -5.5f, 5, 1);
        ModelPartData head = part(root, "head", h, 0f, -8f, -1f);
        part(head, "jaw", teeth(body(b(), -3.5f, 0f, -4f, 7f, 4f, 4f), -3.5f, 4f, 0f, -4.3f, 4, -1), 0f, 2f, -1f);
        arm(root, "arm_r", -1f, -7f, -6f, 0f, 15f, 13f, 3f, 4, 9f);
        arm(root, "arm_l", 1f, 7f, -6f, 0f, 15f, 13f, 3f, 4, 9f);
        leg(root, "leg_r", -3f, 6f, 3f, 18f);
        leg(root, "leg_l", 3f, 6f, 3f, 18f);
        noLimbs(root);
        floating(root, 11f, -16f, 16f, 16);
        return done(data);
    }

    /** Паучий: за спиной четыре длинные суставчатые конечности. */
    public static TexturedModelData spider() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        part(root, "torso", body(body(b(), -4f, -5f, -3f, 8f, 8f, 6f), -7f, -13f, -4f, 14f, 9f, 8f), 0f, 10f, 0f);
        ModelPartBuilder h = body(b(), -4f, -9f, -5f, 8f, 9f, 8f);
        lit(h, -3f, -7f, -5.3f, 2f, 1f, 0.5f);
        lit(h, 1f, -7f, -5.3f, 2f, 1f, 0.5f);
        teeth(h, -3.5f, 4f, -3.5f, -5.5f, 6, 1);
        ModelPartData head = part(root, "head", h, 0f, -3f, -3f);
        part(head, "jaw", teeth(body(b(), -3.5f, 0f, -4f, 7f, 5f, 4f), -3.5f, 4f, 0f, -4.3f, 4, -1), 0f, 0f, -1f);
        arm(root, "arm_r", -1f, -8f, -1f, -1f, 10f, 9f, 3f, 3, 6f);
        arm(root, "arm_l", 1f, 8f, -1f, -1f, 10f, 9f, 3f, 3, 6f);
        leg(root, "leg_r", -4f, 11f, 4f, 13f);
        leg(root, "leg_l", 4f, 11f, 4f, 13f);
        for (int i = 0; i < 4; i++) {
            float side = i < 2 ? -1f : 1f;
            float raise = (i % 2 == 0) ? 0.85f : 0.3f;
            ModelPartData limb = part(root, "limb" + i, body(b(), side < 0 ? -15f : 0f, -1f, -1f, 15f, 2f, 2f),
                    5f * side, -1f, 3f, 0f, 0.25f * side, -raise * side);
            ModelPartBuilder tip = body(b(), -1f, 0f, -1f, 2f, 18f, 2f);
            body(tip, -0.5f, 18f, -0.5f, 1f, 6f, 1f);
            part(limb, "tip", tip, 14f * side, 0f, 0f, 0f, 0f, raise * side * 0.75f);
        }
        floating(root, 14f, -16f, 12f, 16);
        return done(data);
    }

    /** Зверь на четвереньках. */
    public static TexturedModelData beast() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        part(root, "torso", body(body(b(), -6f, -5f, -6f, 12f, 9f, 14f), -7f, -8f, 0f, 14f, 5f, 9f), 0f, 13f, 0f);
        ModelPartBuilder h = body(b(), -5f, -7f, -9f, 10f, 10f, 9f);
        lit(h, -3.5f, -5f, -9.3f, 2f, 1f, 0.5f);
        lit(h, 1.5f, -5f, -9.3f, 2f, 1f, 0.5f);
        teeth(h, -4.5f, 5f, -1f, -9.4f, 6, 1);
        ModelPartData head = part(root, "head", h, 0f, 11f, -5f);
        part(head, "jaw", teeth(body(b(), -4.5f, 0f, -7f, 9f, 3f, 7f), -4.5f, 5f, 0f, -7.3f, 4, -1), 0f, 5f, -1f);
        for (int s = -1; s <= 1; s += 2) {
            ModelPartData a = part(root, s < 0 ? "arm_r" : "arm_l", body(b(), -1.5f, -1f, -1.5f, 3f, 10f, 3f),
                    7f * s, 11f, -3f, -0.35f, 0f, -0.6f * s);
            ModelPartBuilder f = body(b(), -1f, 0f, -1f, 2f, 8f, 2f);
            claws(f, 6f, 3, 6f, 5f);
            part(a, "fore", f, 0f, 9f, 0f, 0.1f, 0f, 0.5f * s);
            leg(root, s < 0 ? "leg_r" : "leg_l", 6f * s, 13f, 3f, 11f);
        }
        noLimbs(root);
        floating(root, 13f, 0f, 18f, 14);
        return done(data);
    }

    /** Вместо головы пустая светящаяся рамка, руки-лезвия. */
    public static TexturedModelData frame() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        part(root, "torso", body(body(body(b(), -1.5f, -5f, -1.5f, 3f, 7f, 3f), -4f, -9f, -2f, 8f, 4f, 4f), -6f, -13f, -2.5f, 12f, 5f, 5f), 0f, 10f, 0f);
        ModelPartBuilder h = body(b(), -5f, -10f, -3f, 10f, 2f, 6f);
        body(h, -5f, -2f, -3f, 10f, 2f, 6f);
        body(h, -5f, -8f, -3f, 2f, 6f, 6f);
        body(h, 3f, -8f, -3f, 2f, 6f, 6f);
        lit(h, -3f, -8f, -3.2f, 6f, 0.5f, 0.5f);
        lit(h, -3f, -2.5f, -3.2f, 6f, 0.5f, 0.5f);
        lit(h, -3f, -8f, -3.2f, 0.5f, 6f, 0.5f);
        lit(h, 2.5f, -8f, -3.2f, 0.5f, 6f, 0.5f);
        ModelPartData head = part(root, "head", h, 0f, -3f, -1f);
        part(head, "jaw", body(body(body(b(), -3f, 0f, -2f, 1f, 7f, 1f), 0f, 0f, -2f, 1f, 9f, 1f), 2f, 0f, -2f, 1f, 5f, 1f), 0f, 0f, 0f);
        arm(root, "arm_r", -1f, -7f, -2f, 0f, 11f, 10f, 2f, 3, 11f);
        arm(root, "arm_l", 1f, 7f, -2f, 0f, 11f, 10f, 2f, 3, 11f);
        leg(root, "leg_r", -2.5f, 11f, 2f, 13f);
        leg(root, "leg_l", 2.5f, 11f, 2f, 13f);
        noLimbs(root);
        floating(root, 10f, -12f, 16f, 14);
        return done(data);
    }

    /** Почти одна голова: огромная пасть на коротких ногах. */
    public static TexturedModelData headBeast() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        part(root, "torso", body(b(), -7f, -5f, -4f, 14f, 8f, 9f), 0f, 14f, 0f);
        ModelPartBuilder h = body(b(), -8f, -15f, -7f, 16f, 14f, 12f);
        lit(h, -5f, -11f, -7.3f, 2f, 1f, 0.5f);
        lit(h, 3f, -11f, -7.3f, 2f, 1f, 0.5f);
        teeth(h, -7f, 7f, -7f, -7.5f, 6, 1);
        ModelPartData head = part(root, "head", h, 0f, 11f, 0f);
        part(head, "jaw", teeth(body(b(), -7f, 0f, -7f, 14f, 4f, 9f), -7f, 7f, 0f, -7.3f, 5, -1), 0f, -1f, 0f);
        arm(root, "arm_r", -1f, -8f, 11f, 0f, 6f, 5f, 3f, 3, 5f);
        arm(root, "arm_l", 1f, 8f, 11f, 0f, 6f, 5f, 3f, 3, 5f);
        leg(root, "leg_r", -4f, 17f, 4f, 7f);
        leg(root, "leg_l", 4f, 17f, 4f, 7f);
        noLimbs(root);
        floating(root, 14f, -6f, 18f, 18);
        return done(data);
    }

    /** Громила: горы блоков, руки-столбы до земли, маленькая голова в плечах. */
    public static TexturedModelData brute() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartBuilder torso = body(b(), -10f, -16f, -6f, 20f, 14f, 12f);
        body(torso, -7f, -3f, -4f, 14f, 8f, 8f);
        body(torso, -13f, -21f, -4f, 8f, 7f, 9f);
        body(torso, 5f, -20f, -4f, 8f, 6f, 9f);
        part(root, "torso", torso, 0f, 8f, 0f);
        ModelPartBuilder h = body(b(), -4f, -7f, -6f, 8f, 9f, 8f);
        lit(h, -3f, -5f, -6.3f, 2f, 1f, 0.5f);
        lit(h, 1f, -5f, -6.3f, 2f, 1f, 0.5f);
        teeth(h, -3.5f, 4f, -2f, -6.4f, 4, 1);
        ModelPartData head = part(root, "head", h, 0f, -7f, -4f);
        part(head, "jaw", teeth(body(b(), -3.5f, 0f, -4f, 7f, 3f, 5f), -3.5f, 4f, 0f, -4.3f, 3, -1), 0f, 2f, -2f);
        for (int s = -1; s <= 1; s += 2) {
            ModelPartData a = part(root, s < 0 ? "arm_r" : "arm_l", body(b(), -4f, -2f, -4f, 8f, 17f, 8f),
                    13f * s, -6f, 0f, -0.1f, 0f, -0.12f * s);
            part(a, "fore", body(body(b(), -4.5f, 0f, -4.5f, 9f, 13f, 9f), -5.5f, 12f, -6f, 11f, 5f, 11f), 0f, 14f, 0f, -0.15f, 0f, 0f);
            leg(root, s < 0 ? "leg_r" : "leg_l", 5f * s, 12f, 6f, 12f);
        }
        noLimbs(root);
        floating(root, 18f, -22f, 14f, 20);
        return done(data);
    }

    /** Титан (боссовая форма): очень высокий, лицо в полтуловища и гигантские кисти. */
    public static TexturedModelData titan() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartBuilder torso = body(b(), -3f, -8f, -2.5f, 6f, 9f, 5f);
        body(torso, -8f, -18f, -4f, 16f, 10f, 8f);
        body(torso, -13f, -23f, -1f, 3f, 9f, 3f);
        body(torso, -15f, -27f, -1f, 4f, 4f, 3f);
        part(root, "torso", torso, 0f, 0f, 0f);
        ModelPartBuilder h = body(b(), -5f, -13f, -6f, 10f, 19f, 9f);
        lit(h, -4f, -10f, -6.4f, 2f, 2f, 0.5f);
        lit(h, 2f, -10f, -6.4f, 2f, 2f, 0.5f);
        teeth(h, -4.5f, 5f, -6f, -6.5f, 7, 1);
        ModelPartData head = part(root, "head", h, 0f, -15f, -4f);
        part(head, "jaw", teeth(body(b(), -4.5f, 0f, -4f, 9f, 5f, 5f), -4.5f, 5f, 0f, -4.4f, 6, -1), 0f, 7f, -1.5f);
        arm(root, "arm_r", -1f, -10f, -15f, 0f, 19f, 17f, 4f, 5, 13f);
        arm(root, "arm_l", 1f, 10f, -15f, 0f, 19f, 17f, 4f, 5, 13f);
        leg(root, "leg_r", -4f, 0f, 4f, 24f);
        leg(root, "leg_l", 4f, 0f, 4f, 24f);
        noLimbs(root);
        floating(root, 18f, -34f, 20f, 26);
        return done(data);
    }
}
