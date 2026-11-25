package need.clarity.modules.visual;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.List;
import java.util.Random;
import need.clarity.EventStartAttack;
import need.clarity.PerAttackEvents;
import need.clarity.WorldRenderEvent;
import need.clarity.WorldRenderEvent$Listener;
import need.clarity.modules.ModuleBase;
import need.clarity.render.ImageParticles;
import need.clarity.render.worldfx.GpuFx;
import need.clarity.render.worldfx.ShapeFx;
import need.clarity.util.ClarityRenderUtils;
import need.clarity.util.ThemeColors;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import need.clarity.util.OpaqueControlFlow;

public class HitParticles extends ModuleBase {
   private final Random a;
   private final List<HitParticleOrigin> b;
   private final WorldRenderEvent$Listener c;
   private boolean d;

   public HitParticles() {
      super("Hit Particles", "Visual");
      Random var13 = new Random();
      this.a = var13;
      java.util.ArrayList var14 = new java.util.ArrayList();
      this.b = var14;
      this.c = this::a;
      this.d = false;
      PerAttackEvents.register(this::a);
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
   }

   private void a() {
      if (!this.d) {
         this.d = true;
         WorldRenderEvent.register(this.c);
      }
   }

   private void b() {
      if (this.d) {
         this.d = false;
         WorldRenderEvent.unregister(this.c);
      }
   }

   private void a(EventStartAttack var1) {
      if (this.isEnabled()) {
         Entity var25 = var1.getTarget();
         if (var25 != null) {
            Minecraft var26 = Minecraft.getInstance();
            if (var26.level != null) {
               String var27 = this.getSetting("Particle", "Crit");
               int var28 = GpuFx.hitStyle(var27);
               if (var28 >= 0) {
                  float var29 = this.getSetting("Spread", 0.3F);
                  GpuFx.addBurst(var28, var25.getX(), var25.getY() + var25.getBbHeight() * 0.5, var25.getZ(), 0.55F + var29);
                  if (this.getSetting("Ring", false)) {
                     List var428 = this.b;
                     double var358 = var25.getX();
                     double var376 = var25.getY();
                     double var391 = var25.getZ();
                     Vec3 var326 = new Vec3(var358, var376, var391);
                     long var335 = System.nanoTime();
                     HitParticleOrigin var226 = new HitParticleOrigin(var326, var335);
                     var428.add(var226);
                  }
               } else {
                  int var427 = this.getSetting("Count", 10);
                  float var30 = this.getSetting("Spread", 0.3F);
                  float var31 = Math.max(0.5F, Math.min(3.0F, this.getSetting("Size", 1.0F)));
                  int var32 = ThemeColors.resolveRgb(this.getSetting("Colour", "#FF0000"), 16711680, false);
                  String var33 = this.getSetting("Second Particle", "None");
                  String var34 = ImageParticles.textureFor(var27);
                  String var35 = ImageParticles.textureFor(var33);
                  ParticleOptions var219;
                  if (var34 == null) {
                     var219 = a(var27, var32, var31);
                  } else {
                     var219 = null;
                  }

                  ParticleOptions var36 = var219;
                  if (var34 != null || var219 != null) {
                     ParticleOptions var218;
                     if (var35 == null) {
                        var218 = a(var33, var32, var31);
                     } else {
                        var218 = null;
                     }

                     ParticleOptions var37 = var218;
                     boolean var220;
                     if (var35 == null && var218 == null) {
                        var220 = false;
                     } else {
                        var220 = true;
                     }

                     boolean var38 = var220;
                     int var39 = ThemeColors.resolveRgb(this.getSetting("Image Colour", "#FFFFFF"), 16777215, false) & 16777215;
                     double var40 = var25.getX();
                     double var42 = var25.getY() + var25.getBbHeight() * 0.5;
                     double var44 = var25.getZ();
                     double var46 = (var30 + 0.2) * var31;

                     for (int var48 = 0; var48 < var427; var48++) {
                        double var49 = (this.a.nextDouble() - 0.5) * var30 * 2.0;
                        double var51 = (this.a.nextDouble() - 0.5) * var30 * 2.0;
                        double var53 = (this.a.nextDouble() - 0.5) * var30 * 2.0;
                        double var55 = (this.a.nextDouble() - 0.5) * 0.3 * var46;
                        double var57 = this.a.nextDouble() * 0.2 * var46;
                        double var59 = (this.a.nextDouble() - 0.5) * 0.3 * var46;
                        boolean var200;
                        if (var38 && (var48 & 1) == 1) {
                           var200 = true;
                        } else {
                           var200 = false;
                        }

                        String var202;
                        if (var200) {
                           var202 = var35;
                        } else {
                           var202 = var34;
                        }

                        if (var202 != null) {
                           ImageParticles.spawn(
                              var202,
                              var40 + var49,
                              var42 + var51,
                              var44 + var53,
                              var55 * 20.0,
                              var57 * 20.0 + 0.4,
                              var59 * 20.0,
                              0.45F + this.a.nextFloat() * 0.35F,
                              0.22F * var31 * (0.7F + this.a.nextFloat() * 0.6F),
                              3.0F,
                              var39,
                              false
                           );
                        } else {
                           ParticleOptions var217;
                           if (var200) {
                              var217 = var37;
                           } else {
                              var217 = var36;
                           }

                           ClientLevel var206 = var26.level;
                           double var316 = var40 + var49;
                           double var345 = var42 + var51;
                           double var371 = var44 + var53;
                           var206.addParticle(var217, var316, var345, var371, var55, var57, var59);
                        }
                     }

                     if (this.getSetting("Ring", false)) {
                        List var10000 = this.b;
                        double var367 = var25.getX();
                        double var385 = var25.getY();
                        double var402 = var25.getZ();
                        Vec3 var334 = new Vec3(var367, var385, var402);
                        long var347 = System.nanoTime();
                        HitParticleOrigin var246 = new HitParticleOrigin(var334, var347);
                        var10000.add(var246);
                     }
                  }
               }
            }
         }
      }
   }

   private void a(PoseStack var1, float var2) {
      if (this.isEnabled()) {
         if (GpuFx.hasBursts()) {
            int var12 = GpuFx.hitStyle(this.getSetting("Particle", "Crit"));
            if (var12 >= 0) {
               int var10000 = ThemeColors.resolveRgb(this.getSetting("Colour", "#FF0000"), 16711680, false) & 16777215;
               int var14 = ThemeColors.resolveRgb(this.getSetting("Second Colour", "#FFD36B"), 16765803, true) & 16777215;
               int var127 = this.getSetting("Count", 10) * 2;
               float var151 = Math.max(0.5F, Math.min(3.0F, this.getSetting("Size", 1.0F)));
               float[] var184 = ShapeFx.rgb(var10000);
               float[] var191 = ShapeFx.rgb(var14);
               boolean var198 = this.getSetting("Natural Colors", true);
               boolean var205 = this.getSetting("Through Walls", false);
               GpuFx.renderBursts(var12, var127, var151, var184, var191, var198, var205);
            }
         }

         if (!this.b.isEmpty()) {
            double var210 = this.getSetting("Ring TTL", 0.6F).floatValue();
            double var212 = this.getSetting("Ring Speed", 7.0F).floatValue();
            double var15 = this.getSetting("Ring Radius", 2.5F).floatValue();
            int var17 = this.getSetting("Ring Points", 40);
            boolean var18 = this.getSetting("Ring Through Walls", true);
            int var19 = ThemeColors.resolveRgb(this.getSetting("Ring Color", ""), -50373, false);
            long var20 = System.nanoTime();
            this.b.removeIf(var4 -> {
               boolean var15x;
               if ((var20 - var4.d()) / 1.0E9 > var210) {
                  var15x = true;
               } else {
                  var15x = false;
               }

               return var15x;
            });

            for (HitParticleOrigin var23 : this.b) {
               double var169 = (var20 - var23.d()) / 1.0E9;
               double var26 = var212 * var169;
               if (!(var26 > var15)) {
                  int var214 = Math.round((float)(1.0 - var26 / var15) * 220.0F) << 24 | var19 & 16777215;
                  Vec3 var143 = var23.c();
                  int var194 = var214;
                  ClarityRenderUtils.drawGroundRing(var1, var143, var26, var194, var18, var17);
               }
            }
         }
      }
   }

   private static ParticleOptions a(String var0, int var1, float var2) {
      if (var0 != null && !"None".equalsIgnoreCase(var0)) {
         byte var8 = -1;
         int var98 = var0.hashCode() ^ 1979135779;
         switch (OpaqueControlFlow.transformSwitchKey(var98)) {
            case 5076573:
               if (var0.equals("Snowflake")) {
                  var8 = 10;
               }
               break;
            case 71790844:
               if (var0.equals("Note")) {
                  var8 = 12;
               }
               break;
            case 71915664:
               if (var0.equals("Lava")) {
                  var8 = 9;
               }
               break;
            case 72397267:
               if (var0.equals("Crit")) {
                  var8 = 14;
               }
               break;
            case 72470421:
               if (var0.equals("Dust")) {
                  var8 = 13;
               }
               break;
            case 80356045:
               if (var0.equals("Cloud")) {
                  var8 = 7;
               }
               break;
            case 85891721:
               if (var0.equals("Soul Flame")) {
                  var8 = 3;
               }
               break;
            case 96141203:
               if (var0.equals("Enchant")) {
                  var8 = 1;
               }
               break;
            case 109573267:
               if (var0.equals("Enchanted")) {
                  var8 = 0;
               }
               break;
            case 114445944:
               if (var0.equals("Electric")) {
                  var8 = 8;
               }
               break;
            case 188160543:
               if (var0.equals("Totem")) {
                  var8 = 11;
               }
               break;
            case 190115010:
               if (var0.equals("Smoke")) {
                  var8 = 5;
               }
               break;
            case 210053960:
               if (var0.equals("Heart")) {
                  var8 = 4;
               }
               break;
            case 215458342:
               if (var0.equals("Flame")) {
                  var8 = 2;
               }
               break;
            case 261054632:
               if (var0.equals("Large Smoke")) {
                  var8 = 6;
               }
         }

         var98 = var8 ^ 860150243;
         switch (OpaqueControlFlow.transformSwitchKey(var98)) {
            case 55924065:
               return ParticleTypes.ENCHANT;
            case 55924067:
               return ParticleTypes.ENCHANTED_HIT;
            case 55924070:
               return ParticleTypes.SOUL_FIRE_FLAME;
            case 55924071:
               return ParticleTypes.FLAME;
            case 55924073:
               return ParticleTypes.SMOKE;
            case 55924075:
               return ParticleTypes.HEART;
            case 55924077:
               return ParticleTypes.CLOUD;
            case 55924079:
               return ParticleTypes.LARGE_SMOKE;
            case 55924081:
               return ParticleTypes.LAVA;
            case 55924083:
               return ParticleTypes.ELECTRIC_SPARK;
            case 55924085:
               return ParticleTypes.TOTEM_OF_UNDYING;
            case 55924087:
               return ParticleTypes.SNOWFLAKE;
            case 55924089:
               int var92 = var1 & 16777215;
               return new DustParticleOptions(var92, var2);
            case 55924091:
               return ParticleTypes.NOTE;
            default:
               return ParticleTypes.CRIT;
         }
      } else {
         return null;
      }
   }
}
