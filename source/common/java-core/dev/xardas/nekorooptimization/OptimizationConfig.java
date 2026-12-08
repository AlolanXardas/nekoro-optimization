package dev.xardas.nekorooptimization;

import java.nio.file.Path;
import java.util.List;

import com.google.gson.JsonObject;

/** Settings from config/Nekoro/Optimization/options.json. Each load builds a new snapshot; code reads {@link #get()}. */
public final class OptimizationConfig {
    private static final String DEFAULTS = """
            {
              // Mobs far from every player stop moving and thinking until a player comes closer.
              // Tamed, leashed, riding, hurt or dying mobs always keep going, and so do the mobs listed in always_tick.
              "far_mobs": {
                "enabled": true,
                "horizontal_distance": 48,
                "vertical_distance": 32,
                // Entity ids, or "modid:*" for every entity of a mod.
                // Zombies, skeletons, creepers and endermen are here so mob farms keep working.
                "always_tick": [
                  "minecraft:ender_dragon", "minecraft:wither", "minecraft:elder_guardian", "minecraft:warden",
                  "minecraft:phantom", "minecraft:ghast", "minecraft:zombie", "minecraft:zombie_villager",
                  "minecraft:skeleton", "minecraft:creeper", "minecraft:enderman", "minecolonies:*"
                ],
                // Chunks kept loaded with /forceload count as near a player.
                "tick_in_force_loaded_chunks": true
              },

              // Monsters and animals only spawn this close to a player (the game normally tries up to 128 blocks).
              "near_spawning": {
                "enabled": true,
                "horizontal_distance": 64,
                "vertical_distance": 32
              },

              // Water and lava far from every player flow more slowly.
              "far_fluids": {
                "enabled": true,
                "horizontal_distance": 48,
                "vertical_distance": 32,
                // Chance (0 to 1) that a far fluid waits instead of flowing.
                "delay_chance": 0.5
              },

              // Dropped items join stacks of the same item from far away (vanilla: half a block), so mining does
              // not litter the ground (instead of mods like Get It Together). Lower the distances if item sorters
              // or farms with items in water streams get mixed up.
              "merge_items": {
                "enabled": true,
                "horizontal_distance": 16.0,
                "vertical_distance": 16.0,
                // the joined stack moves to where the newer item fell, so the drops follow the player
                "move_to_newest": true
              },

              // Mobs that picked up an item can still despawn; they drop the item when they do.
              "despawn_with_items": true,

              // Leaves of a cut tree fall within a second instead of minutes. Dynamic Trees leaves are left to that mod.
              "fast_leaf_decay": true,

              // Furnaces remember the last recipe instead of searching every time.
              "furnace_recipe_cache": true,

              // A tag with a missing entry still loads without that entry (normally the whole tag is lost).
              "skip_missing_tag_entries": true,

              // Higher network limits, for big packs. They work best when the server and the players have the mod.
              "network": {
                "max_nbt_mb": 64,
                "max_packet_mb": 64,
                "max_chunk_packet_mb": 16,
                "keep_alive_timeout_seconds": 30,
                "login_timeout_seconds": 120,
                // Commands and items with text NBT nested deeper than this are refused instead of crashing the server.
                "max_text_nbt_depth": 512
              },

              // Only for the player's own game.
              "client": {
                // Skips drawing the underside of the lowest block layer (only visible from the void).
                "cull_world_bottom": true,
                // Frees graphics memory left behind by screens and effects that other mods forget to clean up.
                "free_lost_render_targets": true,
                // A mod that checks a key binding with no key counts it as not pressed instead of crashing the game.
                "safe_key_checks": true
              },

              // For finding what freezes the game: when the server or the game window stops working for this many
              // seconds (also while the world is saving), a list of what every part of the game is doing is written
              // to logs/nekoro-hang-<time>.txt, a few times while it lasts. Costs nothing while it is off.
              "hang_watch": {
                "enabled": false,
                "seconds": 10,
                "dumps": 3
              },

              // Log lines to hide from the console and latest.log.
              "log_filter": {
                // A line is hidden when it contains one of these texts.
                "phrases": [],
                // A line is hidden when it matches one of these regular expressions.
                "regex": [],
                // For finding the mod behind a log line: the first line containing one of these texts is followed by
                // the list of code calls that led to it.
                "trace": []
              }
            }
            """;

    private static volatile OptimizationConfig current = new OptimizationConfig(new JsonObject());

    public final boolean farMobs;
    public final int farMobsHorizontal;
    public final int farMobsVertical;
    public final List<String> alwaysTick;
    public final boolean tickInForcedChunks;
    public final boolean nearSpawning;
    public final int spawnHorizontal;
    public final int spawnVertical;
    public final boolean farFluids;
    public final int fluidHorizontal;
    public final int fluidVertical;
    public final double fluidDelayChance;
    public final boolean despawnWithItems;
    public final boolean mergeItems;
    public final double mergeHorizontal;
    public final double mergeVertical;
    public final boolean mergeMoveToNewest;
    public final boolean fastLeafDecay;
    public final boolean furnaceRecipeCache;
    public final boolean skipMissingTagEntries;
    public final long maxNbtBytes;
    public final int maxPacketBytes;
    public final int maxChunkPacketBytes;
    public final long keepAliveTimeoutMs;
    public final int loginTimeoutTicks;
    public final int maxTextNbtDepth;
    public final boolean cullWorldBottom;
    public final boolean freeLostRenderTargets;
    public final boolean safeKeyChecks;
    public final boolean hangWatch;
    public final int hangSeconds;
    public final int hangDumps;
    public final List<String> logPhrases;
    public final List<String> logRegex;
    public final List<String> logTrace;

    private OptimizationConfig(JsonObject root) {
        JsonObject mobs = JsonFile.obj(root, "far_mobs");
        farMobs = JsonFile.bool(mobs, "enabled", true);
        farMobsHorizontal = JsonFile.integer(mobs, "horizontal_distance", 48);
        farMobsVertical = JsonFile.integer(mobs, "vertical_distance", 32);
        alwaysTick = mobs.has("always_tick") ? JsonFile.strings(mobs, "always_tick") : List.of(
                "minecraft:ender_dragon", "minecraft:wither", "minecraft:elder_guardian", "minecraft:warden",
                "minecraft:phantom", "minecraft:ghast", "minecraft:zombie", "minecraft:zombie_villager",
                "minecraft:skeleton", "minecraft:creeper", "minecraft:enderman", "minecolonies:*");
        tickInForcedChunks = JsonFile.bool(mobs, "tick_in_force_loaded_chunks", true);

        JsonObject spawning = JsonFile.obj(root, "near_spawning");
        nearSpawning = JsonFile.bool(spawning, "enabled", true);
        spawnHorizontal = JsonFile.integer(spawning, "horizontal_distance", 64);
        spawnVertical = JsonFile.integer(spawning, "vertical_distance", 32);

        JsonObject fluids = JsonFile.obj(root, "far_fluids");
        farFluids = JsonFile.bool(fluids, "enabled", true);
        fluidHorizontal = JsonFile.integer(fluids, "horizontal_distance", 48);
        fluidVertical = JsonFile.integer(fluids, "vertical_distance", 32);
        fluidDelayChance = JsonFile.number(fluids, "delay_chance", 0.5);

        despawnWithItems = JsonFile.bool(root, "despawn_with_items", true);
        JsonObject merge = JsonFile.obj(root, "merge_items");
        mergeItems = JsonFile.bool(merge, "enabled", true);
        mergeHorizontal = Math.max(0, Math.min(32, JsonFile.number(merge, "horizontal_distance", 16.0)));
        mergeVertical = Math.max(0, Math.min(32, JsonFile.number(merge, "vertical_distance", 16.0)));
        mergeMoveToNewest = JsonFile.bool(merge, "move_to_newest", true);
        fastLeafDecay = JsonFile.bool(root, "fast_leaf_decay", true);
        furnaceRecipeCache = JsonFile.bool(root, "furnace_recipe_cache", true);
        skipMissingTagEntries = JsonFile.bool(root, "skip_missing_tag_entries", true);

        JsonObject network = JsonFile.obj(root, "network");
        maxNbtBytes = Math.max(2, JsonFile.integer(network, "max_nbt_mb", 64)) * 1024L * 1024L;
        maxPacketBytes = Math.max(8, Math.min(1024, JsonFile.integer(network, "max_packet_mb", 64))) * 1024 * 1024;
        maxChunkPacketBytes = Math.max(2, Math.min(1024, JsonFile.integer(network, "max_chunk_packet_mb", 16))) * 1024 * 1024;
        keepAliveTimeoutMs = Math.max(15, JsonFile.integer(network, "keep_alive_timeout_seconds", 30)) * 1000L;
        loginTimeoutTicks = Math.max(30, JsonFile.integer(network, "login_timeout_seconds", 120)) * 20;
        maxTextNbtDepth = Math.max(16, JsonFile.integer(network, "max_text_nbt_depth", 512));

        JsonObject client = JsonFile.obj(root, "client");
        cullWorldBottom = JsonFile.bool(client, "cull_world_bottom", true);
        freeLostRenderTargets = JsonFile.bool(client, "free_lost_render_targets", true);
        safeKeyChecks = JsonFile.bool(client, "safe_key_checks", true);

        JsonObject hang = JsonFile.obj(root, "hang_watch");
        hangWatch = JsonFile.bool(hang, "enabled", false);
        hangSeconds = Math.max(3, JsonFile.integer(hang, "seconds", 10));
        hangDumps = Math.max(1, Math.min(10, JsonFile.integer(hang, "dumps", 3)));

        JsonObject log = JsonFile.obj(root, "log_filter");
        logPhrases = JsonFile.strings(log, "phrases");
        logRegex = JsonFile.strings(log, "regex");
        logTrace = JsonFile.strings(log, "trace");
    }

    public static OptimizationConfig get() {
        return current;
    }

    public static void load() {
        Path file = Platform.INSTANCE.configDir().resolve("Nekoro").resolve("Optimization").resolve("options.json");
        current = new OptimizationConfig(JsonFile.read(file, DEFAULTS));
        FarTicking.clearCache();
    }
}
