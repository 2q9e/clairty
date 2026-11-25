package need.clarity.modules.visual;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;
import need.clarity.PerPacketEvents;
import need.clarity.WorldRenderEvent;
import need.clarity.WorldRenderEvent$Listener;
import need.clarity.config.ClarityConfig;
import need.clarity.event.EventPacketReceive;
import need.clarity.modules.ModuleBase;
import need.clarity.util.ClarityRenderUtils;
import need.clarity.util.ThemeColors;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.network.protocol.game.ClientboundLevelChunkWithLightPacket;
import net.minecraft.network.protocol.game.ClientboundSectionBlocksUpdatePacket;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class Search extends ModuleBase {
   private static Search instance;
   private static final ExecutorService SCANNER_EXECUTOR = createScannerExecutor();

   private final Map<ChunkPos, SearchChunkScanner> scannersByChunk = new HashMap<>();
   private final Set<ChunkPos> chunksNeedingRescan = Collections.synchronizedSet(new HashSet<>());
   private volatile Set<Block> targetBlocks = Collections.emptySet();
   private volatile boolean onlyVisibleBlocks;
   private final Consumer<EventPacketReceive> packetListener = this::onPacketReceived;
   private final WorldRenderEvent$Listener worldRenderListener = this::renderMatches;

   public Search() {
      super("Search", "Visual");
      instance = this;
   }

   @Override
   public void onEnable() {
      PerPacketEvents.register(this.packetListener);
      WorldRenderEvent.register(this.worldRenderListener);
      this.targetBlocks = this.readSelectedBlocks();
      this.clearScans();
   }

   @Override
   public void onDisable() {
      PerPacketEvents.unregister(this.packetListener);
      WorldRenderEvent.unregister(this.worldRenderListener);
      this.clearScans();
      this.chunksNeedingRescan.clear();
      this.targetBlocks = Collections.emptySet();
   }

   @Override
   public void onTick() {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.level == null || minecraft.player == null) {
         return;
      }

      boolean requireExposedFace = this.getSetting("Only Visible Blocks", false);
      Set<Block> selectedBlocks = this.readSelectedBlocks();
      if (!selectedBlocks.equals(this.targetBlocks) || requireExposedFace != this.onlyVisibleBlocks) {
         this.targetBlocks = selectedBlocks;
         this.onlyVisibleBlocks = requireExposedFace;
         this.clearScans();
      }

      if (this.targetBlocks.isEmpty()) {
         return;
      }

      Set<ChunkPos> changedChunks;
      synchronized (this.chunksNeedingRescan) {
         changedChunks = new HashSet<>(this.chunksNeedingRescan);
         this.chunksNeedingRescan.clear();
      }

      for (ChunkPos changedChunk : changedChunks) {
         SearchChunkScanner scanner = this.scannersByChunk.remove(changedChunk);
         if (scanner != null) {
            scanner.cancel();
         }
      }

      int renderDistance = (Integer)minecraft.options.renderDistance().get();
      int scannerRetentionDistance = renderDistance + 2;
      ChunkPos playerChunk = minecraft.player.chunkPosition();
      this.scannersByChunk.entrySet().removeIf(entry -> {
         ChunkPos chunkPos = entry.getKey();
         boolean outsideRetentionRange = Math.abs(chunkPos.x - playerChunk.x) > scannerRetentionDistance
            || Math.abs(chunkPos.z - playerChunk.z) > scannerRetentionDistance;
         boolean unloaded = !minecraft.level.hasChunk(chunkPos.x, chunkPos.z);
         if (outsideRetentionRange || unloaded) {
            entry.getValue().cancel();
            return true;
         }
         return false;
      });

      for (int offsetX = -renderDistance; offsetX <= renderDistance; offsetX++) {
         for (int offsetZ = -renderDistance; offsetZ <= renderDistance; offsetZ++) {
            ChunkPos chunkPos = new ChunkPos(playerChunk.x + offsetX, playerChunk.z + offsetZ);
            if (this.scannersByChunk.containsKey(chunkPos) || !minecraft.level.hasChunk(chunkPos.x, chunkPos.z)) {
               continue;
            }

            LevelChunk chunk = minecraft.level.getChunk(chunkPos.x, chunkPos.z);
            LevelChunk northChunk = minecraft.level.hasChunk(chunkPos.x, chunkPos.z - 1)
               ? minecraft.level.getChunk(chunkPos.x, chunkPos.z - 1)
               : null;
            LevelChunk southChunk = minecraft.level.hasChunk(chunkPos.x, chunkPos.z + 1)
               ? minecraft.level.getChunk(chunkPos.x, chunkPos.z + 1)
               : null;
            LevelChunk westChunk = minecraft.level.hasChunk(chunkPos.x - 1, chunkPos.z)
               ? minecraft.level.getChunk(chunkPos.x - 1, chunkPos.z)
               : null;
            LevelChunk eastChunk = minecraft.level.hasChunk(chunkPos.x + 1, chunkPos.z)
               ? minecraft.level.getChunk(chunkPos.x + 1, chunkPos.z)
               : null;

            SearchChunkScanner scanner = new SearchChunkScanner(
               chunk,
               northChunk,
               southChunk,
               westChunk,
               eastChunk,
               this.targetBlocks,
               requireExposedFace
            );
            this.scannersByChunk.put(chunkPos, scanner);
            scanner.scanAsync(SCANNER_EXECUTOR);
         }
      }
   }

   private void onPacketReceived(EventPacketReceive event) {
      ChunkPos changedChunk = chunkFromPacket(event.getPacket());
      if (changedChunk != null) {
         this.chunksNeedingRescan.add(changedChunk);
      }
   }

   private static ChunkPos chunkFromPacket(Packet<?> packet) {
      if (packet instanceof ClientboundLevelChunkWithLightPacket chunkPacket) {
         return new ChunkPos(chunkPacket.getX(), chunkPacket.getZ());
      }
      if (packet instanceof ClientboundBlockUpdatePacket blockPacket) {
         return new ChunkPos(blockPacket.getPos());
      }
      if (packet instanceof ClientboundSectionBlocksUpdatePacket sectionUpdatePacket) {
         ChunkPos[] changedChunk = new ChunkPos[1];
         sectionUpdatePacket.runUpdates((position, state) -> {
            if (changedChunk[0] == null) {
               changedChunk[0] = new ChunkPos(position);
            }
         });
         return changedChunk[0];
      }
      return null;
   }

   private void renderMatches(PoseStack poseStack, float partialTick) {
      if (this.scannersByChunk.isEmpty()) {
         return;
      }

      boolean showFill = this.getSetting("Show Fill", true);
      boolean showOutline = this.getSetting("Show Outline", true);
      int fillOpacity = this.getSetting("Fill Opacity", 80);
      int outlineOpacity = this.getSetting("Outline Opacity", 200);
      boolean showTracers = this.getSetting("Show Tracers", false);
      float tracerThickness = this.getSetting("Tracer Thickness", 2.0F);
      JsonObject blockColors = ClarityConfig.getBlockColors("Search");
      Map<Integer, List<AABB>> boxesByFillColor = new HashMap<>();
      Map<Integer, List<Vec3>> tracerPointsByColor = showTracers ? new HashMap<>() : null;

      for (SearchChunkScanner scanner : this.scannersByChunk.values()) {
         for (SearchBlockMatch match : scanner.matches()) {
            int blockColor = blockColor(match.block(), blockColors);
            int fillColor = packColor(fillOpacity, blockColor >> 16 & 0xFF, blockColor >> 8 & 0xFF, blockColor & 0xFF);
            boxesByFillColor.computeIfAbsent(fillColor, ignored -> new ArrayList<>()).add(match.box());

            if (showTracers && tracerPointsByColor != null) {
               int tracerColor = packColor(outlineOpacity, blockColor >> 16 & 0xFF, blockColor >> 8 & 0xFF, blockColor & 0xFF);
               AABB box = match.box();
               Vec3 blockCenter = new Vec3(box.minX + 0.5, box.minY + 0.5, box.minZ + 0.5);
               tracerPointsByColor.computeIfAbsent(tracerColor, ignored -> new ArrayList<>()).add(blockCenter);
            }
         }
      }

      for (Entry<Integer, List<AABB>> entry : boxesByFillColor.entrySet()) {
         int fillColor = entry.getKey();
         int outlineColor = applyAlpha(fillColor, outlineOpacity);
         ClarityRenderUtils.drawBoxes(poseStack, entry.getValue(), fillColor, outlineColor, showFill, showOutline);
      }

      if (showTracers && tracerPointsByColor != null) {
         for (Entry<Integer, List<Vec3>> entry : tracerPointsByColor.entrySet()) {
            ClarityRenderUtils.drawTracers(poseStack, partialTick, entry.getValue(), entry.getKey(), tracerThickness);
         }
      }
   }

   private void clearScans() {
      this.scannersByChunk.values().forEach(SearchChunkScanner::cancel);
      this.scannersByChunk.clear();
   }

   private Set<Block> readSelectedBlocks() {
      try {
         JsonObject searchConfig = ClarityConfig.getCurrent().getAsJsonObject("Search");
         if (searchConfig == null) {
            return Collections.emptySet();
         }

         JsonObject values = searchConfig.getAsJsonObject("values");
         if (values == null) {
            return Collections.emptySet();
         }

         JsonElement blocksElement = values.get("Blocks");
         if (blocksElement == null || !blocksElement.isJsonArray()) {
            return Collections.emptySet();
         }

         HashSet<Block> selectedBlocks = new HashSet<>();
         for (JsonElement blockElement : blocksElement.getAsJsonArray()) {
            if (!blockElement.isJsonPrimitive()) {
               continue;
            }

            try {
               String identifierText = blockElement.getAsString();
               if (!identifierText.contains(":")) {
                  identifierText = "minecraft:" + identifierText;
               }

               Block block = BuiltInRegistries.BLOCK.getValue(Identifier.parse(identifierText));
               if (block != Blocks.AIR) {
                  selectedBlocks.add(block);
               }
            } catch (Exception ignored) {
            }
         }
         return selectedBlocks;
      } catch (Exception ignored) {
         return Collections.emptySet();
      }
   }

   private static int blockColor(Block block, JsonObject configuredColors) {
      String identifier = BuiltInRegistries.BLOCK.getKey(block).toString();
      String blockPath = identifier.contains(":") ? identifier.split(":", 2)[1] : identifier;
      String colorValue = null;
      if (configuredColors.has(blockPath)) {
         colorValue = configuredColors.get(blockPath).getAsString();
      } else if (configuredColors.has(identifier)) {
         colorValue = configuredColors.get(identifier).getAsString();
      }

      if (colorValue == null) {
         return ThemeColors.isEnabled() ? 0xFF000000 | ThemeColors.getAccentRgb() : 16758062;
      }
      return ThemeColors.resolveArgb(colorValue, 16758062, false);
   }

   private static int packColor(int alpha, int red, int green, int blue) {
      return (alpha & 0xFF) << 24 | (red & 0xFF) << 16 | (green & 0xFF) << 8 | blue & 0xFF;
   }

   private static int applyAlpha(int color, int alpha) {
      return color & 0xFFFFFF | (alpha & 0xFF) << 24;
   }

   public static Search instance() {
      return instance;
   }

   private static ExecutorService createScannerExecutor() {
      int threadCount = Math.max(1, Runtime.getRuntime().availableProcessors() - 1);
      return Executors.newFixedThreadPool(threadCount, runnable -> {
         Thread thread = new Thread(runnable, "clarity-search-chunk");
         thread.setDaemon(true);
         thread.setPriority(1);
         return thread;
      });
   }
}
