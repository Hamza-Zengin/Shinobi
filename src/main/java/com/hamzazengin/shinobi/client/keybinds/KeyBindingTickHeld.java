package com.hamzazengin.shinobi.client.keybinds;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.neoforged.neoforge.client.settings.IKeyConflictContext;

import javax.annotation.Nullable;
import java.util.function.Consumer;

/**
 * Extended {@link KeyMapping} that distinguishes short clicks ({@link KeyState#CLICK})
 * from sustained holds ({@link KeyState#HELD}, exceeding 20 ticks) and tracks held tick duration.
 */
public class KeyBindingTickHeld extends KeyMapping {

    private static final int HOLD_THRESHOLD_TICKS = 20;

    public enum KeyState {
        CLICK,
        HELD,
        NOT_PRESSED
    }

    @Nullable
    private Consumer<Boolean> clickConsumer;
    private int heldTicks;
    private int lastReleaseDuration;
    private boolean pendingClick;
    private boolean wasHeldBeforeRelease;
    private boolean lastDownState;

    public KeyBindingTickHeld(String description, int keyCode, KeyMapping.Category category) {
        super(description, keyCode, category);
    }

    public KeyBindingTickHeld(String description, IKeyConflictContext keyConflictContext,
                              InputConstants.Key keyCode, KeyMapping.Category category) {
        super(description, keyConflictContext, keyCode, category);
    }

    public void registerClickConsumer(@Nullable Consumer<Boolean> consumer) {
        this.clickConsumer = consumer;
    }

    public void update() {
        if (this.isDown()) {
            this.heldTicks++;
        } else if (this.heldTicks > 0) {
            this.lastReleaseDuration = this.heldTicks;
            this.wasHeldBeforeRelease = this.heldTicks > HOLD_THRESHOLD_TICKS;
            this.pendingClick = true;
            this.heldTicks = 0;
        }
    }

    public KeyState consumeClickState() {
        if (!this.pendingClick) {
            return KeyState.NOT_PRESSED;
        }
        this.pendingClick = false;
        KeyState state = this.wasHeldBeforeRelease ? KeyState.HELD : KeyState.CLICK;
        this.wasHeldBeforeRelease = false;
        return state;
    }

    public int consumeReleaseDuration() {
        int duration = this.lastReleaseDuration;
        this.lastReleaseDuration = 0;
        return duration;
    }

    public int currentHeldValue() {
        return this.heldTicks;
    }

    public boolean isCurrentlyHeld() {
        return this.heldTicks > HOLD_THRESHOLD_TICKS;
    }

    @Override
    public void setDown(boolean valueIn) {
        super.setDown(valueIn);
        if (valueIn != this.lastDownState) {
            this.lastDownState = valueIn;
            if (!valueIn && this.heldTicks > 0) {
                this.lastReleaseDuration = this.heldTicks;
                this.wasHeldBeforeRelease = this.heldTicks > HOLD_THRESHOLD_TICKS;
                this.pendingClick = true;
                this.heldTicks = 0;
            }
            if (this.clickConsumer != null) {
                this.clickConsumer.accept(valueIn);
            }
        }
    }
}
