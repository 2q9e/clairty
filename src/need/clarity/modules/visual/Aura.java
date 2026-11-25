package need.clarity.modules.visual;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.List;
import need.clarity.WorldRenderEvent;
import need.clarity.WorldRenderEvent$Listener;
import need.clarity.modules.ModuleBase;
import need.clarity.modules.visual.cosmetics.CosmeticAnchor;
import need.clarity.modules.visual.cosmetics.aura.AuraOrbitSettings;
import need.clarity.modules.visual.cosmetics.aura.AuraOrbitMath;
import need.clarity.modules.visual.cosmetics.aura.AuraCircleRenderer;
import need.clarity.modules.visual.cosmetics.aura.AuraCircleSettings;
import need.clarity.modules.visual.cosmetics.aura.AuraElement;
import need.clarity.modules.visual.cosmetics.aura.AuraElementSettings;
import need.clarity.modules.visual.cosmetics.aura.AuraIcosphereRenderer;
import need.clarity.modules.visual.cosmetics.aura.AuraOrbitStyle;
import need.clarity.modules.visual.cosmetics.aura.AuraRippleSample;
import need.clarity.render.worldfx.ShapeFx;
import need.clarity.util.ClarityRenderUtils;
import need.clarity.util.ClarityRenderUtils$CosmeticBatch;
import need.clarity.util.ThemeColors;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public class Aura extends ModuleBase {
   public static Aura a;
   private final WorldRenderEvent$Listener g = this::a;
   private boolean h = false;
   private final long i = System.nanoTime();
   private long j = 0L;
   private double k = 0.0;
   private double l = 0.0;
   private long m = 0L;
   private double n = 0.0;
   private double o = 0.0;
   private double p = 0.0;
   private static final int q = 4;
   private static final double r = 8.0;
   private final List<double[]> s;
   private int t;
   static final String b = "Orbiting";
   static final String c = "Energy Sphere";
   static final String d = "Lightning Arcs";
   static final String e = "Ground Runes";
   static final String f = "Elemental";

   private String a() {
      String var4 = this.getSetting("Mode", "");
      if (ShapeFx.auraStyle(var4) >= 0) {
         return var4;
      } else if ("Orbiting".equals(var4)
         || "Energy Sphere".equals(var4)
         || "Lightning Arcs".equals(var4)
         || "Ground Runes".equals(var4)
         || "Elemental".equals(var4)) {
         return var4;
      } else if (this.getSetting("Energy Sphere", false)) {
         return "Energy Sphere";
      } else {
         return this.getSetting("Lightning Arcs", false) ? "Lightning Arcs" : "Orbiting";
      }
   }

   public Aura() {
      super("Aura", "Visual");
      java.util.ArrayList var39 = new java.util.ArrayList();
      this.s = var39;
      this.t = 0;
      a = this;
      if (this.isEnabled()) {
         this.b();
      }
   }

   @Override
   public void onEnable() {
      this.b();
   }

   @Override
   public void onDisable() {
      this.c();
      this.j = 0L;
      this.s.clear();
      this.t = 0;
      this.m = 0L;
      this.p = 0.0;
   }

   private void b() {
      if (!this.h) {
         this.h = true;
         WorldRenderEvent.register(this.g);
      }
   }

   private void c() {
      if (this.h) {
         this.h = false;
         WorldRenderEvent.unregister(this.g);
      }
   }

   private void a(PoseStack var1, float var2) {
      if (this.isEnabled()) {
         Minecraft var25 = Minecraft.getInstance();
         if (var25 != null && var25.level != null && var25.player != null) {
            LocalPlayer var26 = var25.player;
            double var27 = (System.nanoTime() - this.i) / 1.0E9;
            this.a(var25, var26, var27);
            this.a(var26, var2);
            boolean var94;
            if (var25.options.getCameraType().isFirstPerson() && !Freecam.isActive()) {
               var94 = true;
            } else {
               var94 = false;
            }

            if (!var94 || !this.getSetting("Hide In First Person", false)) {
               String var30 = this.a();
               boolean var31 = "Orbiting".equals(var30);
               boolean var32 = "Energy Sphere".equals(var30);
               boolean var33 = "Lightning Arcs".equals(var30);
               boolean var34 = "Ground Runes".equals(var30);
               boolean var35 = "Elemental".equals(var30);
               AuraOrbitStyle var36 = need.clarity.modules.visual.cosmetics.aura.AuraOrbitStyle.a(this.getSetting("Orbit Style", "Shards"));
               AuraElement var37 = need.clarity.modules.visual.cosmetics.aura.AuraElement.a(this.getSetting("Element", "Flame"));
               float var38 = this.getSetting("Scale", 1.0F);
               float var39 = a(this.getSetting("Opacity", 1.0F));
               float var40 = this.getSetting("Height", 0.0F);
               float var41 = this.getSetting("Speed", 0.25F);
               boolean var42 = this.getSetting("Animate", true);
               boolean var43 = this.getSetting("Through Walls", false);
               int var44 = ThemeColors.resolveRgb(this.getSetting("Color", ""), -9443329, false) & 16777215;
               int var45 = ThemeColors.resolveRgb(this.getSetting("Second Color", ""), -5936129, true) & 16777215;
               if (var35 && this.getSetting("Natural Colors", true)) {
                  var44 = var37.g;
                  var45 = var37.h;
               }

               long var46 = System.nanoTime();
               double var253;
               if (this.j == 0L) {
                  var253 = 0.0;
               } else {
                  var253 = Math.min(0.1, (var46 - this.j) / 1.0E9);
               }

               this.j = var46;
               need.clarity.modules.visual.cosmetics.aura.AuraMotionParameters var50 = need.clarity.modules.visual.cosmetics.aura.AuraOrbitMath.a(
                  this.p, this.getSetting("Speed Reaction", 1.0F).floatValue()
               );
               if (var42) {
                  double var283 = this.k + var253 * var41 * var50.c();
                  this.k = var283;
                  if (this.k > 10000.0 || this.k < -10000.0) {
                     double var287 = this.k % 1.0;
                     this.k = var287;
                  }

                  double var291 = this.l + var253 * var50.d();
                  this.l = var291;
                  if (this.l > 100000.0) {
                     double var295 = this.l % 3600.0;
                     this.l = var295;
                  }
               }

               int var372 = this.getSetting("Count", 5);
               double var437 = this.getSetting("Radius", 1.0F).floatValue() * var50.e();
               double var530 = this.k;
               double var584 = var41;
               AuraOrbitSettings var192 = new AuraOrbitSettings(var372, var437, var530, var584);
               double var52 = var26.xOld + (var26.getX() - var26.xOld) * var2;
               double var54 = var26.yOld + (var26.getY() - var26.yOld) * var2;
               double var56 = var26.zOld + (var26.getZ() - var26.zOld) * var2;
               float var10000 = Mth.rotLerp(var2, var26.yBodyRotO, var26.yBodyRot);
               float var59 = Mth.rotLerp(var2, var26.yHeadRotO, var26.yHeadRot);
               float var60 = Mth.lerp(var2, var26.xRotO, var26.getXRot());
               Pose var61 = var26.getPose();
               double var607 = var10000;
               double var623 = var59;
               double var634 = var60;
               double var641 = var26.getBbHeight();
               boolean var649;
               if (var61 == Pose.CROUCHING) {
                  var649 = true;
               } else {
                  var649 = false;
               }

               boolean var653;
               if (var61 == Pose.SWIMMING) {
                  var653 = true;
               } else {
                  var653 = false;
               }

               boolean var655;
               if (var61 == Pose.FALL_FLYING) {
                  var655 = true;
               } else {
                  var655 = false;
               }

               double var656 = 1.0;
               need.clarity.modules.visual.cosmetics.CosmeticEntityPose var216 = new need.clarity.modules.visual.cosmetics.CosmeticEntityPose(
                  var52, var54, var56, var607, var623, var634, var641, var649, var653, var655, var656
               );
               int var63 = ShapeFx.auraStyle(var30);
               if (var63 >= 0) {
                  ShapeFx.aura(
                     var63,
                     var52,
                     var54 + var40,
                     var56,
                     var26.getBbHeight(),
                     var38 * (float)var50.e(),
                     this.getSetting("Radius", 1.0F),
                     this.getSetting("Count", 5),
                     ShapeFx.rgb(var44),
                     ShapeFx.rgb(var45),
                     var39,
                     (float)(this.l % 3600.0),
                     var43
                  );
               } else {
                  CosmeticAnchor var255;
                  if (!var34 && !var35) {
                     var255 = CosmeticAnchor.d;
                  } else {
                     var255 = CosmeticAnchor.c;
                  }

                  need.clarity.modules.visual.cosmetics.CosmeticTransform var65 = var255.a(var216).b(0.0, var40, 0.0);
                  byte var658;
                  if (Chams.instance != null && Chams.instance.isEnabled() && Chams.throughWalls() && !Chams.hideSelf()) {
                     var658 = 2;
                  } else {
                     byte var256;
                     if (var43) {
                        var256 = 1;
                     } else {
                        var256 = 0;
                     }

                     var658 = var256;
                  }

                  ClarityRenderUtils$CosmeticBatch var66 = ClarityRenderUtils.beginCosmetics(var1, var658);
                  double var535 = var39;
                  double var587 = this.l;
                  need.clarity.modules.visual.cosmetics.CosmeticRenderContext var233 = new need.clarity.modules.visual.cosmetics.CosmeticRenderContext(var66, var44, var45, var535, var587, var42);
                  Vec3 var68 = ClarityRenderUtils.getCameraPos();
                  double[] var308 = new double[3];
                  double var490 = var68.x;
                  var308[0] = var490;
                  double var493 = var68.y;
                  var308[1] = var493;
                  double var496 = var68.z;
                  var308[2] = var496;
                  var233.f = var308;
                  var233.a(var65, var38);
                  if (var31) {
                     var36.a(var192).a(var233);
                  } else if (var32) {
                     double var412 = this.getSetting("Sphere Radius", 1.2F).floatValue();
                     byte var515;
                     if ("Low".equalsIgnoreCase(this.getSetting("Sphere Detail", "High"))) {
                        var515 = 2;
                     } else {
                        var515 = 3;
                     }

                     List var564;
                     if (this.getSetting("Hit Ripple", true)) {
                        var564 = this.a(var65, var27);
                     } else {
                        var564 = List.of();
                     }

                     need.clarity.modules.visual.cosmetics.aura.AuraIcosphereSettings var249 = new need.clarity.modules.visual.cosmetics.aura.AuraIcosphereSettings(
                        var412, var515, var564
                     );
                     AuraIcosphereRenderer var250 = new AuraIcosphereRenderer(var249);
                     var250.a(var233);
                  } else if (var33) {
                     int var510 = this.getSetting("Arc Count", 6);
                     double var554 = this.getSetting("Arc Reach", 1.2F).floatValue() * var50.f();
                     double var598 = this.getSetting("Crackle Rate", 20).intValue();
                     need.clarity.modules.visual.cosmetics.aura.AuraParticleSettings var407 = new need.clarity.modules.visual.cosmetics.aura.AuraParticleSettings(var510, var554, var598, 600);
                     need.clarity.modules.visual.cosmetics.aura.AuraParticleOrbitRenderer var248 = new need.clarity.modules.visual.cosmetics.aura.AuraParticleOrbitRenderer(var407);
                     var248.a(var233);
                  } else if (var34) {
                     double var504 = this.getSetting("Circle Radius", 1.5F).floatValue() * var50.e();
                     double var576 = this.k;
                     AuraCircleSettings var406 = new AuraCircleSettings(var504, var576);
                     AuraCircleRenderer var244 = new AuraCircleRenderer(var406);
                     var244.a(var233);
                  } else if (var35) {
                     double var452 = this.getSetting("Radius", 1.0F).floatValue() * var50.e();
                     double var545 = var26.getBbHeight();
                     AuraElementSettings var313 = new AuraElementSettings(var452, var545);
                     var37.a(var313).a(var233);
                  }

                  var66.end();
               }
            }
         }
      }
   }

   private void a(Player var1, float var2) {
      long var12 = System.nanoTime();
      double var14 = var1.xOld + (var1.getX() - var1.xOld) * var2;
      double var16 = var1.zOld + (var1.getZ() - var1.zOld) * var2;
      double var69;
      if (this.m == 0L) {
         var69 = 0.0;
      } else {
         var69 = (var12 - this.m) / 1.0E9;
      }

      if (this.m == 0L || !(var69 < 0.002)) {
         if (this.m != 0L && var69 <= 0.25) {
            double var20 = Math.hypot(var14 - this.n, var16 - this.o);
            if (var20 <= 10.0) {
               this.p = need.clarity.modules.visual.cosmetics.aura.AuraOrbitMath.a(this.p, need.clarity.modules.visual.cosmetics.aura.AuraOrbitMath.a(var20 / var69), var69);
            }
         }

         this.n = var14;
         this.o = var16;
         this.m = var12;
      }
   }

   private void a(Minecraft var1, Player var2, double var3) {
      this.s.removeIf(var2x -> {
         boolean var10;
         if (var3 - var2x[3] > 1.3) {
            var10 = true;
         } else {
            var10 = false;
         }

         return var10;
      });
      int var14 = var2.hurtTime;
      boolean var48;
      if (var14 > this.t && var14 > 0) {
         var48 = true;
      } else {
         var48 = false;
      }

      this.t = var14;
      if (var48 && "Energy Sphere".equals(this.a()) && this.getSetting("Hit Ripple", true)) {
         double var16 = var2.getX();
         double var18 = var2.getY() + var2.getBbHeight() * 0.5;
         double var20 = var2.getZ();
         double var22 = 64.0;
         double var24 = 0.0;
         double var26 = 0.0;
         double var28 = 0.0;
         boolean var30 = false;

         for (Entity var32 : var1.level.entitiesForRendering()) {
            if (var32 != var2 && var32 instanceof LivingEntity var33 && !var33.isRemoved()) {
               double var34 = var33.getX() - var16;
               double var36 = var33.getY() + var33.getBbHeight() * 0.5 - var18;
               double var38 = var33.getZ() - var20;
               double var40 = var34 * var34 + var36 * var36 + var38 * var38;
               if (var40 < var22 && var40 > 1.0E-6) {
                  var22 = var40;
                  var24 = var34;
                  var26 = var36;
                  var28 = var38;
                  var30 = true;
               }
            }
         }

         if (!var30) {
            double var257 = Math.toRadians(var2.yBodyRot);
            var24 = -Math.sin(var257);
            var26 = 0.25;
            var28 = Math.cos(var257);
         }

         double var259 = Math.sqrt(var24 * var24 + var26 * var26 + var28 * var28);
         if (this.s.size() >= 4) {
            this.s.remove(0);
         }

         double[] var182 = new double[4];
         double var241 = var24 / var259;
         var182[0] = var241;
         double var245 = var26 / var259;
         var182[1] = var245;
         double var249 = var28 / var259;
         var182[2] = var249;
         var182[3] = var3;
         this.s.add(var182);
      }
   }

   private List<AuraRippleSample> a(need.clarity.modules.visual.cosmetics.CosmeticTransform var1, double var2) {
      int var32 = this.s.size();
      java.util.ArrayList var4 = new java.util.ArrayList(var32);
      java.util.ArrayList var16 = var4;

      for (double[] var18 : this.s) {
         double var39 = var18[0] * var1.d + var18[1] * var1.e + var18[2] * var1.f;
         double var60 = var18[0] * var1.g + var18[1] * var1.h + var18[2] * var1.i;
         double var89 = var18[0] * var1.j + var18[1] * var1.k + var18[2] * var1.l;
         double var113 = var2 - var18[3];
         AuraRippleSample var30 = new AuraRippleSample(var39, var60, var89, var113);
         var16.add(var30);
      }

      return var16;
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
