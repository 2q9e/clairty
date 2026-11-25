package need.clarity.modules.visual;

import com.mojang.blaze3d.vertex.PoseStack;
import need.clarity.WorldRenderEvent;
import need.clarity.WorldRenderEvent$Listener;
import need.clarity.modules.ModuleBase;
import need.clarity.util.ClarityRenderUtils;
import need.clarity.util.ClarityRenderUtils$ESPEntry;
import need.clarity.util.ThemeColors;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class TNTTimer extends ModuleBase {
   public static TNTTimer a;
   private final WorldRenderEvent$Listener b = this::a;
   private boolean c = false;

   public TNTTimer() {
      super("TNT Timer", "Visual");
      a = this;
      if (this.isEnabled()) {
         this.g();
      }
   }

   public static boolean a() {
      boolean var3;
      if (a != null && a.isEnabled()) {
         var3 = true;
      } else {
         var3 = false;
      }

      return var3;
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
      if (!this.c) {
         this.c = true;
         WorldRenderEvent.register(this.b);
      }
   }

   private void h() {
      if (this.c) {
         this.c = false;
         WorldRenderEvent.unregister(this.b);
      }
   }

   private void a(PoseStack var1, float var2) {
      if (this.isEnabled()) {
         Minecraft var11 = Minecraft.getInstance();
         if (var11 != null && var11.level != null) {
            double var12 = b();
            boolean var14 = c();
            int var15 = e();
            int var16 = f();
            Vec3 var17 = ClarityRenderUtils.getCameraPos();
            java.util.ArrayList var38 = new java.util.ArrayList();
            java.util.ArrayList var18 = var38;

            for (Entity var20 : var11.level.entitiesForRendering()) {
               if (var20 instanceof PrimedTnt var21 && (!(var12 > 0.5) || !(var17.distanceTo(var21.position()) > var12))) {
                  float var89 = a(var21.getFuse() / 80.0F);
                  int var82 = a(var16, var15, var89) & 16777215;
                  int var10000 = 0xFF000000 | var82;
                  AABB var6 = var21.getBoundingBox().inflate(0.1);
                  int var7 = var10000;
                  ClarityRenderUtils$ESPEntry var85 = new ClarityRenderUtils$ESPEntry(var6, var7);
                  var18.add(var85);
               }
            }

            if (!var18.isEmpty()) {
               float var10 = d();
               ClarityRenderUtils.drawEspBoxes(var1, var18, false, 0, true, var14, false, var10);
            }
         }
      }
   }

   public static double b() {
      return a.getSetting("Max Distance", 0.0F).floatValue();
   }

   public static boolean c() {
      return a.getSetting("Through Walls", true);
   }

   public static float d() {
      return a.getSetting("Outline Thickness", 2.0F);
   }

   public static int e() {
      return ThemeColors.resolveArgb(a.getSetting("Safe Color", ""), -12845218, false);
   }

   public static int f() {
      return ThemeColors.resolveArgb(a.getSetting("Danger Color", ""), -50373, true);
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

   private static int a(int var0, int var1, float var2) {
      int var7 = var0 >> 16 & 0xFF;
      int var8 = var0 >> 8 & 0xFF;
      int var9 = var0 & 0xFF;
      int var10000 = var1 >> 16 & 0xFF;
      int var11 = var1 >> 8 & 0xFF;
      int var12 = var1 & 0xFF;
      float var29 = var7;
      float var47 = (var10000 - var7) * var2;
      return Math.round(var29 + var47) << 16 | Math.round(var8 + (var11 - var8) * var2) << 8 | Math.round(var9 + (var12 - var9) * var2);
   }
}
