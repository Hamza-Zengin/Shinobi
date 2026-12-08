package com.hamzazengin.shinobi.trackers;

import com.hamzazengin.shinobi.capabilities.toggleabilitydata.ToggleAbilityData;
import io.netty.handler.codec.DecoderException;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

/**
 * Bounds-checked native NeoForge StreamCodec and deep cloner for {@link ToggleAbilityData}.
 */
public class ToggleAbilityDataSyncTracker {

    public static final int MAX_ELEMENTS = 256;

    public static final ToggleAbilityDataSyncTracker INSTANCE = new ToggleAbilityDataSyncTracker();

    public static final StreamCodec<FriendlyByteBuf, ToggleAbilityData> STREAM_CODEC =
            StreamCodec.of(
                    (buf, data) -> INSTANCE.encode(data, buf),
                    INSTANCE::decode
            );

    public void encode(ToggleAbilityData objectToSend, FriendlyByteBuf outBuffer) {
        if (objectToSend == null || objectToSend.getAbilitiesHashSet() == null) {
            outBuffer.writeInt(0);
            return;
        }
        HashSet<Identifier> rawSet = objectToSend.getAbilitiesHashSet();
        List<Identifier> validIds = new ArrayList<>(Math.min(rawSet.size(), MAX_ELEMENTS));
        for (Identifier id : rawSet) {
            if (id == null) {
                continue;
            }
            validIds.add(id);
            if (validIds.size() >= MAX_ELEMENTS) {
                break;
            }
        }
        outBuffer.writeInt(validIds.size());
        for (Identifier id : validIds) {
            outBuffer.writeIdentifier(id);
        }
    }

    public ToggleAbilityData decode(FriendlyByteBuf inBuffer) {
        int size = inBuffer.readInt();
        if (size < 0 || size > MAX_ELEMENTS) {
            throw new DecoderException("Invalid ToggleAbilityData element count: " + size);
        }
        ToggleAbilityData decoded = new ToggleAbilityData(size);
        for (int i = 0; i < size; i++) {
            Identifier id = inBuffer.readIdentifier();
            decoded.addAbility(id);
        }
        return decoded;
    }

    public ToggleAbilityData clone(ToggleAbilityData data) {
        ToggleAbilityData copy = new ToggleAbilityData();
        if (data != null && data.getAbilitiesHashSet() != null) {
            for (Identifier id : data.getAbilitiesHashSet()) {
                if (id != null) {
                    copy.addAbility(id);
                }
            }
        }
        return copy;
    }
}
