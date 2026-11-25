package need.clarity.modules.visual;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.List;
import need.clarity.WorldRenderEvent;
import need.clarity.WorldRenderEvent$Listener;
import need.clarity.api.ChamsApi;
import need.clarity.modules.ModuleBase;
import need.clarity.modules.combat.AimAssist;
import need.clarity.modules.visual.cosmetics.CosmeticAnchor;
import need.clarity.modules.visual.cosmetics.CosmeticTransform;
import need.clarity.modules.visual.cosmetics.CosmeticEntityPose;
import need.clarity.modules.visual.cosmetics.CosmeticColorUtils;
import need.clarity.render.FxTextures;
import need.clarity.render.esp.ShaderEspRenderer;
import need.clarity.render.worldfx.CorpseFx;
import need.clarity.render.worldfx.ShapeFx;
import need.clarity.util.ClarityRenderUtils;
import need.clarity.util.ClarityRenderUtils$CosmeticBatch;
import need.clarity.util.ClarityRenderUtils$ESPEntry;
import need.clarity.util.ClarityRenderUtils$TexBatch;
import need.clarity.util.ThemeColors;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class TargetESP extends ModuleBase {
   public static TargetESP a;
   private final WorldRenderEvent$Listener b = this::a;
   private boolean c = false;
   private long d = 0L;
   private double e = 0.0;
   private double f = 0.0;
   private int g = Integer.MIN_VALUE;
   private long h = 0L;
   private int i = Integer.MIN_VALUE;
   private int j = 0;
   private long k = 0L;
   private double l = 0.0;
   private int m = 16711680;
   private int n = Integer.MIN_VALUE;

   public TargetESP() {
      super("Target ESP", "Visual");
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
      this.d = 0L;
      this.g = Integer.MIN_VALUE;
      this.c();
      ShaderEspRenderer.setComboTarget(Integer.MIN_VALUE);
      this.n = Integer.MIN_VALUE;
   }

   private void a() {
      if (!this.c) {
         this.c = true;
         WorldRenderEvent.register(this.b);
      }
   }

   private void b() {
      if (this.c) {
         this.c = false;
         WorldRenderEvent.unregister(this.b);
      }
   }

   private void a(PoseStack var1, float var2) {
      if (this.isEnabled()) {
         Minecraft var13 = Minecraft.getInstance();
         if (var13 != null && var13.level != null && var13.player != null) {
            LivingEntity var14 = null;

            try {
               var14 = AimAssist.getTarget();
            } catch (Throwable var239) {
            }

            int var237 = ShapeFx.comboStyle(this.getSetting("Mode", "Box"));
            int var10000 = ThemeColors.resolveRgb(this.getSetting("Color", ""), -50373, false) & 16777215;
            int var17 = ThemeColors.resolveRgb(this.getSetting("Second Color", ""), -19635, true) & 16777215;
            CorpseFx.render(ShapeFx.rgb(var10000), ShapeFx.rgb(var17), this.getSetting("Through Walls", true));
            if (var237 >= 0) {
               if (var14 != null && var14.isDeadOrDying()) {
                  ShaderEspRenderer.requestCorpse(var14.getId(), var237);
                  this.n = Integer.MIN_VALUE;
               } else if (var14 != null && var14.isAlive()) {
                  this.n = var14.getId();
                  ShaderEspRenderer.setComboTarget(this.n);
               } else if (this.n != Integer.MIN_VALUE) {
                  Entity var238 = var13.level.getEntity(this.n);
                  if (var238 instanceof LivingEntity && ((LivingEntity)var238).isDeadOrDying()) {
                     ShaderEspRenderer.requestCorpse(this.n, var237);
                  } else {
                     ShaderEspRenderer.setComboTarget(Integer.MIN_VALUE);
                  }

                  this.n = Integer.MIN_VALUE;
               }
            } else if (this.n != Integer.MIN_VALUE) {
               ShaderEspRenderer.setComboTarget(Integer.MIN_VALUE);
               this.n = Integer.MIN_VALUE;
            }

            if (var14 != null && var14.isAlive()) {
               this.a(var14);
               String var18 = this.getSetting("Mode", "Box");
               int var19 = ShapeFx.targetStyle(var18);
               if (var19 >= 0) {
                  this.a(var2, var14, var19);
               } else if ("Image".equals(var18)) {
                  this.a(var1, var2, var14);
               } else {
                  need.clarity.modules.visual.cosmetics.target_esp.TargetEffectStyle var20 = need.clarity.modules.visual.cosmetics.target_esp.TargetEffectStyle.a(var18);
                  if (var20 != null) {
                     this.a(var1, var2, var14, var20);
                  } else {
                     boolean var240 = this.getSetting("Fill", false);
                     boolean var22 = this.getSetting("Through Walls", true);
                     int var10001 = this.a(ThemeColors.resolveRgb(this.getSetting("Color", ""), -50373, false));
                     int var24 = this.a(ThemeColors.resolveRgb(this.getSetting("Fill Color", ""), -50373, true));
                     float var10002 = this.getSetting("Outline Opacity", 0.9F);
                     float var26 = this.getSetting("Fill Opacity", 0.2F);
                     int var102 = Math.round(a(var10002) * 255.0F) << 24;
                     int var169 = var10001 & 16777215;
                     var10001 = var102 | var169;
                     int var28 = Math.round(a(var26) * 255.0F) << 24 | var24 & 16777215;
                     AABB var216 = var14.getBoundingBox().inflate(0.12);
                     int var227 = var10001;
                     ClarityRenderUtils$ESPEntry var110 = new ClarityRenderUtils$ESPEntry(var216, var227);
                     List var175 = List.of(var110);
                     boolean var217 = var240;
                     float var235 = this.getSetting("Outline Thickness", 2.0F);
                     ClarityRenderUtils.drawEspBoxes(var1, var175, var217, var28, true, var22, false, var235);
                  }
               }
            } else {
               this.g = Integer.MIN_VALUE;
               this.d = 0L;
               this.c();
            }
         }
      }
   }

   private void a(float var1, LivingEntity var2, int var3) {
      long var25 = System.nanoTime();
      if (var2.getId() != this.g) {
         this.g = var2.getId();
         this.h = var25;
      }

      double var10000 = (var25 - this.h) / 1.0E9;
      double var53 = 1.0;
      double var122 = var10000 / 0.35;
      float var202 = (float)Math.min(var53, var122);
      float var10001 = this.getSetting("Speed", 0.4F);
      double var66 = var25 / 1.0E9;
      double var128 = 0.1;
      double var168 = Math.abs(var10001) * 2.5;
      double var130 = Math.max(var128, var168);
      var10001 = (float)(var66 * var130 % 3600.0);
      int var32 = this.a(ThemeColors.resolveRgb(this.getSetting("Color", ""), -50373, false)) & 16777215;
      int var10002 = ThemeColors.resolveRgb(this.getSetting("Second Color", ""), -19635, true) & 16777215;
      float var34 = this.getSetting("Scale", 1.0F);
      double var10003 = var2.xOld + (var2.getX() - var2.xOld) * var1;
      double var37 = var2.yOld + (var2.getY() - var2.yOld) * var1;
      double var39 = var2.zOld + (var2.getZ() - var2.zOld) * var1;
      double var114 = var10003;
      float var189 = var2.getBbWidth() * var34;
      float var192 = var2.getBbHeight() * var34;
      float[] var194 = ShapeFx.rgb(var32);
      float[] var195 = ShapeFx.rgb(var10002);
      float var19 = var10001;
      float var198 = (float)this.l;
      float var21 = var202;
      boolean var201 = this.getSetting("Through Walls", true);
      ShapeFx.target(var3, var114, var37, var39, var189, var192, var194, var195, var19, var198, var21, var201);
   }

   private void a(PoseStack var1, float var2, LivingEntity var3, need.clarity.modules.visual.cosmetics.target_esp.TargetEffectStyle var4) {
      long var22 = System.nanoTime();
      double var165;
      if (this.d == 0L) {
         var165 = 0.0;
      } else {
         var165 = Math.min(0.1, (var22 - this.d) / 1.0E9);
      }

      this.d = var22;
      if (var3.getId() != this.g) {
         this.g = var3.getId();
         this.h = var22;
      }

      double var26 = (var22 - this.h) / 1.0E9;
      boolean var28 = this.getSetting("Animate", true);
      float var29 = this.getSetting("Speed", 0.4F);
      if (var28) {
         double var178 = this.e + var165 * var29;
         this.e = var178;
         if (this.e > 10000.0 || this.e < -10000.0) {
            double var182 = this.e % 1.0;
            this.e = var182;
         }

         double var186 = this.f + var165;
         this.f = var186;
         if (this.f > 100000.0) {
            double var190 = this.f % 3600.0;
            this.f = var190;
         }
      }

      float var30 = this.getSetting("Scale", 1.0F);
      float var31 = a(this.getSetting("Opacity", 0.9F));
      boolean var32 = this.getSetting("Through Walls", true);
      int var33 = ThemeColors.resolveRgb(this.getSetting("Color", ""), -50373, false) & 16777215;
      int var34 = ThemeColors.resolveRgb(this.getSetting("Second Color", ""), -24005, true) & 16777215;
      if (var4.a() && this.getSetting("Natural Colors", true)) {
         var33 = var4.k;
         var34 = var4.l;
      }

      int var343 = this.a(var33);
      int var344 = this.a(var34);
      CosmeticEntityPose var10000 = CosmeticEntityPose.a(
         var3.xOld + (var3.getX() - var3.xOld) * var2,
         var3.yOld + (var3.getY() - var3.yOld) * var2,
         var3.zOld + (var3.getZ() - var3.zOld) * var2,
         0.0,
         var3.getBbHeight()
      );
      CosmeticAnchor var145 = CosmeticAnchor.d;
      CosmeticEntityPose var204 = var10000;
      CosmeticTransform var42 = var145.a(var204);
      double var271 = var3.getBbWidth();
      double var315 = var3.getBbHeight();
      double var333 = this.e;
      double var341 = var29;
      need.clarity.modules.visual.cosmetics.target_esp.TargetEffectSettings var147 = new need.clarity.modules.visual.cosmetics.target_esp.TargetEffectSettings(var271, var315, var333, var341, var26);
      boolean var167;
      if (Chams.instance != null && Chams.instance.isEnabled() && ChamsApi.isThroughWalls()) {
         var167 = true;
      } else {
         var167 = false;
      }

      byte var345;
      if (var167) {
         var345 = 2;
      } else {
         byte var164;
         if (var32) {
            var164 = 1;
         } else {
            var164 = 0;
         }

         var345 = var164;
      }

      ClarityRenderUtils$CosmeticBatch var45 = ClarityRenderUtils.beginCosmetics(var1, var345);
      double var330 = var31;
      double var335 = this.f;
      need.clarity.modules.visual.cosmetics.CosmeticRenderContext var156 = new need.clarity.modules.visual.cosmetics.CosmeticRenderContext(var45, var343, var344, var330, var335, var28);
      Vec3 var47 = ClarityRenderUtils.getCameraPos();
      double[] var207 = new double[3];
      double var319 = var47.x;
      var207[0] = var319;
      double var322 = var47.y;
      var207[1] = var322;
      double var325 = var47.z;
      var207[2] = var325;
      var156.f = var207;
      var156.a(var42, var30);
      var4.a(var147).a(var156);
      var45.end();
   }

   private void a(PoseStack var1, float var2, LivingEntity var3) {
      Identifier var13 = FxTextures.get("target");
      if (var13 != null) {
         Vec3 var14 = ClarityRenderUtils.getCameraPos();
         double var131 = var3.xOld + (var3.getX() - var3.xOld) * var2;
         double var194 = var3.yOld + (var3.getY() - var3.yOld) * var2 + var3.getBbHeight() * 0.5;
         double var231 = var3.zOld + (var3.getZ() - var3.zOld) * var2;
         Vec3 var39 = new Vec3(var131, var194, var231);
         double var16 = var14.distanceTo(var39);
         if (!(var16 < 0.5)) {
            double var18 = Math.min(var16 - 0.1, var3.getBbWidth() * 0.5 + 0.35);
            Vec3 var119 = var14.subtract(var39).scale(1.0 / var16).scale(var18);
            Vec3 var21 = var39.add(var119);
            double var10000 = var16 / Math.max(0.1, var16 - var18);
            double var71 = var3.getBbHeight() / 3.0 * 0.5 * a(this.getSetting("Image Size", 1.0F).floatValue(), 0.2, 4.0);
            double var163 = var10000;
            double var26 = var71 * var163;
            var10000 = this.getSetting("Image Spin", 45.0F).floatValue();
            double var85 = System.nanoTime() / 1.0E9;
            double var169 = var10000;
            double var30 = Math.toRadians(var85 * var169 % 360.0);
            int var32 = this.a(ThemeColors.resolveRgb(this.getSetting("Image Colour", ""), -50373, false)) & 16777215;
            int var33 = Math.round(a(this.getSetting("Image Opacity", 0.9F)) * 255.0F);
            boolean var111;
            if (Chams.instance != null && Chams.instance.isEnabled() && ChamsApi.isThroughWalls()) {
               var111 = true;
            } else {
               var111 = false;
            }

            ClarityRenderUtils$TexBatch var35 = ClarityRenderUtils.beginTextured(var1, var13, var111);
            var35.billboard(var21, var26, var26, var30, var33 << 24 | var32);
            var35.end();
         }
      }
   }

   private void c() {
      this.i = Integer.MIN_VALUE;
      this.j = 0;
      this.k = 0L;
      this.l = 0.0;
   }

   private void a(LivingEntity var1) {
      if (!this.getSetting("Hit Flash", false)) {
         this.c();
      } else {
         int var9 = var1.hurtTime;
         if (var1.getId() != this.i) {
            this.i = var1.getId();
            this.j = var9;
            this.k = 0L;
         } else if (var9 > this.j) {
            this.k = System.nanoTime();
         }

         this.j = var9;
         this.m = ThemeColors.resolveRgb(this.getSetting("Hit Flash Color", "#FF0000"), -65536, false) & 16777215;
         if (this.k == 0L) {
            this.l = 0.0;
         } else {
            double var10000 = Math.max(0.05, (double)this.getSetting("Hit Flash Duration", 0.35F).floatValue());
            double var41 = (System.nanoTime() - this.k) / 1.0E9;
            double var97 = var10000;
            double var12 = var41 / var97;
            if (var12 >= 1.0) {
               this.l = 0.0;
               this.k = 0L;
            } else {
               this.l = 1.0 - var12 * var12;
            }
         }
      }
   }

   private int a(int var1) {
      if (this.l <= 0.0) {
         return var1;
      } else {
         int var17 = var1 & 16777215;
         int var10000 = 0xFF000000 | var17;
         int var25 = this.m;
         return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var10000, 0xFF000000 | var25, this.l) & 16777215 | var1 & 0xFF000000;
      }
   }

   private static double a(double var0, double var2, double var4) {
      double var14;
      if (var0 < var2) {
         var14 = var2;
      } else if (var0 > var4) {
         var14 = var4;
      } else {
         var14 = var0;
      }

      return var14;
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
