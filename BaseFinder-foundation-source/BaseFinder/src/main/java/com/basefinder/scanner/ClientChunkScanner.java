package com.basefinder.scanner;

import com.basefinder.config.BaseFinderConfig;
import com.basefinder.config.ConfigManager;
import com.basefinder.controls.MasterToggle;
import com.basefinder.database.Discovery;
import com.basefinder.database.DiscoveryManager;
import com.basefinder.notifications.DiscoveryNotifier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.world.chunk.ChunkStatus;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientChunkEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.registry.Registries;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.chunk.WorldChunk;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Queue;
import java.util.Set;

/**
 * Incremental scanner for chunks already delivered to this client.
 *
 * It never requests chunks, reads server files, or accesses chunks outside the client world.
 * Work is split into vertical slices to avoid scanning an entire chunk in one client tick.
 */
public final class ClientChunkScanner {
    private static final int SECTIONS_PER_TICK = 2;
    private static final int SECTION_HEIGHT = 16;
    private static final int MAX_PENDING_CHUNKS = 512;

    private static final Queue<ScanTask> PENDING = new ArrayDeque<>();
    private static final Set<String> QUEUED_KEYS = new HashSet<>();

    private ClientChunkScanner() {}

    public static void register() {
        ClientChunkEvents.CHUNK_LOAD.register(ClientChunkScanner::onChunkLoad);
        ClientChunkEvents.CHUNK_UNLOAD.register(ClientChunkScanner::onChunkUnload);
        ClientTickEvents.END_CLIENT_TICK.register(client -> tick());
    }

    private static void onChunkLoad(ClientWorld world, WorldChunk chunk) {
        BaseFinderConfig config = ConfigManager.get();
        if (!MasterToggle.isActive() || !anyScannerEnabled(config)) return;

        String key = key(world, chunk);
        if (QUEUED_KEYS.contains(key) || PENDING.size() >= MAX_PENDING_CHUNKS) return;

        PENDING.add(new ScanTask(world, chunk, key));
        QUEUED_KEYS.add(key);
    }

    private static void onChunkUnload(ClientWorld world, WorldChunk chunk) {
        String key = key(world, chunk);
        Iterator<ScanTask> iterator = PENDING.iterator();
        while (iterator.hasNext()) {
            ScanTask task = iterator.next();
            if (task.key.equals(key)) iterator.remove();
        }
        QUEUED_KEYS.remove(key);
    }

    private static void tick() {
        if (!MasterToggle.isActive()) {
            clearQueue();
            return;
        }

        BaseFinderConfig config = ConfigManager.get();
        if (!anyScannerEnabled(config)) {
            clearQueue();
            return;
        }

        int budget = SECTIONS_PER_TICK;
        while (budget-- > 0 && !PENDING.isEmpty()) {
            ScanTask task = PENDING.peek();
            if (task == null) return;
            if (MinecraftClient.getInstance().world != task.world) {
                PENDING.remove();
                QUEUED_KEYS.remove(task.key);
                continue;
            }

            if (task.nextY >= task.maxY) {
                PENDING.remove();
                QUEUED_KEYS.remove(task.key);
                task.finish();
                continue;
            }

            task.scanSlice(task.nextY, Math.min(task.nextY + SECTION_HEIGHT, task.maxY));
            task.nextY += SECTION_HEIGHT;

            if (task.nextY >= task.maxY) {
                PENDING.remove();
                QUEUED_KEYS.remove(task.key);
                task.finish();
            }
        }
    }

    private static boolean anyScannerEnabled(BaseFinderConfig config) {
        return (config.terrainScanner && config.suspicionScoring) || config.structureDetector || config.portalTracker;
    }

    /** Queues only chunks already present in the client cache; false prevents chunk requests/generation. */
    public static void refreshLoadedChunks() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.world == null || !MasterToggle.isActive()) return;
        BaseFinderConfig config = ConfigManager.get();
        if (!anyScannerEnabled(config)) return;
        int centerX = mc.player == null ? 0 : mc.player.getChunkPos().x;
        int centerZ = mc.player == null ? 0 : mc.player.getChunkPos().z;
        int radius = Math.max(2, Math.min(8, mc.options.getClampedViewDistance()));
        for (int z = centerZ - radius; z <= centerZ + radius; z++) {
            for (int x = centerX - radius; x <= centerX + radius; x++) {
                if (PENDING.size() >= MAX_PENDING_CHUNKS) return;
                WorldChunk chunk = mc.world.getChunkManager().getChunk(x, z, ChunkStatus.FULL, false);
                if (chunk != null) onChunkLoad(mc.world, chunk);
            }
        }
    }

    private static void clearQueue() {
        PENDING.clear();
        QUEUED_KEYS.clear();
    }

    private static String key(ClientWorld world, WorldChunk chunk) {
        return world.getRegistryKey().getValue() + ":" + chunk.getPos().x + "," + chunk.getPos().z;
    }

    private static final class ScanTask {
        private final ClientWorld world;
        private final WorldChunk chunk;
        private final String key;
        private final int minY;
        private final int maxY;
        private int nextY;

        private int cropCount, cropX, cropY, cropZ;
        private int lightCount, lightX, lightY, lightZ;
        private int pathCount, pathX, pathY, pathZ;
        private int portalCount, portalX, portalY, portalZ;
        private int utilityCount, utilityX, utilityY, utilityZ;
        private int structureCount;
        private final Set<String> structureMaterialTypes = new HashSet<>();

        private ScanTask(ClientWorld world, WorldChunk chunk, String key) {
            this.world = world;
            this.chunk = chunk;
            this.key = key;
            this.minY = world.getBottomY();
            this.maxY = world.getBottomY() + world.getHeight();
            this.nextY = minY;
        }

        private void scanSlice(int fromY, int toY) {
            int baseX = chunk.getPos().x << 4;
            int baseZ = chunk.getPos().z << 4;
            BlockPos.Mutable pos = new BlockPos.Mutable();
            BlockPos.Mutable above = new BlockPos.Mutable();

            for (int y = fromY; y < toY; y++) {
                for (int z = 0; z < 16; z++) {
                    for (int x = 0; x < 16; x++) {
                        int worldX = baseX + x;
                        int worldZ = baseZ + z;
                        pos.set(worldX, y, worldZ);
                        BlockState state = chunk.getBlockState(pos);
                        Block block = state.getBlock();

                        if (block == Blocks.FARMLAND && y + 1 < maxY) {
                            above.set(worldX, y + 1, worldZ);
                            if (isCrop(chunk.getBlockState(above).getBlock())) {
                                cropCount++;
                                cropX += worldX;
                                cropY += y;
                                cropZ += worldZ;
                            }
                        }

                        if (state.getLuminance() >= 10 && !isNaturalLight(block)) {
                            lightCount++;
                            lightX += worldX;
                            lightY += y;
                            lightZ += worldZ;
                        }

                        if (block == Blocks.DIRT_PATH) {
                            pathCount++;
                            pathX += worldX;
                            pathY += y;
                            pathZ += worldZ;
                        }

                        if (block == Blocks.NETHER_PORTAL) {
                            portalCount++;
                            portalX += worldX;
                            portalY += y;
                            portalZ += worldZ;
                        }

                        if (isUtilityBlock(block)) {
                            utilityCount++;
                            utilityX += worldX;
                            utilityY += y;
                            utilityZ += worldZ;
                        }

                        if (isPlayerBuildMaterial(block)) {
                            structureCount++;
                            structureMaterialTypes.add(Registries.BLOCK.getId(block).getPath());
                        }
                    }
                }
            }
        }

        private void finish() {
            if (!MasterToggle.isActive()) return;
            BaseFinderConfig config = ConfigManager.get();
            String dimension = world.getRegistryKey().getValue().toString();

            if (config.terrainScanner && config.suspicionScoring && cropCount >= 8) {
                record(SuspicionEngine.Observation.CROP_FARM, cropX, cropY, cropZ, cropCount);
            }
            if (config.terrainScanner && config.suspicionScoring && lightCount >= 12) {
                record(SuspicionEngine.Observation.ARTIFICIAL_LIGHTING, lightX, lightY, lightZ, lightCount);
            }
            if (config.terrainScanner && config.suspicionScoring && pathCount >= 12) {
                record(SuspicionEngine.Observation.PLAYER_PATH, pathX, pathY, pathZ, pathCount);
            }
            if (config.portalTracker && portalCount >= 1) {
                record(SuspicionEngine.Observation.PORTAL_INFRASTRUCTURE, portalX, portalY, portalZ, portalCount);
            }
            if (config.structureDetector && utilityCount >= 3) {
                record(SuspicionEngine.Observation.UNUSUAL_ARRANGEMENT, utilityX, utilityY, utilityZ, utilityCount);
            }
            if (config.structureDetector && structureCount >= 100 && utilityCount >= 2 && structureMaterialTypes.size() >= 3) {
                record(SuspicionEngine.Observation.MULTIPLE_BUILDINGS, utilityX, utilityY, utilityZ, utilityCount);
            }
        }

        private void record(SuspicionEngine.Observation observation, int sumX, int sumY, int sumZ, int count) {
            int x = Math.floorDiv(sumX, count);
            int y = Math.floorDiv(sumY, count);
            int z = Math.floorDiv(sumZ, count);
            Discovery discovery = DiscoveryManager.addObservation(
                    x, y, z, world.getRegistryKey().getValue().toString(), observation);
            DiscoveryNotifier.evaluate(discovery);
            if (observation == SuspicionEngine.Observation.PORTAL_INFRASTRUCTURE) PortalTracker.observe(discovery);
        }
    }

    private static boolean isCrop(Block block) {
        return block == Blocks.WHEAT || block == Blocks.CARROTS || block == Blocks.POTATOES
                || block == Blocks.BEETROOTS || block == Blocks.MELON_STEM
                || block == Blocks.PUMPKIN_STEM || block == Blocks.NETHER_WART
                || block == Blocks.SWEET_BERRY_BUSH;
    }

    private static boolean isNaturalLight(Block block) {
        return block == Blocks.LAVA || block == Blocks.FIRE || block == Blocks.SOUL_FIRE
                || block == Blocks.MAGMA_BLOCK;
    }

    private static boolean isUtilityBlock(Block block) {
        return block == Blocks.CHEST || block == Blocks.TRAPPED_CHEST || block == Blocks.ENDER_CHEST
                || block == Blocks.BARREL || block == Blocks.CRAFTING_TABLE || block == Blocks.FURNACE
                || block == Blocks.BLAST_FURNACE || block == Blocks.SMOKER || block == Blocks.ANVIL
                || block == Blocks.BREWING_STAND || block == Blocks.ENCHANTING_TABLE
                || block == Blocks.SHULKER_BOX || block == Blocks.WHITE_BED
                || Registries.BLOCK.getId(block).getPath().endsWith("_shulker_box")
                || Registries.BLOCK.getId(block).getPath().endsWith("_bed");
    }

    private static boolean isPlayerBuildMaterial(Block block) {
        String path = Registries.BLOCK.getId(block).getPath();
        return path.endsWith("_planks") || path.endsWith("_log") || path.endsWith("_wood")
                || path.endsWith("_bricks") || path.endsWith("_glass")
                || path.endsWith("_concrete") || path.endsWith("_terracotta")
                || path.endsWith("_wool") || path.contains("stone_bricks")
                || path.equals("bricks") || path.equals("cobblestone")
                || path.equals("polished_deepslate") || path.equals("quartz_block");
    }
}
