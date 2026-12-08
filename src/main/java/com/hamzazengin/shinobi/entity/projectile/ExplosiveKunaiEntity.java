package com.hamzazengin.shinobi.entity.projectile;

import com.hamzazengin.shinobi.config.NarutoConfig;
import com.hamzazengin.shinobi.entity.NarutoEntities;
import com.hamzazengin.shinobi.item.NarutoItems;
import com.hamzazengin.shinobi.sounds.NarutoSounds;
import com.hamzazengin.shinobi.util.WorldProtectionHelper;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;

/**
 * Thrown explosive kunai projectile that detonates immediately on entity impact
 * or 10 ticks after embedding in a block.
 */
public class ExplosiveKunaiEntity extends KunaiEntity {

    private static final int GROUND_FUSE_TICKS = 10;

    public ExplosiveKunaiEntity(EntityType<? extends ExplosiveKunaiEntity> type, Level worldIn) {
        super(type, worldIn);
    }

    public ExplosiveKunaiEntity(Level worldIn, LivingEntity shooter) {
        super(NarutoEntities.EXPLOSIVE_KUNAI.get(), shooter, worldIn, new ItemStack(NarutoItems.EXPLOSIVE_KUNAI.get()));
    }

    public static void explodeKunai(Entity entity) {
        if (entity == null || entity.level().isClientSide()) {
            return;
        }
        Level level = entity.level();
        Entity source = entity instanceof ExplosiveKunaiEntity kunai && kunai.getOwner() != null
                ? kunai.getOwner()
                : entity;
        Level.ExplosionInteraction interaction = WorldProtectionHelper.getExplosionInteraction(
                level,
                entity.blockPosition(),
                source,
                NarutoConfig.kunaiBlockDamage
        );
        level.explode(
                entity,
                entity.getX(),
                entity.getY(),
                entity.getZ(),
                NarutoConfig.kunaiExplosionRadius,
                interaction
        );
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide() && this.isInGround() && this.inGroundTime >= GROUND_FUSE_TICKS) {
            explodeKunai(this);
            this.discard();
        }
    }

    @Override
    protected void onHitEntity(EntityHitResult hitResult) {
        super.onHitEntity(hitResult);
        if (!this.level().isClientSide()) {
            explodeKunai(this);
            this.discard();
        }
    }

    @Override
    protected SoundEvent getDefaultHitGroundSoundEvent() {
        return NarutoSounds.KUNAI_THUD.get();
    }

    @Override
    public void setSoundEvent(SoundEvent sound) {
        super.setSoundEvent(this.getDefaultHitGroundSoundEvent());
    }

    @Override
    protected ItemStack getDefaultPickupItem() {
        return new ItemStack(NarutoItems.EXPLOSIVE_KUNAI.get());
    }
}
