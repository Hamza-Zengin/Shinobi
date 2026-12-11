package com.hamzazengin.shinobi.abilities.utility;

import com.hamzazengin.shinobi.abilities.Ability;
import com.hamzazengin.shinobi.capabilities.INinjaData;
import com.hamzazengin.shinobi.capabilities.NinjaRank;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;

/**
 * Channeled utility technique allowing a shinobi to focus and rapidly replenish chakra,
 * with meditation XP gain while crouching on the ground.
 */
public class ChakraChargeAbility extends Ability implements Ability.Channeled {

    @Override
    public ActivationType activationType() {
        return ActivationType.CHANNELED;
    }

    @Override
    public NinjaRank getDefaultRequiredRank() {
        return NinjaRank.ACADEMY_STUDENT;
    }

    @Override
    public boolean isUtilityAbility() {
        return true;
    }

    @Override
    public boolean handleCost(Player player, INinjaData ninjaData, int chargeAmount) {
        return true;
    }

    @Override
    public int getMinChannelTicks() {
        return 20;
    }

    @Override
    public boolean canActivateBelowMinCharge() {
        return false;
    }

    @Override
    public void performServer(Player player, INinjaData ninjaData, int ticksActive) {
        // Channeling effect is applied continuously in handleChannelling.
    }

    @Override
    public void handleChannelling(Player player, INinjaData ninjaData, int ticksChanneled) {
        if (player == null || ninjaData == null || player.level().isClientSide()) {
            return;
        }

        boolean wasBelowMax = ninjaData.getChakra() < ninjaData.getMaxChakra();
        float tierMultiplier = switch (Ability.getMasteryTier(ninjaData.getAbilityMastery(this))) {
            case 2 -> 1.10F;
            case 3 -> 1.20F;
            case 4 -> 1.35F;
            case 5 -> 1.50F;
            default -> 1.00F;
        };

        float baseRate = (player.isSprinting() || !player.onGround()) ? 0.2F : 1.0F;
        ninjaData.addChakra(baseRate * tierMultiplier);

        if (player.onGround() && player.isCrouching()) {
            ninjaData.addChakraExp(0.10F);
            if (ticksChanneled % 10 == 0 && player.level() instanceof ServerLevel serverLevel) {
                serverLevel.sendParticles(ParticleTypes.ENCHANT,
                        player.getX(), player.getY() + 1.0D, player.getZ(),
                        8, 0.45D, 0.55D, 0.45D, 0.05D,
                        net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket.RandomizationType.DEFAULT);
            }
        }

        if (wasBelowMax && ticksChanneled > 0 && ticksChanneled % 60 == 0) {
            Identifier id = getRegistryName();
            if (id != null) {
                ninjaData.addMastery(id, 1);
            }
        }
    }
}
