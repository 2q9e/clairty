package need.clarity.modules.visual;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.List;
import need.clarity.WorldRenderEvent;
import need.clarity.WorldRenderEvent$Listener;
import need.clarity.modules.ModuleBase;
import need.clarity.util.ClarityRenderUtils;
import need.clarity.util.ClarityRenderUtils$ESPEntry;
import need.clarity.util.ThemeColors;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BrewingStandBlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.DispenserBlockEntity;
import net.minecraft.world.level.block.entity.DropperBlockEntity;
import net.minecraft.world.level.block.entity.EnderChestBlockEntity;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class StorageESP extends ModuleBase {
   public static StorageESP INSTANCE;
   private static final int SCAN_INTERVAL_TICKS = 20;
   private final WorldRenderEvent$Listener worldRenderListener = this::onWorldRender;
   private boolean worldRenderListenerRegistered = false;
   private int scanTickCounter = 0;
   private List<ClarityRenderUtils$ESPEntry> storageEspEntries = List.of();
   private final List<Vec3> tracerPositions;
   private int tracerColorArgb;

   public StorageESP() {
      super("Storage ESP", "Visual");
      java.util.ArrayList tracerPositions = new java.util.ArrayList();
      this.tracerPositions = tracerPositions;
      this.tracerColorArgb = -1;
      INSTANCE = this;
      if (this.isEnabled()) {
         this.registerWorldRenderListener();
      }
   }

   @Override
   public void onEnable() {
      this.registerWorldRenderListener();
      this.scanTickCounter = 0;
      this.storageEspEntries = List.of();
      this.tracerPositions.clear();
   }

   @Override
   public void onDisable() {
      this.unregisterWorldRenderListener();
      this.storageEspEntries = List.of();
      this.tracerPositions.clear();
   }

   private void registerWorldRenderListener() {
      if (!this.worldRenderListenerRegistered) {
         this.worldRenderListenerRegistered = true;
         WorldRenderEvent.register(this.worldRenderListener);
      }
   }

   private void unregisterWorldRenderListener() {
      if (this.worldRenderListenerRegistered) {
         this.worldRenderListenerRegistered = false;
         WorldRenderEvent.unregister(this.worldRenderListener);
      }
   }

   @Override
   public void onTick() {
      Minecraft minecraftClient = Minecraft.getInstance();
      if (minecraftClient != null && minecraftClient.level != null && minecraftClient.player != null) {
         int ticksSinceLastScan = this.scanTickCounter + 1;
         this.scanTickCounter = ticksSinceLastScan;
         if (ticksSinceLastScan >= SCAN_INTERVAL_TICKS) {
            this.scanTickCounter = 0;
            this.refreshStorageCache(minecraftClient);
         }
      }
   }

   private void refreshStorageCache(Minecraft minecraftClient) {
      double maxDistance = getMaxDistance();
      float outlineOpacity = getOutlineOpacity();
      int chestColor = resolveThemeArgb("Chest Color", -19712, false);
      int shulkerColor = resolveThemeArgb("Shulker Color", -5157889, true);
      int furnaceColor = resolveThemeArgb("Furnace Color", -36797, true);
      int otherStorageColor = resolveThemeArgb("Other Color", -11549705, true);
      boolean renderChests = this.getSetting("Chests", true);
      boolean renderShulkers = this.getSetting("Shulkers", true);
      boolean renderFurnaces = this.getSetting("Furnaces", true);
      boolean renderOtherStorage = this.getSetting("Other", true);
      Vec3 cameraPosition = ClarityRenderUtils.getCameraPos();
      int chunkSearchRadius = Math.min((Integer)minecraftClient.options.renderDistance().get(), 24);
      ChunkPos playerChunkPosition = minecraftClient.player.chunkPosition();
      java.util.ArrayList storageEntries = new java.util.ArrayList();
      java.util.ArrayList visibleStorageEntries = storageEntries;
      java.util.ArrayList tracerPositions = new java.util.ArrayList();
      java.util.ArrayList visibleTracerPositions = tracerPositions;
      int tracerColor = 0;

      for (int chunkOffsetX = -chunkSearchRadius; chunkOffsetX <= chunkSearchRadius; chunkOffsetX++) {
         for (int chunkOffsetZ = -chunkSearchRadius; chunkOffsetZ <= chunkSearchRadius; chunkOffsetZ++) {
            int chunkX = playerChunkPosition.x + chunkOffsetX;
            int chunkZ = playerChunkPosition.z + chunkOffsetZ;
            if (minecraftClient.level.hasChunk(chunkX, chunkZ)) {
               for (BlockEntity blockEntity : minecraftClient.level.getChunk(chunkX, chunkZ).getBlockEntities().values()) {
                  int storageColor;
                  if (!(blockEntity instanceof ChestBlockEntity) && !(blockEntity instanceof BarrelBlockEntity) && !(blockEntity instanceof EnderChestBlockEntity)) {
                     if (blockEntity instanceof ShulkerBoxBlockEntity) {
                        if (!renderShulkers) {
                           continue;
                        }

                        storageColor = shulkerColor;
                     } else if (blockEntity instanceof AbstractFurnaceBlockEntity) {
                        if (!renderFurnaces) {
                           continue;
                        }

                        storageColor = furnaceColor;
                     } else {
                        if (!(blockEntity instanceof HopperBlockEntity)
                              && !(blockEntity instanceof DispenserBlockEntity)
                              && !(blockEntity instanceof DropperBlockEntity)
                              && !(blockEntity instanceof BrewingStandBlockEntity)
                           || !renderOtherStorage) {
                           continue;
                        }

                        storageColor = otherStorageColor;
                     }
                  } else {
                     if (!renderChests) {
                        continue;
                     }

                     storageColor = chestColor;
                  }

                  BlockPos blockPosition = blockEntity.getBlockPos();
                  double centerX = blockPosition.getX() + 0.5;
                  double centerY = blockPosition.getY() + 0.5;
                  double centerZ = blockPosition.getZ() + 0.5;
                  Vec3 blockCenter = new Vec3(centerX, centerY, centerZ);
                  if (!(maxDistance > 0.5) || !(cameraPosition.distanceTo(blockCenter) > maxDistance)) {
                     double boxMinX = blockPosition.getX() + 0.05;
                     double boxMinY = blockPosition.getY() + 0.05;
                     double boxMinZ = blockPosition.getZ() + 0.05;
                     double boxMaxX = blockPosition.getX() + 0.95;
                     double boxMaxY = blockPosition.getY() + 0.95;
                     double boxMaxZ = blockPosition.getZ() + 0.95;
                     AABB storageBounds = new AABB(boxMinX, boxMinY, boxMinZ, boxMaxX, boxMaxY, boxMaxZ);
                     int boxColor = withOpacity(storageColor, outlineOpacity);
                     ClarityRenderUtils$ESPEntry espEntry = new ClarityRenderUtils$ESPEntry(storageBounds, boxColor);
                     visibleStorageEntries.add(espEntry);
                     if (isTracersEnabled()) {
                        tracerColor = withOpacity(storageColor, 1.0F);
                        visibleTracerPositions.add(blockCenter);
                     }
                  }
               }
            }
         }
      }

      this.storageEspEntries = visibleStorageEntries;
      this.tracerPositions.clear();
      this.tracerPositions.addAll(visibleTracerPositions);
      this.tracerColorArgb = tracerColor;
   }

   private void onWorldRender(PoseStack poseStack, float partialTick) {
      if (this.isEnabled()) {
         if (!this.storageEspEntries.isEmpty() || !this.tracerPositions.isEmpty()) {
            boolean throughWalls = isThroughWallsEnabled();
            boolean fillEnabled = isFillEnabled();
            boolean outlineEnabled = isOutlineEnabled();
            float outlineThickness = getOutlineThickness();
            int fillColor = withOpacity(resolveThemeArgb("Fill Color", -1, false), getFillOpacity());
            if (!this.storageEspEntries.isEmpty()) {
               ClarityRenderUtils.drawEspBoxes(poseStack, this.storageEspEntries, fillEnabled, fillColor, outlineEnabled, throughWalls, false, outlineThickness);
            }

            if (isTracersEnabled() && !this.tracerPositions.isEmpty()) {
               ClarityRenderUtils.drawTracers(poseStack, partialTick, this.tracerPositions, this.tracerColorArgb, 2.0F);
            }
         }
      }
   }

   public static double getMaxDistance() {
      return INSTANCE.getSetting("Max Distance", 0.0F).floatValue();
   }

   public static boolean isThroughWallsEnabled() {
      return INSTANCE.getSetting("Through Walls", true);
   }

   public static boolean isFillEnabled() {
      return INSTANCE.getSetting("Fill", false);
   }

   public static float getFillOpacity() {
      return INSTANCE.getSetting("Fill Opacity", 0.15F);
   }

   public static boolean isOutlineEnabled() {
      return INSTANCE.getSetting("Outline", true);
   }

   public static float getOutlineOpacity() {
      return INSTANCE.getSetting("Outline Opacity", 0.85F);
   }

   public static float getOutlineThickness() {
      return INSTANCE.getSetting("Outline Thickness", 2.0F);
   }

   public static boolean isTracersEnabled() {
      return INSTANCE.getSetting("Tracers", false);
   }

   private static int resolveThemeArgb(String settingName, int fallbackArgb, boolean useSecondThemeColor) {
      return ThemeColors.resolveArgb(INSTANCE.getSetting(settingName, ""), fallbackArgb, useSecondThemeColor);
   }

   private static int withOpacity(int argbColor, float opacity) {
      return Math.round(clampOpacity(opacity) * 255.0F) << 24 | argbColor & 16777215;
   }

   private static float clampOpacity(float opacity) {
      float clampedOpacity;
      if (opacity < 0.0F) {
         clampedOpacity = 0.0F;
      } else if (opacity > 1.0F) {
         clampedOpacity = 1.0F;
      } else {
         clampedOpacity = opacity;
      }

      return clampedOpacity;
   }
}
