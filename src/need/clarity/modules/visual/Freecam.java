package need.clarity.modules.visual;

import need.clarity.PerFrameEvents;
import need.clarity.api.Bus;
import need.clarity.api.IFreecam;
import need.clarity.modules.ModuleBase;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;

public class Freecam extends ModuleBase {
   private static Freecam d;
   public static volatile Vec3 a = Vec3.ZERO;
   public static volatile float b = 0.0F;
   public static volatile float c = 0.0F;
   private static volatile Vec3 e = Vec3.ZERO;
   private static volatile float f = 0.0F;
   private static volatile float g = 0.0F;
   static volatile boolean h = false;
   private long i = -1L;
   private ClientLevel j;
   private LocalPlayer k;
   private final Runnable l = this::k;

   public Freecam() {
      super("Freecam", "Visual");
      d = this;
      FreecamApiAdapter var12 = new FreecamApiAdapter();
      Bus.register(IFreecam.class, var12);
   }

   public static boolean a() {
      return h;
   }

   public static Vec3 b() {
      return a;
   }

   public static Vec3 c() {
      return e;
   }

   public static float d() {
      return f;
   }

   public static float e() {
      return g;
   }

   private static Freecam j() {
      return d;
   }

   public static boolean f() {
      Freecam var3 = j();
      boolean var9;
      if (var3 != null && !var3.getSetting("Freeze Player", true)) {
         var9 = false;
      } else {
         var9 = true;
      }

      return var9;
   }

   public static boolean g() {
      Freecam var3 = j();
      boolean var9;
      if (var3 != null && !var3.getSetting("No Clip", true)) {
         var9 = false;
      } else {
         var9 = true;
      }

      return var9;
   }

   public static float h() {
      Freecam var3 = j();
      float var8;
      if (var3 == null) {
         var8 = 5.0F;
      } else {
         var8 = var3.getSetting("Speed", 5.0F);
      }

      return var8;
   }

   public static float i() {
      Freecam var3 = j();
      float var5;
      if (var3 == null) {
         var5 = 5.0F;
      } else {
         var5 = var3.getSetting("Vertical Speed", 5.0F);
      }

      return var5;
   }

   @Override
   public void onEnable() {
      Minecraft var3 = Minecraft.getInstance();
      if (var3.player != null && var3.level != null) {
         this.a(var3);
      }
   }

   @Override
   public void onDisable() {
      h = false;
      this.i = -1L;
      this.j = null;
      this.k = null;
      PerFrameEvents.unregister(this.l);
      Minecraft var4 = Minecraft.getInstance();
      if (var4.player != null) {
         var4.player.setDeltaMovement(Vec3.ZERO);
         var4.player.resetFallDistance();
         var4.player.setYRot(f);
         var4.player.setXRot(g);
         var4.player.yRotO = f;
         var4.player.xRotO = g;
      }
   }

   @Override
   public void onTick() {
      Minecraft var5 = Minecraft.getInstance();
      if (var5.player != null && var5.level != null) {
         if (!h) {
            this.a(var5);
         } else if (var5.player == this.k && var5.level == this.j) {
            if (var5.player.isRemoved() || var5.player.isDeadOrDying()) {
               this.setEnabled(false);
            } else if (f()) {
               var5.player.setDeltaMovement(Vec3.ZERO);
               var5.player.resetFallDistance();
               var5.player.setYRot(f);
               var5.player.setXRot(g);
               var5.player.yRotO = f;
               var5.player.xRotO = g;
               if (!var5.player.isPassenger()) {
                  var5.player.setPos(e.x, e.y, e.z);
               }
            }
         } else {
            this.setEnabled(false);
         }
      } else {
         if (h) {
            this.setEnabled(false);
         }
      }
   }

   private void a(Minecraft var1) {
      if (!h) {
         a = var1.player.getEyePosition(1.0F);
         e = var1.player.position();
         f = var1.player.getYRot();
         g = var1.player.getXRot();
         b = f;
         c = g;
         h = true;
         this.i = System.nanoTime();
         this.j = var1.level;
         this.k = var1.player;
         if (f()) {
            var1.player.setDeltaMovement(Vec3.ZERO);
            var1.player.resetFallDistance();
            var1.player.setPos(e.x, e.y, e.z);
         }

         PerFrameEvents.register(this.l);
      }
   }

   private void k() {
      if (h) {
         Minecraft var9 = Minecraft.getInstance();
         if (var9.player != null && var9.level != null) {
            long var10 = System.nanoTime();
            double var12 = (var10 - this.i) / 1.0E9;
            this.i = var10;
            if (!(var12 <= 0.0)) {
               if (var12 > 0.1) {
                  var12 = 0.1;
               }

               if (var9.screen == null && !var9.isPaused()) {
                  boolean var14 = var9.options.keyUp.isDown();
                  boolean var15 = var9.options.keyDown.isDown();
                  boolean var16 = var9.options.keyLeft.isDown();
                  boolean var17 = var9.options.keyRight.isDown();
                  boolean var18 = var9.options.keyJump.isDown();
                  boolean var19 = var9.options.keyShift.isDown();
                  boolean var20 = var9.options.keySprint.isDown();
                  if (var14 || var15 || var16 || var17 || var18 || var19) {
                     double var21 = h() * 2.0 * var12;
                     double var23 = i() * 2.0 * var12;
                     if (var20) {
                        var21 *= 2.0;
                     }

                     double var25 = Math.toRadians(b);
                     double var27 = Math.sin(var25);
                     double var29 = Math.cos(var25);
                     double var31 = -var27;
                     double var35 = -var29;
                     double var37 = -var27;
                     double var39 = 0.0;
                     double var41 = 0.0;
                     double var43 = 0.0;
                     if (var14) {
                        var39 += var31;
                        var43 += var29;
                     }

                     if (var15) {
                        var39 -= var31;
                        var43 -= var29;
                     }

                     if (var16) {
                        var39 -= var35;
                        var43 -= var37;
                     }

                     if (var17) {
                        var39 += var35;
                        var43 += var37;
                     }

                     double var45 = Math.sqrt(var39 * var39 + var43 * var43);
                     if (var45 > 1.0) {
                        var39 /= var45;
                        var43 /= var45;
                     }

                     double var301 = var39 * var21;
                     double var303 = var43 * var21;
                     if (var18) {
                        var41 += var23;
                     }

                     if (var19) {
                        var41 -= var23;
                     }

                     Vec3 var235 = new Vec3(var301, var41, var303);
                     Vec3 var238;
                     if (g()) {
                        var238 = a.add(var235);
                     } else {
                        var238 = a(var9, a, var235);
                     }

                     a = var238;
                  }
               }
            }
         }
      }
   }

   private static Vec3 a(Minecraft var0, Vec3 var1, Vec3 var2) {
      double var23 = var2.x;
      double var7 = 0.0;
      double var9 = 0.0;
      Vec3 var5 = new Vec3(var23, var7, var9);
      Vec3 var39 = b(var0, var1, var5);
      double var25 = 0.0;
      double var30 = var2.y;
      double var34 = 0.0;
      Vec3 var21 = new Vec3(var25, var30, var34);
      Vec3 var40 = b(var0, var39, var21);
      double var27 = 0.0;
      double var32 = 0.0;
      double var37 = var2.z;
      Vec3 var22 = new Vec3(var27, var32, var37);
      return b(var0, var40, var22);
   }

   private static Vec3 b(Minecraft var0, Vec3 var1, Vec3 var2) {
      if (var2.lengthSqr() < 1.0E-8) {
         return var1;
      } else {
         Vec3 var12 = var1.add(var2);
         ClientLevel var10000 = var0.level;
         Block var9 = Block.COLLIDER;
         Fluid var10 = Fluid.NONE;
         LocalPlayer var38 = var0.player;
         ClipContext var32 = new ClipContext(var1, var12, var9, var10, var38);
         BlockHitResult var13 = var10000.clip(var32);
         if (var13.getType() == Type.MISS) {
            return var12;
         } else {
            Vec3 var39 = var2.normalize();
            Vec3 var29 = var13.getLocation();
            Vec3 var35 = var39.scale(0.01);
            return var29.subtract(var35);
         }
      }
   }
}
