package need.clarity.modules.visual;

import com.mojang.blaze3d.vertex.PoseStack;
import need.clarity.WorldRenderEvent;
import need.clarity.WorldRenderEvent$Listener;
import need.clarity.modules.ModuleBase;
import need.clarity.modules.visual.cosmetics.CosmeticAnchor;
import need.clarity.modules.visual.cosmetics.CosmeticTransform;
import need.clarity.modules.visual.cosmetics.CosmeticEntityPose;
import need.clarity.render.worldfx.CosmeticFx;
import need.clarity.util.ClarityRenderUtils;
import need.clarity.util.ClarityRenderUtils$CosmeticBatch;
import need.clarity.util.ThemeColors;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public class Wings extends ModuleBase {
   public static Wings a;
   private static final double b = 0.1;
   private static final double c = 0.18;
   private final WorldRenderEvent$Listener d = this::a;
   private boolean e = false;
   private long f = 0L;
   private double g = 0.0;
   private double h = 0.0;
   private final long i = System.nanoTime();

   public Wings() {
      super("Wings", "Visual");
      a = this;
      if (this.isEnabled()) {
         this.a();
      }
   }

   @Override
   public void onEnable() {
      this.a();
   }

   @Override
   public void onDisable() {
      this.b();
   }

   private void a() {
      if (!this.e) {
         this.e = true;
         WorldRenderEvent.register(this.d);
      }
   }

   private void b() {
      if (this.e) {
         this.e = false;
         WorldRenderEvent.unregister(this.d);
      }
   }

   private void a(PoseStack var1, float var2) {
      if (this.isEnabled()) {
         Minecraft var29 = Minecraft.getInstance();
         if (var29 != null && var29.level != null && var29.player != null) {
            boolean var30 = this.getSetting("Through Walls", false);
            float var31 = this.getSetting("Scale", 1.0F);
            float var32 = a(this.getSetting("Opacity", 0.85F));
            boolean var33 = this.getSetting("Animate", true);
            float var34 = this.getSetting("Flap Speed", 1.0F);
            float var35 = this.getSetting("Y Offset", 0.0F);
            need.clarity.modules.visual.wings.WingStyle var36 = need.clarity.modules.visual.wings.WingStyle.fromName(this.getSetting("Style", "Angel"));
            int var37 = ThemeColors.resolveRgb(this.getSetting("Color", ""), -16720641, false) & 16777215;
            int var38 = ThemeColors.resolveRgb(this.getSetting("Second Color", ""), -8769793, true) & 16777215;
            LocalPlayer var39 = var29.player;
            double var245 = var39.xOld + (var39.getX() - var39.xOld) * var2;
            double var347 = var39.yOld + (var39.getY() - var39.yOld) * var2;
            double var417 = var39.zOld + (var39.getZ() - var39.zOld) * var2;
            Vec3 var105 = new Vec3(var245, var347, var417);
            byte var491;
            if (Chams.instance != null && Chams.instance.isEnabled() && Chams.throughWalls() && !Chams.hideSelf()) {
               var491 = 2;
            } else {
               byte var186;
               if (var30) {
                  var186 = 1;
               } else {
                  var186 = 0;
               }

               var491 = var186;
            }

            long var41 = System.nanoTime();
            double var187;
            if (this.f == 0L) {
               var187 = 0.016;
            } else {
               var187 = Math.min(0.1, (var41 - this.f) / 1.0E9);
            }

            this.f = var41;
            double var45 = (var41 - this.i) / 1.0E9;
            double var47 = 0.1;
            double var49 = 0.18;
            if (var33) {
               double var51 = Math.hypot(var39.getX() - var39.xOld, var39.getZ() - var39.zOld);
               boolean var143;
               if (!var39.onGround()) {
                  var143 = true;
               } else {
                  var143 = false;
               }

               double var183;
               if (var143) {
                  var183 = 0.36;
               } else {
                  var183 = 0.05 + Math.min(var51, 0.3) * 0.35;
               }

               double var181;
               if (var143) {
                  var181 = 2.3;
               } else {
                  var181 = 0.7 + Math.min(var51, 0.3) * 3.0;
               }

               double var277 = var34;
               double var57 = var181 * var277;
               double var205 = this.h + (var183 - this.h) * Math.min(1.0, var187 * 6.0);
               this.h = var205;
               double var209 = this.g + var187 * var57 * Math.PI * 2.0;
               this.g = var209;
               if (this.g > 1000000.0) {
                  double var213 = this.g - 1000000.0;
                  this.g = var213;
               }

               var47 = 0.1 + this.h * Math.sin(this.g);
               var49 = Math.max(0.0, 0.18 - this.h * 0.35 * (0.5 + 0.5 * Math.sin(this.g)));
            }

            int var492 = CosmeticFx.wingStyle(this.getSetting("Style", "Angel"));
            if (var492 >= 0) {
               float var10000 = var39.yBodyRotO + (var39.yBodyRot - var39.yBodyRotO) * var2;
               CosmeticAnchor var173 = CosmeticAnchor.b;
               double var221 = var105.x;
               double var324 = var105.y;
               double var396 = var105.z;
               double var432 = var10000;
               double var457 = var39.getBbHeight();
               CosmeticEntityPose var223 = CosmeticEntityPose.a(var221, var324, var396, var432, var457);
               CosmeticTransform var493 = var173.a(var223);
               double[] var176 = new double[3];
               double var327 = var493.a;
               var176[0] = var327;
               double var332 = var493.b + var35;
               var176[1] = var332;
               double var335 = var493.c;
               var176[2] = var335;
               double var300 = -var493.d;
               double var376 = -var493.f;
               double var426 = var493.j;
               double var452 = var493.l;
               double var472 = 1.1 * var31;
               float[] var483 = CosmeticFx.rgb(var37);
               float[] var486 = CosmeticFx.rgb(var38);
               float var490 = (float)(var45 % 3600.0);
               CosmeticFx.wings(var492, var176, var300, var376, var426, var452, var472, var47, var49, var483, var486, var32, var30, var490);
            } else {
               this.a(var1, var39, var105, var2, var36, var31, var37, var38, var32, var491, var33, var45, var47, var49, var35);
            }
         }
      }
   }

   private void a(
      PoseStack var1,
      Player var2,
      Vec3 var3,
      float var4,
      need.clarity.modules.visual.wings.WingStyle var5,
      float var6,
      int var7,
      int var8,
      float var9,
      int var10,
      boolean var11,
      double var12,
      double var14,
      double var16,
      float var18
   ) {
      float var10000 = var2.yBodyRotO + (var2.yBodyRot - var2.yBodyRotO) * var4;
      CosmeticAnchor var55 = CosmeticAnchor.b;
      double var92 = var3.x;
      double var115 = var3.y;
      double var135 = var3.z;
      double var145 = var10000;
      double var152 = var2.getBbHeight();
      CosmeticEntityPose var94 = CosmeticEntityPose.a(var92, var115, var135, var145, var152);
      CosmeticTransform var39 = var55.a(var94);
      double var40 = var39.j;
      double var42 = var39.l;
      double var44 = -var39.d;
      double var46 = -var39.f;
      double[] var74 = new double[3];
      double var118 = var39.a;
      var74[0] = var118;
      double var123 = var39.b + var18;
      var74[1] = var123;
      double var126 = var39.c;
      var74[2] = var126;
      double var49 = var6 * var5.scale;
      ClarityRenderUtils$CosmeticBatch var51 = ClarityRenderUtils.beginCosmetics(var1, var10);
      double var141 = var9;
      need.clarity.modules.visual.wings.WingRenderSink var82 = new need.clarity.modules.visual.wings.WingRenderSink(var51, var7, var8, var141, var12, var11);
      var82.a(var74, var44, var46, var40, var42, var49, var14, var16, 0);
      var5.render(var82);
      var82.a(var74, -var44, -var46, var40, var42, var49, var14, var16, 1);
      var5.render(var82);
      var51.end();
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
