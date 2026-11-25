package need.clarity.modules.visual;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.HashMap;
import java.util.Map;
import need.clarity.WorldRenderEvent;
import need.clarity.WorldRenderEvent$Listener;
import need.clarity.api.ChamsApi;
import need.clarity.modules.ModuleBase;
import need.clarity.modules.visual.cosmetics.CosmeticAnchor;
import need.clarity.modules.visual.cosmetics.CosmeticEntityPose;
import need.clarity.modules.visual.cosmetics.CosmeticTransform;
import need.clarity.modules.visual.cosmetics.kill_effect.KillEffectTimeline;
import need.clarity.modules.visual.cosmetics.kill_effect.KillEffectSettings;
import need.clarity.modules.visual.cosmetics.kill_effect.KillEffectGroundFunction;
import need.clarity.modules.visual.cosmetics.kill_effect.KillEffectStyle;
import need.clarity.render.worldfx.KillFx;
import need.clarity.render.worldfx.ScanFx;
import need.clarity.render.worldfx.ShapeFx;
import need.clarity.util.ClarityRenderUtils;
import need.clarity.util.ClarityRenderUtils$CosmeticBatch;
import need.clarity.util.ThemeColors;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.phys.Vec3;

public class KillEffect extends ModuleBase {
   public static KillEffect a;
   private final Map<Integer, Float> b;
   private final KillEffectTimeline c;
   private final Map<Long, Integer> d;
   private Object e;
   private final WorldRenderEvent$Listener f;
   private boolean g;

   public KillEffect() {
      super("Kill Effect", "Visual");
      HashMap var14 = new HashMap();
      this.b = var14;
      KillEffectTimeline var15 = new KillEffectTimeline();
      this.c = var15;
      HashMap var16 = new HashMap();
      this.d = var16;
      this.e = null;
      this.f = this::a;
      this.g = false;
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
      this.b.clear();
      this.c.a();
      this.d.clear();
      this.e = null;
      KillFx.clear();
   }

   private void a() {
      if (!this.g) {
         this.g = true;
         WorldRenderEvent.register(this.f);
      }
   }

   private void b() {
      if (this.g) {
         this.g = false;
         WorldRenderEvent.unregister(this.f);
      }
   }

   @Override
   public void onTick() {
      Minecraft var4 = Minecraft.getInstance();
      if (var4 != null && var4.player != null && var4.level != null) {
         if (var4.level != this.e) {
            this.e = var4.level;
            this.b.clear();
            this.c.a();
            ScanFx.clear();
         }

         double var5 = this.getSetting("Max Distance", 0.0F).floatValue();
         Vec3 var7 = ClarityRenderUtils.getCameraPos();
         this.b.keySet().removeIf(var1 -> {
            boolean var6;
            if (var4.level.getEntity(var1) == null) {
               var6 = true;
            } else {
               var6 = false;
            }

            return var6;
         });

         for (Entity var9 : var4.level.entitiesForRendering()) {
            if (var9 instanceof LivingEntity var10) {
               float var11 = var10.getHealth();
               Float var12 = this.b.put(var10.getId(), var11);
               if (var12 != null && var12 > 0.0F && var11 <= 0.0F && (!(var5 > 0.5) || !(var7.distanceTo(var10.position()) > var5))) {
                  this.a(var10);
               }
            }
         }
      }
   }

   private KillEffectStyle c() {
      KillEffectStyle var4 = KillEffectStyle.a(this.getSetting("Effect", "Shockwave"));
      KillEffectStyle var9;
      if (var4 != null) {
         var9 = var4;
      } else {
         var9 = KillEffectStyle.a;
      }

      return var9;
   }

   private void a(LivingEntity var1) {
      if ("Wireframe Scan".equals(this.getSetting("Effect", "Shockwave"))) {
         Vec3 var26 = var1.getBoundingBox().getCenter();
         ScanFx.spawn(var26.x, var26.y, var26.z, this.getSetting("Scan Range", 14.0F), this.getSetting("Scan Speed", 10.0F));
      } else {
         int var173 = KillFx.style(this.getSetting("Effect", "Shockwave"));
         if (var173 >= 0) {
            Vec3 var27 = var1.position();
            KillFx.spawn(var173, var27.x, var27.y, var27.z, var1.getBbWidth(), var1.getBbHeight());
         } else {
            KillEffectStyle var174 = this.c();
            double var28 = this.getSetting("Max Radius", 5.0F).floatValue();
            double var175;
            if (var174 == KillEffectStyle.a) {
               double var10000 = Math.max(0.5, (double)this.getSetting("Speed", 8.0F).floatValue());
               double var63 = 0.1;
               double var121 = var10000;
               double var104 = var28 / var121;
               var175 = Math.max(var63, var104);
            } else {
               var175 = Math.max(0.5, Math.min(10.0, (double)this.getSetting("Duration", 2.5F).floatValue()));
            }

            int var177 = this.getSetting("Points", 64);
            long var32 = System.nanoTime();
            Vec3 var34 = var1.position();
            KillEffectTimeline var76 = this.c;
            double var124 = var34.x;
            double var139 = var34.y;
            double var154 = var34.z;
            double var158 = var1.getBbWidth();
            double var161 = var1.getBbHeight();
            double var165 = var32 / 1.0E9;
            int var20 = var177;
            int var170 = need.clarity.modules.visual.cosmetics.kill_effect.KillEffectTimeline.a(var1.getId(), var32 / 1000000L);
            need.clarity.modules.visual.cosmetics.kill_effect.KillEffectInstance var89 = new need.clarity.modules.visual.cosmetics.kill_effect.KillEffectInstance(
               var174, var124, var139, var154, var158, var161, var165, var175, var28, var20, var170
            );
            var76.a(var89);
         }
      }
   }

   private void a(PoseStack var1, float var2) {
      if (this.isEnabled()) {
         Minecraft var13 = Minecraft.getInstance();
         if (var13 != null && var13.level != null && var13.player != null) {
            if (!ScanFx.isEmpty()) {
               int var10000 = ThemeColors.resolveRgb(this.getSetting("Color", ""), -12845218, false) & 16777215;
               int var15 = ThemeColors.resolveRgb(this.getSetting("Second Color", ""), -3604522, true) & 16777215;
               float[] var16 = ShapeFx.rgb(var10000);
               float[] var17 = ShapeFx.rgb(var15);

               for (int var18 = 0; var18 < 3; var18++) {
                  var16[var18] = var16[var18] * 0.45F + 0.55F;
               }

               ScanFx.render(var2, a(this.getSetting("Opacity", 0.9F)), this.getSetting("Through Walls", true), var16, var17);
            }

            int var301 = ThemeColors.resolveRgb(this.getSetting("Color", ""), -12845218, false) & 16777215;
            int var304 = ThemeColors.resolveRgb(this.getSetting("Second Color", ""), -3604522, true) & 16777215;
            KillFx.render(
               Math.max(0.1F, this.getSetting("Scale", 1.0F)),
               a(this.getSetting("Opacity", 0.9F)),
               this.getSetting("Through Walls", true),
               this.getSetting("Natural Colors", true),
               ShapeFx.rgb(var301),
               ShapeFx.rgb(var304)
            );
            double var302 = System.nanoTime() / 1.0E9;
            this.c.a(var302);
            if (!this.c.b()) {
               float var305 = Math.max(0.1F, this.getSetting("Scale", 1.0F));
               float var306 = a(this.getSetting("Opacity", 0.9F));
               boolean var307 = this.getSetting("Through Walls", true);
               boolean var19 = this.getSetting("Natural Colors", true);
               int var20 = ThemeColors.resolveRgb(this.getSetting("Color", ""), -12845218, false) & 16777215;
               int var21 = ThemeColors.resolveRgb(this.getSetting("Second Color", ""), -3604522, true) & 16777215;
               boolean var145;
               if (Chams.instance != null && Chams.instance.isEnabled() && ChamsApi.isThroughWalls()) {
                  var145 = true;
               } else {
                  var145 = false;
               }

               byte var308;
               if (var145) {
                  var308 = 2;
               } else {
                  byte var106;
                  if (var307) {
                     var106 = 1;
                  } else {
                     var106 = 0;
                  }

                  var308 = var106;
               }

               Vec3 var23 = ClarityRenderUtils.getCameraPos();
               this.d.clear();
               ClarityRenderUtils$CosmeticBatch var24 = ClarityRenderUtils.beginCosmetics(var1, var308);

               for (need.clarity.modules.visual.cosmetics.kill_effect.KillEffectInstance var26 : this.c.d()) {
                  CosmeticTransform var27 = CosmeticAnchor.c
                     .a(CosmeticEntityPose.a(var26.d(), var26.e(), var26.f(), 0.0, var26.h()));
                  KillEffectSettings var28 = var26.a(var302, this.a(var13, var27, var305));
                  int var29 = var20;
                  int var30 = var21;
                  if (var26.c().a() && var19) {
                     var29 = var26.c().h;
                     var30 = var26.c().i;
                  }

                  double var291 = var306;
                  double var296 = var28.h();
                  need.clarity.modules.visual.cosmetics.CosmeticRenderContext var137 = new need.clarity.modules.visual.cosmetics.CosmeticRenderContext(var24, var29, var30, var291, var296, true);
                  double[] var196 = new double[3];
                  double var275 = var23.x;
                  var196[0] = var275;
                  double var278 = var23.y;
                  var196[1] = var278;
                  double var281 = var23.z;
                  var196[2] = var281;
                  var137.f = var196;
                  var137.a(var27, var305);
                  var26.c().a(var28).a(var137);
               }

               var24.end();
            }
         }
      }
   }

   private KillEffectGroundFunction a(Minecraft var1, CosmeticTransform var2, double var3) {
      return (var5, var7) -> {
         double[] var21 = var2.a(var5 * var3, 0.0, var7 * var3);
         int var22 = (int)Math.floor(var21[0]);
         int var23 = (int)Math.floor(var21[2]);
         long var24 = (long)var22 << 32 ^ var23 & 4294967295L;
         Integer var26 = this.d.get(var24);
         if (var26 == null) {
            var26 = var1.level.getHeight(Types.MOTION_BLOCKING, var22, var23);
            this.d.put(var24, var26);
         }

         double var79;
         if (Math.abs(var26.intValue() - var2.b) > 2.0) {
            var79 = var2.b;
         } else {
            var79 = var26.intValue();
         }

         return (var79 - var2.b) / var3;
      };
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
