package com.bluephantom.slowbuilding.config;

import com.bluephantom.slowbuilding.SlowPlaceBlocks;
import net.minecraft.world.item.BlockItem;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class BlockHoldTicks {

    public static final int MIN_TICKS = 1;
    public static final int MAX_TICKS = 100;

    private BlockHoldTicks() {}

    public static boolean isValidEntry(Object value) {
        if (!(value instanceof String entry)) {
            return false;
        }
        return parseEntry(entry) != null;
    }

    public static Map<String, Integer> parse(List<? extends String> entries) {
        Map<String, Integer> map = new LinkedHashMap<>();
        for (String entry : entries) {
            ParsedEntry parsed = parseEntry(entry);
            if (parsed != null) {
                map.put(parsed.blockId(), parsed.holdTicks());
            }
        }
        return Map.copyOf(map);
    }

    public static Integer getHoldTicks(BlockItem blockItem, Map<String, Integer> blockHoldTicks) {
        return blockHoldTicks.get(SlowPlaceBlocks.getBlockId(blockItem.getBlock()));
    }

    private static ParsedEntry parseEntry(String entry) {
        String[] parts = entry.split("=", 2);
        if (parts.length != 2) {
            return null;
        }

        String blockId = parts[0].trim();
        if (blockId.isEmpty()) {
            return null;
        }

        try {
            int holdTicks = Integer.parseInt(parts[1].trim());
            if (holdTicks < MIN_TICKS || holdTicks > MAX_TICKS) {
                return null;
            }
            return new ParsedEntry(blockId, holdTicks);
        } catch (NumberFormatException ignored) {
            return null;
        }
    }

    private record ParsedEntry(String blockId, int holdTicks) {}
}
