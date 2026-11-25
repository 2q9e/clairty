package need.clarity.modules.visual;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import need.clarity.WorldRenderEvent;
import need.clarity.WorldRenderEvent$Listener;
import need.clarity.config.ClarityConfig;
import need.clarity.modules.ModuleBase;
import need.clarity.util.ClarityRenderUtils;
import need.clarity.util.ClarityRenderUtils$ESPEntry;
import need.clarity.util.ThemeColors;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class BlockESP extends ModuleBase {
   public static BlockESP instance;
   private final Map<ChunkPos, BlockEspChunkScanner> chunkScanners;
   private static final ExecutorService CHUNK_SCAN_EXECUTOR;
   private volatile Set<Block> selectedBlocks;
   private volatile boolean onlyVisibleBlocks;
   private final WorldRenderEvent$Listener worldRenderListener;

   public BlockESP() {
      super("Block ESP", "Visual");
      this.chunkScanners = new HashMap<>();
      this.selectedBlocks = Collections.emptySet();
      this.onlyVisibleBlocks = false;
      this.worldRenderListener = this::renderWorld;
      instance = this;
      if (this.isEnabled()) {
         WorldRenderEvent.register(this.worldRenderListener);
         this.selectedBlocks = this.readConfiguredBlocks();
      }
   }

   @Override
   public void onEnable() {
      WorldRenderEvent.register(this.worldRenderListener);
      this.selectedBlocks = this.readConfiguredBlocks();
      this.clearChunkScanners();
   }

   @Override
   public void onDisable() {
      WorldRenderEvent.unregister(this.worldRenderListener);
      this.clearChunkScanners();
      this.selectedBlocks = Collections.emptySet();
   }

   @Override
   public void onTick() {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft == null || minecraft.level == null || minecraft.player == null) {
         return;
      }

      boolean scanOnlyVisibleBlocks = this.getSetting("Only Visible Blocks", false);
      Set<Block> configuredBlocks = this.readConfiguredBlocks();
      if (!configuredBlocks.equals(this.selectedBlocks) || scanOnlyVisibleBlocks != this.onlyVisibleBlocks) {
         this.selectedBlocks = configuredBlocks;
         this.onlyVisibleBlocks = scanOnlyVisibleBlocks;
         this.clearChunkScanners();
      }

      if (this.selectedBlocks.isEmpty()) {
         return;
      }

      int renderDistance = (Integer)minecraft.options.renderDistance().get();
      ChunkPos playerChunk = minecraft.player.chunkPosition();
      int scannerRange = renderDistance + 2;
      this.chunkScanners.entrySet().removeIf(entry -> {
         ChunkPos chunkPos = entry.getKey();
         boolean outsideRange = Math.abs(chunkPos.x - playerChunk.x) > scannerRange
            || Math.abs(chunkPos.z - playerChunk.z) > scannerRange;
         boolean chunkUnloaded = !minecraft.level.hasChunk(chunkPos.x, chunkPos.z);
         if (outsideRange || chunkUnloaded) {
            entry.getValue().cancelScan();
            return true;
         }
         return false;
      });

      for (int chunkOffsetX = -renderDistance; chunkOffsetX <= renderDistance; chunkOffsetX++) {
         for (int chunkOffsetZ = -renderDistance; chunkOffsetZ <= renderDistance; chunkOffsetZ++) {
            ChunkPos chunkPos = new ChunkPos(playerChunk.x + chunkOffsetX, playerChunk.z + chunkOffsetZ);
            if (!this.chunkScanners.containsKey(chunkPos) && minecraft.level.hasChunk(chunkPos.x, chunkPos.z)) {
               LevelChunk chunk = minecraft.level.getChunk(chunkPos.x, chunkPos.z);
               BlockEspChunkScanner scanner = new BlockEspChunkScanner(chunk, this.selectedBlocks, scanOnlyVisibleBlocks);
               this.chunkScanners.put(chunkPos, scanner);
               scanner.scanAsync(CHUNK_SCAN_EXECUTOR);
            }
         }
      }
   }

   private void renderWorld(PoseStack poseStack, float tickDelta) {
      if (this.chunkScanners.isEmpty()) {
         return;
      }

      String renderMode = getRenderMode();
      boolean renderFill = "Fill".equals(renderMode) || "Both".equals(renderMode);
      boolean renderOutline = "Outline".equals(renderMode) || "Both".equals(renderMode);
      boolean throughWalls = isThroughWalls();
      float outlineThickness = getOutlineThickness();
      double maxDistance = getMaxDistance();
      String colorMode = getColorMode();
      boolean useRainbowColors = "Rainbow".equals(colorMode);
      boolean useMapColors = "Map".equals(colorMode);
      float rainbowSpeed = getRainbowSpeed();
      double timeSeconds = System.nanoTime() / 1.0E9;
      Vec3 cameraPosition = ClarityRenderUtils.getCameraPos();
      JsonObject perBlockColors = "Per Block".equals(colorMode)
         ? ClarityConfig.getBlockColors("Block ESP")
         : null;
      Map<Integer, List<ClarityRenderUtils$ESPEntry>> boxesByColor = new HashMap<>();

      for (BlockEspChunkScanner scanner : this.chunkScanners.values()) {
         for (BlockEspBlock block : scanner.getScannedBlocks()) {
            Vec3 blockCenter = new Vec3(block.box().minX + 0.5, block.box().minY + 0.5, block.box().minZ + 0.5);
            if (maxDistance > 0.5 && cameraPosition.distanceTo(blockCenter) > maxDistance) {
               continue;
            }

            int rgb;
            if (useRainbowColors) {
               float hue = (float)(
                  timeSeconds * rainbowSpeed + block.pos().getX() * 0.015 + block.pos().getZ() * 0.015
               );
               float steppedHue = Math.round((hue - (float)Math.floor(hue)) * 20.0F) / 20.0F;
               rgb = hueToRgb(steppedHue, 0.85F, 1.0F);
            } else if (useMapColors) {
               rgb = block.mapColor();
            } else if (perBlockColors != null) {
               rgb = getConfiguredBlockColor(block.block(), perBlockColors);
            } else {
               rgb = getBaseColor() & 16777215;
            }

            boxesByColor.computeIfAbsent(rgb & 16777215, ignored -> new java.util.ArrayList<>())
               .add(new ClarityRenderUtils$ESPEntry(block.box(), 0));
         }
      }

      for (Map.Entry<Integer, List<ClarityRenderUtils$ESPEntry>> colorGroup : boxesByColor.entrySet()) {
         int rgb = colorGroup.getKey();
         int outlineColor = withAlpha(rgb, getOutlineOpacity());
         int fillColor = withAlpha(rgb, getFillOpacity());
         List<ClarityRenderUtils$ESPEntry> boxes = colorGroup.getValue();
         for (int index = 0; index < boxes.size(); index++) {
            AABB box = boxes.get(index).box();
            boxes.set(index, new ClarityRenderUtils$ESPEntry(box, outlineColor));
         }

         ClarityRenderUtils.drawEspBoxes(
            poseStack,
            boxes,
            renderFill,
            fillColor,
            renderOutline,
            throughWalls,
            false,
            outlineThickness
         );
      }
   }

   private void clearChunkScanners() {
      this.chunkScanners.values().forEach(BlockEspChunkScanner::cancelScan);
      this.chunkScanners.clear();
   }

   private Set<Block> readConfiguredBlocks() {
      try {
         JsonObject moduleConfig = ClarityConfig.getCurrent().getAsJsonObject("Block ESP");
         if (moduleConfig == null) {
            return Collections.emptySet();
         }

         JsonObject values = moduleConfig.getAsJsonObject("values");
         if (values == null) {
            return Collections.emptySet();
         }

         JsonElement blocksElement = values.get("Blocks");
         if (blocksElement == null || !blocksElement.isJsonArray()) {
            return Collections.emptySet();
         }

         Set<Block> blocks = new HashSet<>();
         for (JsonElement blockEntry : blocksElement.getAsJsonArray()) {
            if (!blockEntry.isJsonPrimitive()) {
               continue;
            }

            try {
               String blockId = blockEntry.getAsString();
               if (!blockId.contains(":")) {
                  blockId = "minecraft:" + blockId;
               }

               Block block = (Block)BuiltInRegistries.BLOCK.getValue(Identifier.parse(blockId));
               if (block != Blocks.AIR) {
                  blocks.add(block);
               }
            } catch (Exception ignored) {
            }
         }

         return blocks;
      } catch (Exception ignored) {
         return Collections.emptySet();
      }
   }

   private static int getConfiguredBlockColor(Block block, JsonObject configuredColors) {
      String namespacedBlockId = BuiltInRegistries.BLOCK.getKey(block).toString();
      String path = namespacedBlockId.contains(":") ? namespacedBlockId.split(":", 2)[1] : namespacedBlockId;
      String color = null;
      if (configuredColors.has(path)) {
         color = configuredColors.get(path).getAsString();
      } else if (configuredColors.has(namespacedBlockId)) {
         color = configuredColors.get(namespacedBlockId).getAsString();
      }

      return color == null
         ? getBaseColor() & 16777215
         : ThemeColors.resolveRgb(color, getBaseColor(), false);
   }

   public static String getRenderMode() {
      return instance.getSetting("Render", "Outline");
   }

   public static String getColorMode() {
      return instance.getSetting("Color Mode", "Static");
   }

   public static int getBaseColor() {
      return ThemeColors.resolveArgb(instance.getSetting("Color", ""), 16758062, false);
   }

   public static float getRainbowSpeed() {
      return instance.getSetting("Rainbow Speed", 0.3F);
   }

   public static boolean isThroughWalls() {
      return instance.getSetting("Through Walls", true);
   }

   public static float getMaxDistance() {
      return instance.getSetting("Max Distance", 0.0F);
   }

   public static float getFillOpacity() {
      return instance.getSetting("Fill Opacity", 0.25F);
   }

   public static float getOutlineOpacity() {
      return instance.getSetting("Outline Opacity", 0.85F);
   }

   public static float getOutlineThickness() {
      return instance.getSetting("Outline Thickness", 2.0F);
   }

   private static int withAlpha(int rgb, float opacity) {
      return Math.round(clampUnit(opacity) * 255.0F) << 24 | rgb & 16777215;
   }

   private static float clampUnit(float value) {
      return Math.max(0.0F, Math.min(1.0F, value));
   }

   private static int hueToRgb(float hue, float saturation, float brightness) {
      float scaledHue = (hue - (float)Math.floor(hue)) * 6.0F;
      int hueSector = (int)scaledHue;
      float sectorFraction = scaledHue - hueSector;
      float minimumBrightness = brightness * (1.0F - saturation);
      float descendingBrightness = brightness * (1.0F - saturation * sectorFraction);
      float ascendingBrightness = brightness * (1.0F - saturation * (1.0F - sectorFraction));

      float red;
      float green;
      float blue;
      switch (hueSector % 6) {
         case 0 -> {
            red = brightness;
            green = ascendingBrightness;
            blue = minimumBrightness;
         }
         case 1 -> {
            red = descendingBrightness;
            green = brightness;
            blue = minimumBrightness;
         }
         case 2 -> {
            red = minimumBrightness;
            green = brightness;
            blue = ascendingBrightness;
         }
         case 3 -> {
            red = minimumBrightness;
            green = descendingBrightness;
            blue = brightness;
         }
         case 4 -> {
            red = ascendingBrightness;
            green = minimumBrightness;
            blue = brightness;
         }
         default -> {
            red = brightness;
            green = minimumBrightness;
            blue = descendingBrightness;
         }
      }

      return Math.round(red * 255.0F) << 16 | Math.round(green * 255.0F) << 8 | Math.round(blue * 255.0F);
   }

   static {
      int availableWorkers = Runtime.getRuntime().availableProcessors() - 1;
      CHUNK_SCAN_EXECUTOR = Executors.newFixedThreadPool(Math.max(1, availableWorkers), runnable -> {
         Thread worker = new Thread(runnable, "clarity-blockesp-chunk");
         worker.setDaemon(true);
         worker.setPriority(1);
         return worker;
      });
   }
}
