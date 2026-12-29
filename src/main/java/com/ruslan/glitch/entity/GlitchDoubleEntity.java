package com.ruslan.glitch.entity;

import com.ruslan.glitch.ModSounds;
import com.ruslan.glitch.network.ScarePayload;
import com.ruslan.glitch.world.GlitchDirector;
import com.ruslan.glitch.world.Tr;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.EntityPose;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.UUID;

/**
 * Двойник: копия игрока с его скином и ником. Стоит вдали и повторяет движения (приседает, машет рукой),
 * смотрит не отрываясь. Подойдёшь или будешь долго смотреть, исчезнет. Иногда появляется прямо за спиной.
 */
public class GlitchDoubleEntity extends HostileEntity {
    private UUID owner;
    private boolean behind = false;
    private boolean announced = false;
    private int life = 700;
    private int stared = 0;
    private int seenTimer = -1;

    public GlitchDoubleEntity(EntityType<? extends HostileEntity> type, World world) {
        super(type, world);
    }

    public static DefaultAttributeContainer.Builder createAttributes() {
        return HostileEntity.createHostileAttributes();
    }

    public void bind(ServerPlayerEntity p, boolean behind, boolean announce) {
        this.owner = p.getUuid();
        this.behind = behind;
        this.announced = announce;
        this.setCustomName(Text.literal(p.getName().getString()));
        this.setCustomNameVisible(!behind);
        if (announce) {
            p.sendMessage(Text.literal("§e" + p.getName().getString() + (Tr.russian ? " присоединился к игре" : " joined the game")), false);
        }
    }

    @Override
    protected void initGoals() {
    }

    @Override
    public void tick() {
        super.tick();
        if (!(this.getWorld() instanceof ServerWorld sw)) return;
        ServerPlayerEntity p = owner == null ? null : sw.getServer().getPlayerManager().getPlayer(owner);
        if (p == null || p.getWorld() != sw || --life <= 0) {
            leave(sw, p);
            return;
        }
        Vec3d d = p.getEyePos().subtract(this.getEyePos());
        float yaw = (float) (MathHelper.atan2(d.z, d.x) * 180.0 / Math.PI) - 90f;
        float pitch = (float) (-(MathHelper.atan2(d.y, Math.sqrt(d.x * d.x + d.z * d.z)) * 180.0 / Math.PI));
        this.setYaw(yaw);
        this.setBodyYaw(yaw);
        this.setHeadYaw(yaw);
        this.setPitch(pitch);
        this.setPose(p.isSneaking() ? EntityPose.CROUCHING : EntityPose.STANDING);
        if (p.handSwinging && !this.handSwinging) this.swingHand(Hand.MAIN_HAND);

        double len = d.length();
        boolean seen = len > 0.01 && p.getRotationVec(1.0f).dotProduct(d.multiply(-1.0 / len)) > 0.78 && p.canSee(this);
        if (behind) {
            if (seen && seenTimer < 0) seenTimer = 12;
            if (seenTimer > 0 && --seenTimer == 0) {
                ServerPlayNetworking.send(p, new ScarePayload(16, 0));
                leave(sw, p);
            }
        } else {
            if (seen) stared++;
            if (this.squaredDistanceTo(p) < 81.0) {
                ServerPlayNetworking.send(p, new ScarePayload(10, 3));
                leave(sw, p);
            } else if (stared > 80) {
                leave(sw, p);
            }
        }
    }

    private void leave(ServerWorld sw, ServerPlayerEntity p) {
        GlitchDirector.puff(sw, this.getX(), this.getY(), this.getZ());
        sw.playSound(null, this.getBlockPos(), ModSounds.ENTITY_TELEPORT, SoundCategory.HOSTILE, 0.6f, 0.7f);
        if (announced && p != null) {
            p.sendMessage(Text.literal("§e" + p.getName().getString() + (Tr.russian ? " покинул игру" : " left the game")), false);
        }
        this.discard();
    }

    @Override
    public boolean damage(DamageSource source, float amount) {
        if (this.getWorld() instanceof ServerWorld sw) {
            leave(sw, owner == null ? null : sw.getServer().getPlayerManager().getPlayer(owner));
        }
        return false;
    }

    @Override
    public boolean shouldSave() {
        return false;
    }
}
