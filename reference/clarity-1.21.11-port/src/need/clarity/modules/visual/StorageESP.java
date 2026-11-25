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
   public static StorageESP a;
   private static final int b = 20;
   private final WorldRenderEvent$Listener c = this::a;
   private boolean d = false;
   private int e = 0;
   private List<ClarityRenderUtils$ESPEntry> f = List.of();
   private final List<Vec3> g;
   private int h;

   public StorageESP() {
      super("Storage ESP", "Visual");
      java.util.ArrayList tracerPositions = new java.util.ArrayList();
      this.g = tracerPositions;
      this.h = -1;
      a = this;
      if (this.isEnabled()) {
         this.i();
      }
   }

   @Override
   public void onEnable() {
      this.i();
      this.e = 0;
      this.f = List.of();
      this.g.clear();
   }

   @Override
   public void onDisable() {
      this.j();
      this.f = List.of();
      this.g.clear();
   }

   private void i() {
      if (!this.d) {
         this.d = true;
         WorldRenderEvent.register(this.c);
      }
   }

   private void j() {
      if (this.d) {
         this.d = false;
         WorldRenderEvent.unregister(this.c);
      }
   }

   @Override
   public void onTick() {
      Minecraft minecraftClient = Minecraft.getInstance();
      if (minecraftClient != null && minecraftClient.level != null && minecraftClient.player != null) {
         int ticksSinceLastScan = this.e + 1;
         this.e = ticksSinceLastScan;
         if (ticksSinceLastScan >= 20) {
            this.e = 0;
            this.a(minecraftClient);
         }
      }
   }

   private void a(Minecraft minecraftClient) {
      double maxDistance = a();
      d();
      float outlineOpacity = f();
      int chestColor = a("Chest Color", -19712, false);
      int shulkerColor = a("Shulker Color", -5157889, true);
      int furnaceColor = a("Furnace Color", -36797, true);
      int otherStorageColor = a("Other Color", -11549705, true);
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
      int tracedEntityCount = 0;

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
                     int boxColor = a(storageColor, outlineOpacity);
                     ClarityRenderUtils$ESPEntry espEntry = new ClarityRenderUtils$ESPEntry(storageBounds, boxColor);
                     visibleStorageEntries.add(espEntry);
                     if (h()) {
                        tracerColor = a(storageColor, 1.0F);
                        visibleTracerPositions.add(blockCenter);
                        tracedEntityCount++;
                     }
                  }
               }
            }
         }
      }

      this.f = visibleStorageEntries;
      this.g.clear();
      this.g.addAll(visibleTracerPositions);
      this.h = tracerColor;
   }

   private void a(PoseStack poseStack, float partialTick) {
      if (this.isEnabled()) {
         if (!this.f.isEmpty() || !this.g.isEmpty()) {
            boolean throughWalls = b();
            boolean fillEnabled = c();
            boolean outlineEnabled = e();
            float outlineThickness = g();
            int fillColor = a(a("Fill Color", -1, false), d());
            if (!this.f.isEmpty()) {
               ClarityRenderUtils.drawEspBoxes(poseStack, this.f, fillEnabled, fillColor, outlineEnabled, throughWalls, false, outlineThickness);
            }

            if (h() && !this.g.isEmpty()) {
               ClarityRenderUtils.drawTracers(poseStack, partialTick, this.g, this.h, 2.0F);
            }
         }
      }
   }

   public static double a() {
      return a.getSetting("Max Distance", 0.0F).floatValue();
   }

   public static boolean b() {
      return a.getSetting("Through Walls", true);
   }

   public static boolean c() {
      return a.getSetting("Fill", false);
   }

   public static float d() {
      return a.getSetting("Fill Opacity", 0.15F);
   }

   public static boolean e() {
      return a.getSetting("Outline", true);
   }

   public static float f() {
      return a.getSetting("Outline Opacity", 0.85F);
   }

   public static float g() {
      return a.getSetting("Outline Thickness", 2.0F);
   }

   public static boolean h() {
      return a.getSetting("Tracers", false);
   }

   private static int a(String settingName, int fallbackArgb, boolean useSecondThemeColor) {
      return ThemeColors.resolveArgb(a.getSetting(settingName, ""), fallbackArgb, useSecondThemeColor);
   }

   private static int a(int argbColor, float opacity) {
      return Math.round(a(opacity) * 255.0F) << 24 | argbColor & 16777215;
   }

   private static float a(float opacity) {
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
