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
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class ItemESP extends ModuleBase {
   public static ItemESP a;
   private static final double b = 4096.0;
   private final WorldRenderEvent$Listener c = this::a;
   private boolean d = false;

   public ItemESP() {
      super("Item ESP", "Visual");
      a = this;
      if (this.isEnabled()) {
         this.n();
      }
   }

   @Override
   public void onEnable() {
      this.n();
   }

   @Override
   public void onDisable() {
      this.o();
   }

   private void n() {
      if (!this.d) {
         this.d = true;
         WorldRenderEvent.register(this.c);
      }
   }

   private void o() {
      if (this.d) {
         this.d = false;
         WorldRenderEvent.unregister(this.c);
      }
   }

   public static boolean a() {
      ItemESP var4 = a;
      boolean var10;
      if (var4 != null && var4.isEnabled() && "Shader Glow".equals(var4.getSetting("Style", "Box"))) {
         var10 = true;
      } else {
         var10 = false;
      }

      return var10;
   }

   public static int b() {
      ItemESP var3 = a;
      int var7;
      if (var3 == null) {
         var7 = 16765503;
      } else {
         var7 = ThemeColors.resolveRgb(var3.getSetting("Glow Color", "#FFD23F"), 16765503, false);
      }

      return var7;
   }

   public static float c() {
      ItemESP var5 = a;
      float var7;
      if (var5 == null) {
         var7 = 10.0F;
      } else {
         var7 = Math.max(2.0F, Math.min(40.0F, var5.getSetting("Glow Radius", 10.0F)));
      }

      return var7;
   }

   public static boolean a(Entity var0) {
      if (a == null) {
         return false;
      } else {
         double var6 = l();
         boolean var20;
         if (!(var6 <= 0.5) && !(ClarityRenderUtils.getCameraPos().distanceTo(var0.position()) <= var6)) {
            var20 = false;
         } else {
            var20 = true;
         }

         return var20;
      }
   }

   private void a(PoseStack var1, float var2) {
      if (this.isEnabled()) {
         if (!a()) {
            Minecraft var14 = Minecraft.getInstance();
            if (var14 != null && var14.level != null && var14.player != null) {
               boolean var15 = d();
               boolean var16 = e();
               boolean var17 = h();
               double var18 = l();
               float var20 = k();
               int var21 = b(f(), g());
               int var22 = b(i(), j());
               Vec3 var23 = ClarityRenderUtils.getCameraPos();
               java.util.ArrayList var53 = new java.util.ArrayList();
               java.util.ArrayList var24 = var53;
               int var25 = 0;

               for (Entity var27 : var14.level.entitiesForRendering()) {
                  if (var27 instanceof ItemEntity) {
                     if (var25 >= 4096.0) {
                        break;
                     }

                     double var122 = var27.xOld + (var27.getX() - var27.xOld) * var2;
                     double var153 = var27.yOld + (var27.getY() - var27.yOld) * var2;
                     double var184 = var27.zOld + (var27.getZ() - var27.zOld) * var2;
                     Vec3 var73 = new Vec3(var122, var153, var184);
                     double var29 = var23.distanceTo(var73);
                     if (!(var18 > 0.5) || !(var29 > var18)) {
                        float var31 = 1.0F;
                        if (m() && var18 > 0.5) {
                           var31 = (float)(1.0 - var29 / var18);
                           if (var31 < 0.0F) {
                              var31 = 0.0F;
                           }

                           if (var31 > 1.0F) {
                              var31 = 1.0F;
                           }
                        }

                        AABB var142 = var27.getBoundingBox().move(var73.x - var27.getX(), var73.y - var27.getY(), var73.z - var27.getZ()).inflate(0.05);
                        int var158 = a(var22, var31);
                        ClarityRenderUtils$ESPEntry var117 = new ClarityRenderUtils$ESPEntry(var142, var158);
                        var24.add(var117);
                        var25++;
                     }
                  }
               }

               if (!var24.isEmpty()) {
                  ClarityRenderUtils.drawEspBoxes(var1, var24, var16, var21, var17, var15, false, var20);
               }
            }
         }
      }
   }

   public static boolean d() {
      return a.getSetting("Through Walls", true);
   }

   public static boolean e() {
      return a.getSetting("Fill", false);
   }

   public static int f() {
      return a("Fill Color", -16733441, true);
   }

   public static float g() {
      return a.getSetting("Fill Opacity", 0.25F);
   }

   public static boolean h() {
      return a.getSetting("Outline", true);
   }

   public static int i() {
      return a("Outline Color", -10934, false);
   }

   public static float j() {
      return a.getSetting("Outline Opacity", 0.85F);
   }

   public static float k() {
      return a.getSetting("Outline Thickness", 2.0F);
   }

   public static float l() {
      return a.getSetting("Max Distance", 0.0F);
   }

   public static boolean m() {
      return a.getSetting("Distance Fade", false);
   }

   private static int a(int var0, float var1) {
      int var5 = Math.round((var0 >>> 24 & 0xFF) * var1);
      if (var5 < 0) {
         var5 = 0;
      } else if (var5 > 255) {
         var5 = 255;
      }

      return var5 << 24 | var0 & 16777215;
   }

   private static int a(String var0, int var1, boolean var2) {
      return ThemeColors.resolveArgb(a.getSetting(var0, ""), var1, var2);
   }

   private static int b(int var0, float var1) {
      return Math.round(a(var1) * 255.0F) << 24 | var0 & 16777215;
   }

   private static float a(float var0) {
      float var4;
      if (var0 < 0.0F) {
         var4 = 0.0F;
      } else if (var0 > 1.0F) {
         var4 = 1.0F;
      } else {
         var4 = var0;
      }

      return var4;
   }
}
