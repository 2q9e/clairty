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
      java.util.ArrayList var19 = new java.util.ArrayList();
      this.g = var19;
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
      Minecraft var3 = Minecraft.getInstance();
      if (var3 != null && var3.level != null && var3.player != null) {
         int var13 = this.e + 1;
         this.e = var13;
         if (var13 >= 20) {
            this.e = 0;
            this.a(var3);
         }
      }
   }

   private void a(Minecraft var1) {
      double var19 = a();
      d();
      float var22 = f();
      int var23 = a("Chest Color", -19712, false);
      int var24 = a("Shulker Color", -5157889, true);
      int var25 = a("Furnace Color", -36797, true);
      int var26 = a("Other Color", -11549705, true);
      boolean var27 = this.getSetting("Chests", true);
      boolean var28 = this.getSetting("Shulkers", true);
      boolean var29 = this.getSetting("Furnaces", true);
      boolean var30 = this.getSetting("Other", true);
      Vec3 var31 = ClarityRenderUtils.getCameraPos();
      int var32 = Math.min((Integer)var1.options.renderDistance().get(), 24);
      ChunkPos var33 = var1.player.chunkPosition();
      java.util.ArrayList var86 = new java.util.ArrayList();
      java.util.ArrayList var34 = var86;
      java.util.ArrayList var87 = new java.util.ArrayList();
      java.util.ArrayList var35 = var87;
      int var36 = 0;
      int var37 = 0;

      for (int var38 = -var32; var38 <= var32; var38++) {
         for (int var39 = -var32; var39 <= var32; var39++) {
            int var40 = var33.x + var38;
            int var41 = var33.z + var39;
            if (var1.level.hasChunk(var40, var41)) {
               for (BlockEntity var44 : var1.level.getChunk(var40, var41).getBlockEntities().values()) {
                  int var270;
                  if (!(var44 instanceof ChestBlockEntity) && !(var44 instanceof BarrelBlockEntity) && !(var44 instanceof EnderChestBlockEntity)) {
                     if (var44 instanceof ShulkerBoxBlockEntity) {
                        if (!var28) {
                           continue;
                        }

                        var270 = var24;
                     } else if (var44 instanceof AbstractFurnaceBlockEntity) {
                        if (!var29) {
                           continue;
                        }

                        var270 = var25;
                     } else {
                        if (!(var44 instanceof HopperBlockEntity)
                              && !(var44 instanceof DispenserBlockEntity)
                              && !(var44 instanceof DropperBlockEntity)
                              && !(var44 instanceof BrewingStandBlockEntity)
                           || !var30) {
                           continue;
                        }

                        var270 = var26;
                     }
                  } else {
                     if (!var27) {
                        continue;
                     }

                     var270 = var23;
                  }

                  BlockPos var45 = var44.getBlockPos();
                  double var209 = var45.getX() + 0.5;
                  double var225 = var45.getY() + 0.5;
                  double var240 = var45.getZ() + 0.5;
                  Vec3 var139 = new Vec3(var209, var225, var240);
                  if (!(var19 > 0.5) || !(var31.distanceTo(var139) > var19)) {
                     double var219 = var45.getX() + 0.05;
                     double var233 = var45.getY() + 0.05;
                     double var248 = var45.getZ() + 0.05;
                     double var256 = var45.getX() + 0.95;
                     double var262 = var45.getY() + 0.95;
                     double var268 = var45.getZ() + 0.95;
                     AABB var147 = new AABB(var219, var233, var248, var256, var262, var268);
                     int var48 = a(var270, var22);
                     ClarityRenderUtils$ESPEntry var186 = new ClarityRenderUtils$ESPEntry(var147, var48);
                     var34.add(var186);
                     if (h()) {
                        var36 = a(var270, 1.0F);
                        var35.add(var139);
                        var37++;
                     }
                  }
               }
            }
         }
      }

      this.f = var34;
      this.g.clear();
      this.g.addAll(var35);
      this.h = var36;
   }

   private void a(PoseStack var1, float var2) {
      if (this.isEnabled()) {
         if (!this.f.isEmpty() || !this.g.isEmpty()) {
            boolean var11 = b();
            boolean var12 = c();
            boolean var13 = e();
            float var14 = g();
            int var15 = a(a("Fill Color", -1, false), d());
            if (!this.f.isEmpty()) {
               ClarityRenderUtils.drawEspBoxes(var1, this.f, var12, var15, var13, var11, false, var14);
            }

            if (h() && !this.g.isEmpty()) {
               ClarityRenderUtils.drawTracers(var1, var2, this.g, this.h, 2.0F);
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

   private static int a(String var0, int var1, boolean var2) {
      return ThemeColors.resolveArgb(a.getSetting(var0, ""), var1, var2);
   }

   private static int a(int var0, float var1) {
      return Math.round(a(var1) * 255.0F) << 24 | var0 & 16777215;
   }

   private static float a(float var0) {
      float var6;
      if (var0 < 0.0F) {
         var6 = 0.0F;
      } else if (var0 > 1.0F) {
         var6 = 1.0F;
      } else {
         var6 = var0;
      }

      return var6;
   }
}
