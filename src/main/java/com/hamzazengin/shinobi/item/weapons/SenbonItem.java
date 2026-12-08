package com.hamzazengin.shinobi.item.weapons;

import com.hamzazengin.shinobi.entity.projectile.SenbonEntity;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.level.Level;

/**
 * Light-melee, rapid throwing senbon needle weapon item.
 */
public class SenbonItem extends Item {

    private static final float THROW_VELOCITY = 3.0F;
    private static final float THROW_INACCURACY = 1.0F;
    private static final double BASE_PROJECTILE_DAMAGE = 0.5D;

    public SenbonItem(Properties properties) {
        super(properties.attributes(createAttributes()));
    }

    private static ItemAttributeModifiers createAttributes() {
        return ItemAttributeModifiers.builder()
                .add(
                        Attributes.ATTACK_DAMAGE,
                        new AttributeModifier(BASE_ATTACK_DAMAGE_ID, 1.0D, AttributeModifier.Operation.ADD_VALUE),
                        EquipmentSlotGroup.MAINHAND
                )
                .add(
                        Attributes.ATTACK_SPEED,
                        new AttributeModifier(BASE_ATTACK_SPEED_ID, -1.8D, AttributeModifier.Operation.ADD_VALUE),
                        EquipmentSlotGroup.MAINHAND
                )
                .build();
    }

    @Override
    public InteractionResult use(Level worldIn, Player playerIn, InteractionHand handIn) {
        ItemStack stack = playerIn.getItemInHand(handIn);
        worldIn.playSound(
                null,
                playerIn.getX(),
                playerIn.getY(),
                playerIn.getZ(),
                SoundEvents.ARROW_SHOOT,
                SoundSource.PLAYERS,
                1.0F,
                1.0F / (worldIn.getRandom().nextFloat() * 0.4F + 1.2F) + 0.5F
        );

        if (!worldIn.isClientSide()) {
            AbstractArrow projectile = this.createShootingEntity(worldIn, playerIn);
            projectile.shootFromRotation(
                    playerIn,
                    playerIn.getXRot(),
                    playerIn.getYRot(),
                    0.0F,
                    THROW_VELOCITY,
                    THROW_INACCURACY
            );
            projectile.setBaseDamage(BASE_PROJECTILE_DAMAGE);
            projectile.pickup = playerIn.getAbilities().instabuild
                    ? AbstractArrow.Pickup.CREATIVE_ONLY
                    : AbstractArrow.Pickup.ALLOWED;
            worldIn.addFreshEntity(projectile);
        }

        playerIn.awardStat(Stats.ITEM_USED.get(this));
        if (!playerIn.getAbilities().instabuild) {
            stack.shrink(1);
        }

        return InteractionResult.SUCCESS;
    }

    public AbstractArrow createShootingEntity(Level worldIn, Player playerIn) {
        return new SenbonEntity(worldIn, playerIn);
    }
}
