package com.hamzazengin.shinobi.clans;

import net.minecraft.network.chat.Component;

/**
 * Concrete {@link Clan} descriptor carrying display name and description text components.
 */
public class Clans extends Clan {

    public Clans(Component name, Component description) {
        super(name, description);
    }
}
