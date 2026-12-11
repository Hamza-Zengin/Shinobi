package com.hamzazengin.shinobi.abilities.jutsus;

import com.hamzazengin.shinobi.abilities.Ability;
import com.hamzazengin.shinobi.abilities.ChakraElement;
import com.hamzazengin.shinobi.capabilities.INinjaData;
import com.hamzazengin.shinobi.capabilities.NinjaRank;
import com.hamzazengin.shinobi.entity.jutsuprojectile.VacuumSphereEntity;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/**
 * Fūton: Vacuum Spheres (Shinkūgyoku - 風遁·真空玉)
 * Rapidly fires 3 staggered piercing wind spheres forward.
 */
public class VacuumSpheresAbility extends Ability implements Ability.Cooldown {

    @Override
    public ActivationType activationType() {
        return ActivationType.INSTANT;
    }

    @Override
    public ChakraElement getChakraElement() {
        return ChakraElement.WIND;
    }

    @Override
    public NinjaRank getDefaultRequiredRank() {
        return NinjaRank.CHUNIN;
    }

    @Override
    public float getDefaultChakraCost() {
        return 26.0f;
    }

    @Override
    public int getDefaultCooldown() {
        return 110;
    }

    @Override
    public float getDefaultDamage() {
        return 6.5f;
    }

    @Override
    public void performServer(Player player, INinjaData ninjaData, int ticksActive) {
        if (!(player.level() instanceof ServerLevel)) return;

        int mastery = ninjaData != null ? ninjaData.getMastery(this.getRegistryName()) : 0;
        float damagePerSphere = this.getDamage(ninjaData);
        double speed = com.hamzazengin.shinobi.capabilities.NinjaMasteryHelper.scaleSpeed(
                2.070D, mastery, com.hamzazengin.shinobi.capabilities.NinjaMasteryHelper.JutsuScalingProfile.AGILE_PROJECTILE);
        int maxLife = com.hamzazengin.shinobi.capabilities.NinjaMasteryHelper.computeProjectileLifeTicks(
                44.0D, speed, mastery,
                com.hamzazengin.shinobi.capabilities.NinjaMasteryHelper.JutsuScalingProfile.AGILE_PROJECTILE,
                0.99D);

        fireSphere(player, damagePerSphere, speed, maxLife);
        if (ninjaData != null) {
            ninjaData.scheduleDelayedTickEvent(p -> fireSphere(p, damagePerSphere, speed, maxLife), 4);
            ninjaData.scheduleDelayedTickEvent(p -> fireSphere(p, damagePerSphere, speed, maxLife), 8);
            if (getMasteryTier(mastery) >= 5) {
                ninjaData.scheduleDelayedTickEvent(p -> fireSphere(p, damagePerSphere, speed, maxLife), 12);
            }
        }
    }

    private static void fireSphere(Player player, float damage, double speed, int maxLife) {
        if (player == null || !player.isAlive() || !(player.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        Vec3 look = player.getLookAngle();
        Vec3 spawnPos = player.getEyePosition().add(look.scale(1.1D));

        serverLevel.playSound(null, player.blockPosition(), SoundEvents.PHANTOM_FLAP, SoundSource.PLAYERS, 1.1F, 1.35F);

        VacuumSphereEntity sphere = new VacuumSphereEntity(serverLevel, player);
        sphere.setPos(spawnPos.x, spawnPos.y, spawnPos.z);
        sphere.setYRot(player.getYRot());
        sphere.setXRot(player.getXRot());
        sphere.setDamage(damage);
        sphere.setMaxLife(maxLife);
        sphere.setDeltaMovement(look.scale(speed));
        serverLevel.addFreshEntity(sphere);

        serverLevel.sendParticles(ParticleTypes.CLOUD, spawnPos.x, spawnPos.y, spawnPos.z,
                6, 0.2D, 0.2D, 0.2D, 0.06D,
                ClientboundLevelParticlesPacket.RandomizationType.DEFAULT);
    }
}
