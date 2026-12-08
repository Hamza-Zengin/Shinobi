package com.hamzazengin.shinobi.trackers;

import io.netty.handler.codec.DecoderException;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Native StreamCodec and cloner for {@code Map<Identifier, Integer>},
 * used to synchronize jutsu mastery data safely to the owning client.
 */
public class IdentifierIntMapSyncTracker {

    public static final int MAX_ENTRIES = 2048;

    public static final IdentifierIntMapSyncTracker INSTANCE = new IdentifierIntMapSyncTracker();

    public static final StreamCodec<FriendlyByteBuf, Map<Identifier, Integer>> STREAM_CODEC =
            StreamCodec.of(
                    (buf, map) -> INSTANCE.encode(map, buf),
                    INSTANCE::decode
            );

    public void encode(Map<Identifier, Integer> objectToSend, FriendlyByteBuf outBuffer) {
        if (objectToSend == null) {
            outBuffer.writeInt(-1);
            return;
        }
        List<Map.Entry<Identifier, Integer>> validEntries = new ArrayList<>(Math.min(objectToSend.size(), MAX_ENTRIES));
        for (Map.Entry<Identifier, Integer> entry : objectToSend.entrySet()) {
            if (entry == null) {
                continue;
            }
            Identifier key = entry.getKey();
            if (key == null) {
                continue;
            }
            Integer val = entry.getValue();
            validEntries.add(Map.entry(key, val != null ? val : 0));
            if (validEntries.size() >= MAX_ENTRIES) {
                break;
            }
        }
        outBuffer.writeInt(validEntries.size());
        for (Map.Entry<Identifier, Integer> entry : validEntries) {
            outBuffer.writeIdentifier(entry.getKey());
            outBuffer.writeInt(entry.getValue());
        }
    }

    public Map<Identifier, Integer> decode(FriendlyByteBuf inBuffer) {
        int size = inBuffer.readInt();
        if (size == -1 || size == 0) {
            return new HashMap<>();
        }
        if (size < -1 || size > MAX_ENTRIES) {
            throw new DecoderException("Invalid IdentifierIntMap size: " + size);
        }
        Map<Identifier, Integer> map = new HashMap<>(size);
        for (int i = 0; i < size; i++) {
            Identifier key = inBuffer.readIdentifier();
            int val = inBuffer.readInt();
            map.put(key, val);
        }
        return map;
    }

    public Map<Identifier, Integer> clone(Map<Identifier, Integer> data) {
        return data != null ? new HashMap<>(data) : new HashMap<>();
    }
}
