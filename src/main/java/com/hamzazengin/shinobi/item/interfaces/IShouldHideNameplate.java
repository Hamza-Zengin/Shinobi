package com.hamzazengin.shinobi.item.interfaces;

import net.minecraft.world.entity.Entity;

/**
 * Contract for head equipment items that can hide the wearer's overhead nameplate.
 */
public interface IShouldHideNameplate {

    boolean shouldHideNameplate(Entity entity);
}
