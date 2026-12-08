package com.hamzazengin.shinobi.capabilities;

import net.minecraft.world.entity.player.Player;

import java.util.function.Consumer;

/**
 * Deferred one-shot player action executed once its server tick countdown expires.
 */
public class DelayedPlayerTickEvent {

    public Consumer<Player> consumer;
    public int ticks;

    public DelayedPlayerTickEvent(Consumer<Player> consumer, int ticks) {
        this.consumer = consumer;
        this.ticks = ticks;
    }

    public void tick() {
        this.ticks--;
    }

    public boolean shouldRun() {
        return this.ticks <= 0;
    }

    public void run(Player player) {
        if (this.consumer != null) {
            this.consumer.accept(player);
        }
    }
}
