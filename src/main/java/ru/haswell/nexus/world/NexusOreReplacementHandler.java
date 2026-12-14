package ru.haswell.nexus.world;

import cpw.mods.fml.common.FMLLog;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import net.minecraft.command.ICommandSender;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.world.WorldServer;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.gen.ChunkProviderServer;
import net.minecraftforge.event.terraingen.PopulateChunkEvent;
import net.minecraftforge.event.world.ChunkEvent;
import ru.haswell.nexus.config.NexusConfig;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;

/** Handles new-chunk output, opt-in chunk-load conversion, and queued admin migrations. */
public final class NexusOreReplacementHandler {
    private static final int CHUNKS_PER_TICK = 2;

    private final Queue<Chunk> pendingChunks = new ArrayDeque<Chunk>();
    private MigrationJob migrationJob;

    public boolean queueLoadedChunks(WorldServer world, ICommandSender sender) {
        if (migrationJob != null) {
            sender.addChatMessage(new ChatComponentTranslation("commands.haswellnexus.alreadyRunning"));
            return false;
        }

        if (!(world.getChunkProvider() instanceof ChunkProviderServer)) {
            sender.addChatMessage(new ChatComponentTranslation("commands.haswellnexus.queueFailed"));
            return false;
        }

        ChunkProviderServer provider = (ChunkProviderServer) world.getChunkProvider();
        List<?> loaded = provider.loadedChunks;
        List<Chunk> snapshot = new ArrayList<Chunk>();
        for (Object value : new ArrayList<Object>(loaded)) {
            if (value instanceof Chunk) {
                snapshot.add((Chunk) value);
            }
        }

        if (snapshot.isEmpty()) {
            FMLLog.info("[Haswell Nexus] Ore replacement request ignored: dimension=%d, loadedChunks=0.",
                    world.provider.dimensionId);
            sender.addChatMessage(new ChatComponentTranslation("commands.haswellnexus.noChunks"));
            return false;
        }

        pendingChunks.clear();
        pendingChunks.addAll(snapshot);
        int dimensionId = world.provider.dimensionId;
        migrationJob = new MigrationJob(sender, snapshot.size(), dimensionId);
        FMLLog.info("[Haswell Nexus] RetroGen queued: dimension=%d, loadedChunks=%d, rate=%d chunks/tick.",
                dimensionId, snapshot.size(), CHUNKS_PER_TICK);
        sender.addChatMessage(new ChatComponentTranslation(
                "commands.haswellnexus.queued", snapshot.size(), CHUNKS_PER_TICK
        ));
        return true;
    }

    @SubscribeEvent
    public void onChunkLoad(ChunkEvent.Load event) {
        if (!event.world.isRemote && NexusConfig.isAutoReplaceOnChunkLoad()) {
            NexusOreReplacer.replaceInChunk(event.world, event.getChunk(), "auto-chunk-load");
        }
    }

    @SubscribeEvent
    public void onChunkPopulate(PopulateChunkEvent.Post event) {
        if (event.world.isRemote || !NexusConfig.useSourceWorldgenForMappedOres()) {
            return;
        }
        Chunk chunk = event.world.getChunkFromChunkCoords(event.chunkX, event.chunkZ);
        NexusOreReplacer.replaceInChunk(event.world, chunk, "new-chunk-populate");
    }

    /** Clears references after the server lifecycle stops; called from the mod event handler. */
    public void clearPendingWork() {
        pendingChunks.clear();
        migrationJob = null;
    }

    @SubscribeEvent
    public void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || migrationJob == null) {
            return;
        }

        for (int i = 0; i < CHUNKS_PER_TICK && !pendingChunks.isEmpty(); i++) {
            Chunk chunk = pendingChunks.remove();
            if (isStillLoaded(chunk)) {
                migrationJob.replacedBlocks += NexusOreReplacer.replaceInChunk(
                        chunk.worldObj, chunk, "replace-loaded-command"
                );
            } else {
                migrationJob.skippedUnloadedChunks++;
            }
            migrationJob.processedChunks++;

            if (migrationJob.processedChunks % 100 == 0
                    && migrationJob.processedChunks < migrationJob.totalChunks) {
                migrationJob.sender.addChatMessage(new ChatComponentTranslation(
                        "commands.haswellnexus.progress",
                        migrationJob.processedChunks,
                        migrationJob.totalChunks
                ));
            }
        }

        if (pendingChunks.isEmpty()) {
            FMLLog.info("[Haswell Nexus] RetroGen complete: dimension=%d, processedChunks=%d, "
                            + "skippedUnloadedChunks=%d, replacedBlocks=%d.",
                    migrationJob.dimensionId,
                    migrationJob.processedChunks,
                    migrationJob.skippedUnloadedChunks,
                    migrationJob.replacedBlocks);
            migrationJob.sender.addChatMessage(new ChatComponentTranslation(
                    "commands.haswellnexus.completed",
                    migrationJob.processedChunks,
                    migrationJob.skippedUnloadedChunks,
                    migrationJob.replacedBlocks
            ));
            migrationJob = null;
        }
    }

    private static boolean isStillLoaded(Chunk chunk) {
        if (chunk == null || chunk.worldObj == null
                || !(chunk.worldObj.getChunkProvider() instanceof ChunkProviderServer)) {
            return false;
        }
        ChunkProviderServer provider = (ChunkProviderServer) chunk.worldObj.getChunkProvider();
        return provider.loadedChunks.contains(chunk);
    }

    private static final class MigrationJob {
        private final ICommandSender sender;
        private final int totalChunks;
        private final int dimensionId;
        private int processedChunks;
        private int skippedUnloadedChunks;
        private int replacedBlocks;

        private MigrationJob(ICommandSender sender, int totalChunks, int dimensionId) {
            this.sender = sender;
            this.totalChunks = totalChunks;
            this.dimensionId = dimensionId;
        }
    }
}
