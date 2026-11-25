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
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class Trajectories extends ModuleBase {
   public static Trajectories a;
   private static final int b = 300;
   private static final double c = 0.08;
   private final WorldRenderEvent$Listener d = this::a;
   private boolean e = false;

   public Trajectories() {
      super("Trajectories", "Visual");
      a = this;
      if (this.isEnabled()) {
         this.g();
      }
   }

   @Override
   public void onEnable() {
      this.g();
   }

   @Override
   public void onDisable() {
      this.h();
   }

   private void g() {
      if (!this.e) {
         this.e = true;
         WorldRenderEvent.register(this.d);
      }
   }

   private void h() {
      if (this.e) {
         this.e = false;
         WorldRenderEvent.unregister(this.d);
      }
   }

   private void a(PoseStack var1, float var2) {
      if (this.isEnabled()) {
         Minecraft var21 = Minecraft.getInstance();
         if (var21 != null && var21.level != null && var21.player != null) {
            LocalPlayer var4 = var21.player;
            ProjectileFlightParameters var23 = this.a(var4, var2);
            if (var23 != null) {
            List<Vec3> var24 = this.a(var21, var23);
               if (var24.size() >= 2) {
                  String var25 = a();
                  boolean var55;
                  if (!"Boxes".equals(var25) && !"Both".equals(var25)) {
                     var55 = false;
                  } else {
                     var55 = true;
                  }

                  boolean var81;
                  if (!"Line".equals(var25) && !"Both".equals(var25)) {
                     var81 = false;
                  } else {
                     var81 = true;
                  }

                  float var28 = c();
                  float var29 = e();
                  if (var55) {
                     int var30 = a(b(), var28);
                     java.util.ArrayList var65 = new java.util.ArrayList();
                     java.util.ArrayList var31 = var65;

                     for (Vec3 var33 : var24) {
                        double var102 = var33.x - 0.08;
                        double var109 = var33.y - 0.08;
                        double var114 = var33.z - 0.08;
                        double var119 = var33.x + 0.08;
                        double var124 = var33.y + 0.08;
                        double var129 = var33.z + 0.08;
                        AABB var97 = new AABB(var102, var109, var114, var119, var124, var129);
                        ClarityRenderUtils$ESPEntry var92 = new ClarityRenderUtils$ESPEntry(var97, var30);
                        var31.add(var92);
                     }

                     float var10 = 1.0F;
                     ClarityRenderUtils.drawEspBoxes(var1, var31, false, var30, true, true, false, var10);
                  }

                  if (var81) {
                     int var131 = a(d(), var29);
                     float var132 = f();
                     TrajectoryLineRenderer.a(var1, var24, var131, var132);
                  }
               }
            }
         }
      }
   }

   private List<Vec3> a(Minecraft var1, ProjectileFlightParameters var2) {
      java.util.ArrayList<Vec3> var3 = new java.util.ArrayList<>();
      java.util.ArrayList<Vec3> var7 = var3;
      Vec3 var8 = var2.a;
      Vec3 var9 = var2.b.scale(var2.c);
      var3.add(var8);

      for (int var10 = 0; var10 < 300; var10++) {
         var8 = var8.add(var9);
         var9 = var9.scale(var2.e).add(0.0, -var2.d, 0.0);
         BlockPos var10000 = BlockPos.containing(var8);
         ClientLevel var31 = var1.level;
         BlockPos var53 = var10000;
         if (!var31.getBlockState(var53).isAir()) {
            var7.add(var8);
            break;
         }

         if (var10 % 2 == 0) {
            var7.add(var8);
         }
      }

      return var7;
   }

   private ProjectileFlightParameters a(Player var1, float var2) {
      ItemStack var11 = var1.getMainHandItem();
      ItemStack var12 = var1.getOffhandItem();
      ItemStack var13 = null;
      InteractionHand var14 = InteractionHand.MAIN_HAND;
      if (this.a(var1, var11)) {
         var13 = var11;
      } else if (this.a(var1, var12)) {
         var13 = var12;
         var14 = InteractionHand.OFF_HAND;
      } else if (a(var11)) {
         var13 = var11;
      } else if (a(var12)) {
         var13 = var12;
         var14 = InteractionHand.OFF_HAND;
      }

      if (var13 == null) {
         return null;
      } else {
         Vec3 var15 = var1.getViewVector(var2).normalize();
         double var16 = var1.getEyeHeight();
         double var79 = var1.xOld + (var1.getX() - var1.xOld) * var2;
         double var106 = var1.yOld + (var1.getY() - var1.yOld) * var2 + var16 - 0.1;
         double var135 = var1.zOld + (var1.getZ() - var1.zOld) * var2;
         Vec3 var39 = new Vec3(var79, var106, var135);
         if (var13.is(Items.BOW)) {
            double var114 = Math.min((double)a(var1, var14), 1.0) * 3.0;
            double var143 = 0.05;
            double var163 = 0.99;
            return new ProjectileFlightParameters(var39, var15, var114, var143, var163);
         } else if (var13.is(Items.CROSSBOW)) {
            double var108 = 3.15;
            double var137 = 0.05;
            double var157 = 0.99;
            return new ProjectileFlightParameters(var39, var15, var108, var137, var157);
         } else if (var13.is(Items.TRIDENT)) {
            double var110 = 2.5;
            double var139 = 0.05;
            double var159 = 0.99;
            return new ProjectileFlightParameters(var39, var15, var110, var139, var159);
         } else {
            double var112 = 1.5;
            double var141 = 0.03;
            double var161 = 0.99;
            return new ProjectileFlightParameters(var39, var15, var112, var141, var161);
         }
      }
   }

   private boolean a(Player var1, ItemStack var2) {
      if (var2.isEmpty()) {
         return false;
      } else {
         return var2.is(Items.BOW) ? var1.isUsingItem() : var2.is(Items.CROSSBOW) || var2.is(Items.TRIDENT);
      }
   }

   private static boolean a(ItemStack var0) {
      if (var0.isEmpty()) {
         return false;
      } else {
         boolean var19;
         if (!var0.is(Items.SNOWBALL)
            && !var0.is(Items.EGG)
            && !var0.is(Items.ENDER_PEARL)
            && !var0.is(Items.SPLASH_POTION)
            && !var0.is(Items.LINGERING_POTION)
            && !var0.is(Items.EXPERIENCE_BOTTLE)
            && !var0.is(Items.WIND_CHARGE)) {
            var19 = false;
         } else {
            var19 = true;
         }

         return var19;
      }
   }

   private static float a(Player var0, InteractionHand var1) {
      if (var0.isUsingItem() && var0.getUsedItemHand() == var1) {
         float var6 = var0.getTicksUsingItem() / 20.0F;
         return Math.min((var6 * var6 + var6 * 2.0F) / 3.0F, 1.0F);
      } else {
         return 0.15F;
      }
   }

   public static String a() {
      return a.getSetting("Render", "Both");
   }

   public static int b() {
      return ThemeColors.resolveArgb(a.getSetting("Box Color", ""), -16733441, true);
   }

   public static float c() {
      return a.getSetting("Box Opacity", 1.0F);
   }

   public static int d() {
      return ThemeColors.resolveArgb(a.getSetting("Line Color", ""), -16733441, false);
   }

   public static float e() {
      return a.getSetting("Line Opacity", 1.0F);
   }

   public static float f() {
      return a.getSetting("Line Width", 2.0F);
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
