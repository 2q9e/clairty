package need.clarity.modules.combat;

import java.lang.reflect.Field;
import java.util.List;
import java.util.function.Predicate;
import need.clarity.PerFrameEvents;
import need.clarity.mixin.KeyMappingAccessor;
import need.clarity.modules.ModuleBase;
import need.clarity.util.InventoryHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RespawnAnchorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import org.lwjgl.glfw.GLFW;
import need.clarity.util.OpaqueControlFlow;

public class AutoAnchor extends ModuleBase {
   private static final int a = 4;
   private static final float b = 2.0F;
   private static final float c = 5.0F;
   private AutoAnchorPhase phase = AutoAnchorPhase.IDLE;
   private BlockPos e = null;
   private BlockPos f = null;
   private int g = -1;
   private int h = 0;
   private int i = -1;
   private float j = 0.0F;
   private float k = 0.0F;
   private float l = 0.0F;
   private float m = 0.0F;
   private float n = 0.0F;
   private float o = 0.0F;
   private boolean p = false;
   private static final Field q = a();

   private static Field a() {
      try {
         Field var2 = Minecraft.class.getDeclaredField("rightClickDelay");
         var2.setAccessible(true);
         return var2;
      } catch (NoSuchFieldException var6) {
         return null;
      }
   }

   public AutoAnchor() {
      super("Auto Anchor", "Combat");
      PerFrameEvents.register(this::b);
   }

   private void b() {
      if (this.isEnabled()) {
         if (this.c()) {
            Minecraft var5 = Minecraft.getInstance();
            if (var5.player != null) {
               switch (OpaqueControlFlow.transformSwitchKey(this.phase.ordinal() ^ 450039630)) {
                  case 66647872:
                  case 66647882:
                  case 66647920:
                  case 66647926:
                     AimAssist.setSilentRotation(this.j, this.k);
                     break;
                  case 66647876:
                  case 66647878:
                  case 66647884:
                  case 66647900:
                  case 66647922:
                     if (this.e != null) {
                        Direction var10000 = this.b(var5, this.e);
                        Vec3 var26 = var5.player.getEyePosition();
                        BlockPos var35 = this.e;
                        Direction var46 = var10000;
                        Vec3 var36 = b(var35, var46);
                        float[] var8 = a(var26, var36);
                        this.l = var8[0];
                        this.m = var8[1];
                     }

                     AimAssist.setSilentRotation(this.l, this.m);
               }
            }
         }
      }
   }

   @Override
   public void onDisable() {
      Minecraft var2 = Minecraft.getInstance();
      this.v(var2);
      this.d();
      this.e();
   }

   @Override
   public void onTick() {
      Minecraft var4 = Minecraft.getInstance();
      if (this.isEnabled()) {
         if (var4.player != null && var4.level != null && var4.gameMode != null) {
            if (var4.screen == null) {
               String var10000 = this.getSetting("Aim Mode", "None");
               String var19 = "Silent";
               String var23 = var10000;
               if (var19.equals(var23)) {
                  this.h(var4);
               } else {
                  this.a(var4);
               }
            }
         }
      }
   }

   private void a(Minecraft var1) {
      boolean var4 = var1.options.keyUse.isDown();
      if (this.phase == AutoAnchorPhase.DONE) {
         this.t(var1);
         if (!var4) {
            this.d();
            this.e();
         }
      } else if (!var4 && this.phase != AutoAnchorPhase.IDLE) {
         this.v(var1);
         this.d();
         this.e();
      } else if (var4) {
         switch (OpaqueControlFlow.transformSwitchKey(this.phase.ordinal() ^ 297321771)) {
            case 39185477:
               this.e(var1);
               break;
            case 39185479:
               this.d(var1);
               break;
            case 39186353:
               this.g(var1);
               break;
            case 39186355:
               this.f(var1);
               break;
            case 39186361:
               this.c(var1);
               break;
            case 39186363:
               this.b(var1);
         }
      }
   }

   private void b(Minecraft var1) {
      String var6 = this.getSetting("Anchor Mode", "Normal");
      BlockHitResult var7 = this.u(var1);
      if (var7 != null) {
         BlockPos var8 = var7.getBlockPos();
         if (this.d(var1, var8)) {
            if (this.e(var1, var8) == 0) {
               int var9 = this.w(var1);
               if (var9 != -1) {
                  this.t(var1);
                  this.e = var8;
                  this.b(var1, var9);
                  if (var1.player.getMainHandItem().is(Items.GLOWSTONE)) {
                     if (!this.a(var1, var7).consumesAction()) {
                        this.v(var1);
                        this.e();
                     } else {
                        int var10000 = a(this.getSetting("Explode Delay", 0));
                        int var65 = var1.player.tickCount;
                        int var5 = var10000;
                        int var81 = Math.max(0, var5);
                        int var66 = var65 + var81;
                        this.h = var66;
                        if ("Safe".equals(var6)) {
                           if (!this.c(var1, var8) && this.a(var1, var8)) {
                              this.phase = AutoAnchorPhase.SAFE_ROTATE_TO_SIDE;
                           } else {
                              this.phase = AutoAnchorPhase.EXPLODE_WAIT;
                           }
                        } else {
                           this.phase = AutoAnchorPhase.EXPLODE_WAIT;
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private void c(Minecraft var1) {
      this.t(var1);
      if (var1.player.tickCount >= this.h) {
         if (this.e == null) {
            this.v(var1);
            this.e();
         } else if (!this.d(var1, this.e)) {
            this.v(var1);
            this.e();
         } else {
            BlockHitResult var5 = this.u(var1);
            if (var5 != null && var5.getBlockPos().equals(this.e)) {
               this.v(var1);
               if (!var1.player.getMainHandItem().is(Items.GLOWSTONE)) {
                  if (this.a(var1, var5).consumesAction()) {
                     this.phase = AutoAnchorPhase.DONE;
                  }
               }
            }
         }
      }
   }

   private void d(Minecraft var1) {
      this.t(var1);
      if (var1.player.tickCount >= this.h) {
         boolean var7 = this.c();
         float var8 = b(this.getSetting("Safe Rotation Speed", 10));
         float var54;
         if (var7) {
            var54 = AimAssist.getSilentServerYaw();
         } else {
            var54 = var1.player.getYRot();
         }

         float var51;
         if (var7) {
            var51 = AimAssist.getSilentServerPitch();
         } else {
            var51 = var1.player.getXRot();
         }

         float var11 = this.a(var54, this.j, var8);
         float var77 = this.k;
         float var12 = this.a(var51, var77, var8);
         this.n = var11;
         this.o = var12;
         this.a(var1, var11, var12, var7);
         boolean var13 = this.a(this.j, this.k, var11, var12);
         BlockHitResult var14 = this.u(var1);
         boolean var48;
         if (var14 == null || !var14.getBlockPos().relative(var14.getDirection()).equals(this.f) && !var14.getBlockPos().equals(this.f)) {
            var48 = false;
         } else {
            var48 = true;
         }

         if (var13 && var48) {
            this.phase = AutoAnchorPhase.SAFE_PLACE_GLOWSTONE;
         }
      }
   }

   private void e(Minecraft var1) {
      this.t(var1);
      boolean var10000 = this.c();
      float var56 = this.j;
      float var59 = this.k;
      boolean var6 = var10000;
      this.a(var1, var56, var59, var6);
      BlockHitResult var8 = this.u(var1);
      if (var8 != null && (var8.getBlockPos().relative(var8.getDirection()).equals(this.f) || var8.getBlockPos().equals(this.f))) {
         if (!var1.player.getMainHandItem().is(Items.GLOWSTONE)) {
            int var60 = this.w(var1);
            if (var60 == -1) {
               this.v(var1);
               this.d();
               this.e();
            } else {
               this.b(var1, var60);
            }
         } else if (this.a(var1, var8).consumesAction()) {
            this.phase = AutoAnchorPhase.SAFE_ROTATE_TO_ANCHOR;
         }
      } else {
         this.phase = AutoAnchorPhase.SAFE_ROTATE_TO_SIDE;
      }
   }

   private void f(Minecraft var1) {
      this.t(var1);
      if (this.e != null) {
         Direction var10000 = this.b(var1, this.e);
         Vec3 var23 = var1.player.getEyePosition();
         BlockPos var61 = this.e;
         Direction var80 = var10000;
         Vec3 var62 = b(var61, var80);
         float[] var9 = a(var23, var62);
         this.l = var9[0];
         this.m = var9[1];
      }

      boolean var96 = this.c();
      float var97 = b(this.getSetting("Safe Rotation Speed", 10));
      float var57;
      if (var96) {
         var57 = AimAssist.getSilentServerYaw();
      } else {
         var57 = var1.player.getYRot();
      }

      float var38;
      if (var96) {
         var38 = AimAssist.getSilentServerPitch();
      } else {
         var38 = var1.player.getXRot();
      }

      float var11 = this.a(var57, this.l, var97);
      float var88 = this.m;
      float var12 = this.a(var38, var88, var97);
      this.n = var11;
      this.o = var12;
      this.a(var1, var11, var12, var96);
      boolean var13 = this.a(this.l, this.m, var11, var12);
      BlockHitResult var14 = this.u(var1);
      boolean var58;
      if (var14 != null && var14.getBlockPos().equals(this.e)) {
         var58 = true;
      } else {
         var58 = false;
      }

      if (var13 && var58) {
         this.phase = AutoAnchorPhase.SAFE_EXPLODE;
      }
   }

   private void g(Minecraft var1) {
      this.t(var1);
      if (this.e != null) {
         Direction var10000 = this.b(var1, this.e);
         Vec3 var17 = var1.player.getEyePosition();
         BlockPos var54 = this.e;
         Direction var73 = var10000;
         Vec3 var55 = b(var54, var73);
         float[] var9 = a(var17, var55);
         this.l = var9[0];
         this.m = var9[1];
      }

      boolean var84 = this.c();
      float var77 = this.l;
      float var81 = this.m;
      boolean var6 = var84;
      this.a(var1, var77, var81, var6);
      if (this.e == null) {
         this.v(var1);
         this.d();
         this.e();
      } else if (!this.d(var1, this.e)) {
         this.v(var1);
         this.d();
         this.e();
      } else {
         BlockHitResult var83 = this.u(var1);
         if (var83 != null && var83.getBlockPos().equals(this.e)) {
            this.v(var1);
            if (!var1.player.getMainHandItem().is(Items.GLOWSTONE)) {
               if (this.a(var1, var83).consumesAction()) {
                  this.d();
                  this.phase = AutoAnchorPhase.DONE;
               }
            }
         } else {
            this.phase = AutoAnchorPhase.SAFE_ROTATE_TO_ANCHOR;
         }
      }
   }

   private void h(Minecraft var1) {
      boolean var6 = a(var1, this.getSetting("Silent Bind", "None"));
      boolean var12;
      if (var6 && !this.p) {
         var12 = true;
      } else {
         var12 = false;
      }

      this.p = var6;
      if (this.phase == AutoAnchorPhase.IDLE && var12 && !this.i(var1)) {
         this.p = false;
      } else {
         switch (OpaqueControlFlow.transformSwitchKey(this.phase.ordinal() ^ 706009887)) {
            case 25707104:
               this.q(var1);
               break;
            case 25707106:
               this.p(var1);
               break;
            case 25707110:
               this.d();
               this.e();
               if (var6) {
                  this.p = false;
               }
               break;
            case 25707112:
               this.m(var1);
               break;
            case 25707114:
               this.l(var1);
               break;
            case 25707116:
               this.o(var1);
               break;
            case 25707118:
               this.n(var1);
               break;
            case 25707156:
               this.j(var1);
         }
      }
   }

   private boolean i(Minecraft var1) {
      Player var6 = this.r(var1);
      if (var6 == null) {
         return false;
      } else {
         BlockPos var7 = this.a(var1, var6);
         if (var7 == null) {
            return false;
         } else {
            this.e = var7;
            Vec3 var10000 = var1.player.getEyePosition();
            Direction var43 = this.b(var1, var7);
            float[] var11 = a(var10000, b(var7, var43));
            this.l = var11[0];
            this.m = var11[1];
            AimAssist.setSilentRotation(this.l, this.m);
            int var64 = a(this.getSetting("Explode Delay", 0));
            int var54 = var1.player.tickCount;
            int var5 = var64;
            int var63 = Math.max(0, var5);
            int var55 = var54 + var63;
            this.h = var55;
            this.phase = AutoAnchorPhase.SILENT_PLACE_ANCHOR;
            return true;
         }
      }
   }

   private void j(Minecraft var1) {
      if (this.e == null) {
         this.v(var1);
         this.e();
      } else if (this.d(var1, this.e)) {
         this.phase = AutoAnchorPhase.SILENT_CHARGE;
      } else {
         int var15 = this.k(var1);
         if (var15 == -1) {
            this.v(var1);
            this.e();
         } else {
            this.b(var1, var15);
            if (var1.player.getMainHandItem().is(Items.RESPAWN_ANCHOR)) {
               Vec3 var16 = var1.player.getEyePosition();
               double var17 = 20.25;
               Direction var19 = null;
               Direction[] var50 = new Direction[6];
               Direction var5 = Direction.DOWN;
               var50[0] = var5;
               Direction var199 = Direction.NORTH;
               var50[1] = var199;
               Direction var200 = Direction.SOUTH;
               var50[2] = var200;
               Direction var201 = Direction.WEST;
               var50[3] = var201;
               Direction var202 = Direction.EAST;
               var50[4] = var202;
               Direction var203 = Direction.UP;
               var50[5] = var203;

               for (Direction var23 : var50) {
                  BlockPos var24 = this.e.relative(var23);
                  BlockState var25 = var1.level.getBlockState(var24);
                  if (var25.isSolid() && !var25.is(Blocks.BEDROCK)) {
                     Direction var26 = var23.getOpposite();
                     double var179 = var24.getX() + 0.5 + var26.getStepX() * 0.5;
                     double var218 = var24.getY() + 0.5 + var26.getStepY() * 0.5;
                     double var251 = var24.getZ() + 0.5 + var26.getStepZ() * 0.5;
                     Vec3 var69 = new Vec3(var179, var218, var251);
                     if (var69.distanceToSqr(var16) <= var17) {
                        var19 = var23;
                        break;
                     }
                  }
               }

               if (var19 == null) {
                  this.v(var1);
                  this.e();
               } else {
                  BlockPos var291 = this.e.relative(var19);
                  Direction var292 = var19.getOpposite();
                  double var189 = var291.getX() + 0.5 + var292.getStepX() * 0.5;
                  double var234 = var291.getY() + 0.5 + var292.getStepY() * 0.5;
                  double var269 = var291.getZ() + 0.5 + var292.getStepZ() * 0.5;
                  Vec3 var81 = new Vec3(var189, var234, var269);
                  BlockHitResult var82 = new BlockHitResult(var81, var292, var291, false);
                  float var295 = var1.player.getYRot();
                  float var296 = var1.player.getXRot();
                  float[] var297 = a(var1.player.getEyePosition(), var81);
                  var1.player.setYRot(var297[0]);
                  var1.player.setXRot(var297[1]);
                  InteractionResult var10000 = var1.gameMode.useItemOn(var1.player, InteractionHand.MAIN_HAND, var82);
                  var1.player.setYRot(var295);
                  var1.player.setXRot(var296);
                  if (var10000.consumesAction()) {
                     var1.player.swing(InteractionHand.MAIN_HAND);
                     Vec3 var298 = var1.player.getEyePosition();
                     Direction var10001 = this.b(var1, this.e);
                     BlockPos var114 = this.e;
                     Direction var152 = var10001;
                     float[] var31 = a(var298, b(var114, var152));
                     this.l = var31[0];
                     this.m = var31[1];
                     AimAssist.setSilentRotation(this.l, this.m);
                     this.phase = AutoAnchorPhase.SILENT_CHARGE;
                  }
               }
            }
         }
      }
   }

   private int k(Minecraft var1) {
      for (int var4 = 0; var4 < 9; var4++) {
         if (var1.player.getInventory().getItem(var4).is(Items.RESPAWN_ANCHOR)) {
            return var4;
         }
      }

      return -1;
   }

   private void l(Minecraft var1) {
      if (this.e == null) {
         this.v(var1);
         this.e();
      } else if (!this.d(var1, this.e)) {
         this.v(var1);
         this.e();
      } else if (this.e(var1, this.e) != 0) {
         String var107 = this.getSetting("Anchor Mode", "Normal");
         if ("Safe".equals(var107)) {
            if (!this.c(var1, this.e) && this.a(var1, this.e)) {
               this.phase = AutoAnchorPhase.SILENT_SAFE_ROTATE_TO_SIDE;
            } else {
               this.phase = AutoAnchorPhase.SILENT_EXPLODE_WAIT;
            }
         } else {
            this.phase = AutoAnchorPhase.SILENT_EXPLODE_WAIT;
         }
      } else {
         int var5 = this.w(var1);
         if (var5 == -1) {
            this.v(var1);
            this.e();
         } else {
            this.b(var1, var5);
            if (var1.player.getMainHandItem().is(Items.GLOWSTONE)) {
               Direction var10000 = this.b(var1, this.e);
               BlockPos var30 = this.e;
               Direction var72 = var10000;
               BlockHitResult var96 = a(var30, var72);
               if (!this.a(var1, var96).consumesAction()) {
                  this.v(var1);
                  this.e();
               } else {
                  String var108 = this.getSetting("Anchor Mode", "Normal");
                  String var41 = "Safe";
                  String var76 = var108;
                  if (var41.equals(var76)) {
                     if (!this.c(var1, this.e) && this.a(var1, this.e)) {
                        this.phase = AutoAnchorPhase.SILENT_SAFE_ROTATE_TO_SIDE;
                     } else {
                        this.phase = AutoAnchorPhase.SILENT_EXPLODE_WAIT;
                     }
                  } else {
                     this.phase = AutoAnchorPhase.SILENT_EXPLODE_WAIT;
                  }
               }
            }
         }
      }
   }

   private void m(Minecraft var1) {
      if (this.e != null) {
         Direction var10000 = this.b(var1, this.e);
         Vec3 var14 = var1.player.getEyePosition();
         BlockPos var56 = this.e;
         Direction var83 = var10000;
         Vec3 var57 = b(var56, var83);
         float[] var7 = a(var14, var57);
         this.l = var7[0];
         this.m = var7[1];
         AimAssist.setSilentRotation(this.l, this.m);
      }

      if (var1.player.tickCount >= this.h) {
         if (this.e == null) {
            this.v(var1);
            this.e();
         } else if (!this.d(var1, this.e)) {
            this.v(var1);
            this.e();
         } else {
            if (this.i < 0) {
               this.i = var1.player.tickCount + 10;
            }

            if (var1.player.tickCount > this.i) {
               this.v(var1);
               this.d();
               this.e();
            } else {
               this.v(var1);
               if (!var1.player.getMainHandItem().is(Items.GLOWSTONE)) {
                  Direction var92 = this.b(var1, this.e);
                  BlockHitResult var93 = a(this.e, var92);
                  if (this.a(var1, var93).consumesAction()) {
                     this.phase = AutoAnchorPhase.DONE;
                  }
               }
            }
         }
      }
   }

   private void n(Minecraft var1) {
      if (var1.player.tickCount >= this.h) {
         float var7 = b(this.getSetting("Safe Rotation Speed", 10));
         float var10000 = AimAssist.getSilentServerYaw();
         float var9 = AimAssist.getSilentServerPitch();
         float var29 = var10000;
         float var37 = this.j;
         float var10 = this.a(var29, var37, var7);
         float var11 = this.a(var9, this.k, var7);
         AimAssist.setSilentRotation(var10, var11);
         if (this.a(this.j, this.k, var10, var11)) {
            this.phase = AutoAnchorPhase.SILENT_SAFE_PLACE_GLOWSTONE;
         }
      }
   }

   private void o(Minecraft var1) {
      AimAssist.setSilentRotation(this.j, this.k);
      if (!var1.player.getMainHandItem().is(Items.GLOWSTONE)) {
         int var37 = this.w(var1);
         if (var37 == -1) {
            this.v(var1);
            this.d();
            this.e();
         } else {
            this.b(var1, var37);
         }
      } else {
         BlockHitResult var5 = this.s(var1);
         if (var5 != null) {
            if (this.a(var1, var5).consumesAction()) {
               this.phase = AutoAnchorPhase.SILENT_SAFE_ROTATE_TO_ANCHOR;
            }
         }
      }
   }

   private void p(Minecraft var1) {
      if (this.e != null) {
         Direction var10000 = this.b(var1, this.e);
         Vec3 var18 = var1.player.getEyePosition();
         BlockPos var36 = this.e;
         Direction var50 = var10000;
         Vec3 var37 = b(var36, var50);
         float[] var9 = a(var18, var37);
         this.l = var9[0];
         this.m = var9[1];
      }

      float var63 = b(this.getSetting("Safe Rotation Speed", 10));
      float var64 = AimAssist.getSilentServerYaw();
      float var65 = AimAssist.getSilentServerPitch();
      float var10 = this.a(var64, this.l, var63);
      float var11 = this.a(var65, this.m, var63);
      AimAssist.setSilentRotation(var10, var11);
      if (this.a(this.l, this.m, var10, var11)) {
         this.phase = AutoAnchorPhase.SILENT_SAFE_EXPLODE;
      }
   }

   private void q(Minecraft var1) {
      if (this.e != null) {
         Direction var10000 = this.b(var1, this.e);
         Vec3 var14 = var1.player.getEyePosition();
         BlockPos var56 = this.e;
         Direction var81 = var10000;
         Vec3 var57 = b(var56, var81);
         float[] var7 = a(var14, var57);
         this.l = var7[0];
         this.m = var7[1];
      }

      AimAssist.setSilentRotation(this.l, this.m);
      if (this.e == null) {
         this.v(var1);
         this.d();
         this.e();
      } else if (!this.d(var1, this.e)) {
         this.v(var1);
         this.d();
         this.e();
      } else {
         if (this.i < 0) {
            this.i = var1.player.tickCount + 10;
         }

         if (var1.player.tickCount > this.i) {
            this.v(var1);
            this.d();
            this.e();
         } else {
            this.v(var1);
            if (!var1.player.getMainHandItem().is(Items.GLOWSTONE)) {
               Direction var90 = this.b(var1, this.e);
               BlockHitResult var91 = a(this.e, var90);
               if (this.a(var1, var91).consumesAction()) {
                  this.d();
                  this.phase = AutoAnchorPhase.DONE;
               }
            }
         }
      }
   }

   private Player r(Minecraft var1) {
      List<? extends Player> var10000 = var1.level.players();
      Player var7 = null;
      double var8 = Double.MAX_VALUE;

      for (Player var11 : var10000) {
         if (var11 != var1.player) {
            double var12 = var1.player.distanceToSqr(var11);
            if (var12 < var8 && var12 < 64.0) {
               var8 = var12;
               var7 = var11;
            }
         }
      }

      return var7;
   }

   private BlockPos a(Minecraft var1, LivingEntity var2) {
      Vec3 var19 = var1.player.getEyePosition();
      double var20 = 20.25;
      BlockPos var22 = var1.player.blockPosition();
      BlockPos var24 = null;
      double var25 = -1.0;

      for (int var27 = -5; var27 <= 5; var27++) {
         for (int var28 = -5; var28 <= 5; var28++) {
            for (int var29 = -5; var29 <= 5; var29++) {
               BlockPos var30 = var22.offset(var27, var28, var29);
               if (var1.level.getBlockState(var30).isAir() || var1.level.getBlockState(var30).canBeReplaced()) {
                  AABB var74 = new AABB(var30);
                  ClientLevel var76 = var1.level;
                  Class<LivingEntity> var152 = LivingEntity.class;
                  Predicate var203 = var0 -> true;
                  if (var76.getEntitiesOfClass(var152, var74, var203).isEmpty()) {
                     Vec3 var32 = Vec3.atCenterOf(var30);
                     if (!(var32.distanceToSqr(var19) > var20)) {
                        boolean var33 = false;
                        Direction[] var87 = new Direction[6];
                        Direction var204 = Direction.DOWN;
                        var87[0] = var204;
                        Direction var205 = Direction.NORTH;
                        var87[1] = var205;
                        Direction var206 = Direction.SOUTH;
                        var87[2] = var206;
                        Direction var207 = Direction.WEST;
                        var87[3] = var207;
                        Direction var208 = Direction.EAST;
                        var87[4] = var208;
                        Direction var209 = Direction.UP;
                        var87[5] = var209;

                        for (Direction var37 : var87) {
                           BlockPos var38 = var30.relative(var37);
                           BlockState var39 = var1.level.getBlockState(var38);
                           if (var39.isSolid() && !var39.is(Blocks.BEDROCK)) {
                              Direction var40 = var37.getOpposite();
                              double var180 = var38.getX() + 0.5 + var40.getStepX() * 0.5;
                              double var226 = var38.getY() + 0.5 + var40.getStepY() * 0.5;
                              double var252 = var38.getZ() + 0.5 + var40.getStepZ() * 0.5;
                              Vec3 var105 = new Vec3(var180, var226, var252);
                              if (var105.distanceToSqr(var19) <= var20) {
                                 var33 = true;
                                 break;
                              }
                           }
                        }

                        if (var33) {
                           double var272 = var32.distanceTo(var2.getEyePosition());
                           if (!(var272 >= 10.0)) {
                              double var211 = var2.getX();
                              double var236 = var2.getY() + var2.getBbHeight() * 0.5;
                              double var262 = var2.getZ();
                              Vec3 var162 = new Vec3(var211, var236, var262);
                              double var274 = var32.distanceTo(var162);
                              if (!(var274 > 3.0)) {
                                 double var276 = this.a(var1, var32, var2);
                                 if (!(var276 <= 0.0)) {
                                    double var42 = 5.0 * (1.0 - var272 / 10.0) * var276 / Math.max(0.5, var274);
                                    if (var42 > var25) {
                                       var25 = var42;
                                       var24 = var30;
                                    }
                                 }
                              }
                           }
                        }
                     }
                  }
               }
            }
         }
      }

      return var24;
   }

   private double a(Minecraft var1, Vec3 var2, LivingEntity var3) {
      AABB var13 = var3.getBoundingBox();
      int var14 = 0;
      int var15 = 0;
      double[] var37 = new double[2];
      double var93 = var13.minX;
      var37[0] = var93;
      double var96 = var13.maxX;
      var37[1] = var96;

      for (double var19 : var37) {
         double[] var46 = new double[2];
         double var99 = var13.minY;
         var46[0] = var99;
         double var102 = var13.maxY;
         var46[1] = var102;

         for (double var24 : var46) {
            double[] var55 = new double[2];
            double var105 = var13.minZ;
            var55[0] = var105;
            double var108 = var13.maxZ;
            var55[1] = var108;

            for (double var10 : var55) {
               Vec3 var63 = new Vec3(var19, var24, var10);
               ClientLevel var65 = var1.level;
               Block var9 = Block.COLLIDER;
               Fluid var112 = Fluid.NONE;
               ClipContext var81 = new ClipContext(var2, var63, var9, var112, var3);
               if (var65.clip(var81).getType() == Type.MISS) {
                  var14++;
               }

               var15++;
            }
         }
      }

      double var73;
      if (var15 == 0) {
         var73 = 0.0;
      } else {
         var73 = (double)var14 / var15;
      }

      return var73;
   }

   private BlockHitResult s(Minecraft var1) {
      if (this.f == null) {
         return null;
      } else if (!(
         var1.hitResult instanceof BlockHitResult var13
            && (var13.getBlockPos().relative(var13.getDirection()).equals(this.f) || var13.getBlockPos().equals(this.f))
      )) {
         for (Direction var16 : Direction.values()) {
            BlockPos var17 = this.f.relative(var16);
            if (!var17.equals(this.e) && var1.level.getBlockState(var17).isSolid()) {
               Vec3 var64 = Vec3.atCenterOf(var17)
                  .add(var16.getOpposite().getStepX() * 0.5, var16.getOpposite().getStepY() * 0.5, var16.getOpposite().getStepZ() * 0.5);
               Direction var72 = var16.getOpposite();
               return new BlockHitResult(var64, var72, var17, false);
            }
         }

         return null;
      } else {
         return var13;
      }
   }

   private static BlockHitResult a(BlockPos var0, Direction var1) {
      Vec3 var4 = Vec3.atCenterOf(var0).add(var1.getStepX() * 0.5, var1.getStepY() * 0.5, var1.getStepZ() * 0.5);
      return new BlockHitResult(var4, var1, var0, false);
   }

   private boolean a(Minecraft var1, BlockPos var2) {
      Vec3 var11 = var1.player.getEyePosition();
      Vec3 var12 = Vec3.atCenterOf(var2);
      Direction var160 = this.b(var1, var2);
      Vec3 var161 = b(var2, var160);
      float[] var15 = a(var11, var161);
      this.l = var15[0];
      this.m = var15[1];
      float var16 = var1.player.getYRot();
      float var17 = var1.player.getXRot();
      AABB var18 = var1.player.getBoundingBox();
      BlockPos var19 = null;
      float var20 = Float.MAX_VALUE;

      for (int var21 = -1; var21 <= 1; var21++) {
         for (int var22 = -1; var22 <= 1; var22++) {
            for (int var23 = -1; var23 <= 1; var23++) {
               if (var21 != 0 || var22 != 0 || var23 != 0) {
                  BlockPos var24 = var2.offset(var21, var22, var23);
                  if (var1.level.getBlockState(var24).isAir() || var1.level.getBlockState(var24).canBeReplaced()) {
                     AABB var173 = new AABB(var24);
                     if (!var18.intersects(var173) && a(var12, var11, var24)) {
                        Vec3 var25 = null;
                        float var26 = Float.MAX_VALUE;

                        for (Direction var30 : Direction.values()) {
                           BlockPos var31 = var24.relative(var30);
                           if (!var31.equals(var2) && var1.level.getBlockState(var31).isSolid()) {
                              double var10000 = var24.getX() + 0.5 + var30.getStepX() * 0.5;
                              double var34 = var24.getY() + 0.5 + var30.getStepY() * 0.5;
                              double var36 = var24.getZ() + 0.5 + var30.getStepZ() * 0.5;
                              double var234 = var10000;
                              Vec3 var147 = new Vec3(var234, var34, var36);
                              float[] var39 = a(var11, var147);
                              float var40 = Math.abs(a(var39[0] - var16)) + Math.abs(a(var39[1] - var17));
                              if (var40 < var26) {
                                 var26 = var40;
                                 var25 = var147;
                              }
                           }
                        }

                        if (var25 != null) {
                           float[] var245 = a(var11, var25);
                           float var246 = Math.abs(a(var245[0] - var16)) + Math.abs(a(var245[1] - var17));
                           if (var246 < var20) {
                              var20 = var246;
                              var19 = var24;
                              this.j = var245[0];
                              this.k = var245[1];
                           }
                        }
                     }
                  }
               }
            }
         }
      }

      if (var19 == null) {
         return false;
      } else {
         this.f = var19;
         return true;
      }
   }

   private static boolean a(Vec3 var0, Vec3 var1, BlockPos var2) {
      double var10000 = 1.0E-4;
      double var11 = var2.getX();
      double var13 = var11 + 1.0;
      double var15 = var2.getY();
      double var17 = var15 + 1.0;
      double var19 = var2.getZ();
      double var21 = var19 + 1.0;
      double var23 = var1.x - var0.x;
      double var25 = var1.y - var0.y;
      double var27 = var1.z - var0.z;
      double var29 = 0.0;
      double var31 = 1.0;
      if (Math.abs(var23) < 1.0E-10) {
         if (var0.x <= var11 + 1.0E-4 || var0.x >= var13 - 1.0E-4) {
            return false;
         }
      } else {
         double var361 = (var11 - var0.x) / var23;
         double var365 = (var13 - var0.x) / var23;
         if (var361 > var365) {
            var10000 = var361;
            var361 = var365;
            var365 = var10000;
         }

         var29 = Math.max(var29, var361 + 1.0E-4);
         var31 = Math.min(var31, var365 - 1.0E-4);
         if (var29 > var31) {
            return false;
         }
      }

      if (Math.abs(var25) < 1.0E-10) {
         if (var0.y <= var15 + 1.0E-4 || var0.y >= var17 - 1.0E-4) {
            return false;
         }
      } else {
         double var33 = (var15 - var0.y) / var25;
         double var35 = (var17 - var0.y) / var25;
         if (var33 > var35) {
            var10000 = var33;
            var33 = var35;
            var35 = var10000;
         }

         var29 = Math.max(var29, var33 + 1.0E-4);
         var31 = Math.min(var31, var35 - 1.0E-4);
         if (var29 > var31) {
            return false;
         }
      }

      if (Math.abs(var27) < 1.0E-10) {
         if (var0.z <= var19 + 1.0E-4 || var0.z >= var21 - 1.0E-4) {
            return false;
         }
      } else {
         double var359 = (var19 - var0.z) / var27;
         double var363 = (var21 - var0.z) / var27;
         if (var359 > var363) {
            var10000 = var359;
            var359 = var363;
            var363 = var10000;
         }

         if (Math.max(var29, var359 + 1.0E-4) > Math.min(var31, var363 - 1.0E-4)) {
            return false;
         }
      }

      return true;
   }

   private Direction b(Minecraft var1, BlockPos var2) {
      float var11 = var1.player.getYRot();
      float var12 = var1.player.getXRot();
      Vec3 var13 = var1.player.getEyePosition();
      Direction var14 = null;
      float var15 = Float.MAX_VALUE;

      for (Direction var19 : Direction.values()) {
         if (!var1.level.getBlockState(var2.relative(var19)).isSolid()) {
            Vec3 var20 = b(var2, var19);
            ClientLevel var10000 = var1.level;
            Block var8 = Block.COLLIDER;
            Fluid var9 = Fluid.NONE;
            LocalPlayer var94 = var1.player;
            ClipContext var80 = new ClipContext(var13, var20, var8, var9, var94);
            BlockHitResult var21 = var10000.clip(var80);
            boolean var75;
            if (var21.getType() != Type.MISS && (!(var21 instanceof BlockHitResult) || !var21.getBlockPos().equals(var2))) {
               var75 = false;
            } else {
               var75 = true;
            }

            if (var75) {
               float[] var95 = a(var13, var20);
               float var24 = Math.abs(a(var95[0] - var11)) + Math.abs(a(var95[1] - var12));
               if (var24 < var15) {
                  var15 = var24;
                  var14 = var19;
               }
            }
         }
      }

      Direction var74;
      if (var14 != null) {
         var74 = var14;
      } else {
         var74 = Direction.UP;
      }

      return var74;
   }

   private static Vec3 b(BlockPos var0, Direction var1) {
      return Vec3.atCenterOf(var0).add(var1.getStepX() * 0.5, var1.getStepY() * 0.5, var1.getStepZ() * 0.5);
   }

   private boolean c(Minecraft var1, BlockPos var2) {
      if (var1.level != null && var1.player != null) {
         Vec3 var14 = var1.player.getEyePosition();
         Vec3 var15 = var1.player.position().add(0.0, 0.1, 0.0);
         Vec3 var10000 = var14.add(var15).scale(0.5);
         Vec3[] var45 = new Vec3[]{var14, null, null};
         Vec3 var100 = var10000;
         var45[1] = var100;
         var45[2] = var15;
         Vec3[] var18 = new Vec3[6];
         Direction[] var19 = Direction.values();

         for (int var20 = 0; var20 < 6; var20++) {
            var18[var20] = b(var2, var19[var20]);
         }

         for (Vec3 var23 : var45) {
            for (Vec3 var109 : var18) {
               ClientLevel var66 = var1.level;
               Vec3 var9 = var109;
               Block var106 = Block.COLLIDER;
               Fluid var12 = Fluid.NONE;
               LocalPlayer var107 = var1.player;
               ClipContext var91 = new ClipContext(var23, var9, var106, var12, var107);
               BlockHitResult var28 = var66.clip(var91);
               boolean var77;
               if (var28.getType() != Type.MISS && (!(var28 instanceof BlockHitResult) || !var28.getBlockPos().equals(var2))) {
                  var77 = false;
               } else {
                  var77 = true;
               }

               if (var77) {
                  return false;
               }
            }
         }

         return true;
      } else {
         return false;
      }
   }

   private static boolean a(Minecraft var0, String var1) {
      if (var1 != null && !var1.isEmpty() && !"None".equalsIgnoreCase(var1)) {
         long var5 = var0.getWindow().handle();
         byte var8 = -1;
         int var82 = var1.hashCode() ^ 1583315814;
         switch (OpaqueControlFlow.transformSwitchKey(var82)) {
            case 116232145:
               if (var1.equals("Mouse 2")) {
                  var8 = 1;
               }
               break;
            case 116232146:
               if (var1.equals("Mouse 1")) {
                  var8 = 0;
               }
               break;
            case 116232181:
               if (var1.equals("Mouse 4")) {
                  var8 = 3;
               }
               break;
            case 116232183:
               if (var1.equals("Mouse 3")) {
                  var8 = 2;
               }
               break;
            case 116232187:
               if (var1.equals("Mouse 5")) {
                  var8 = 4;
               }
         }

         var82 = var8 ^ 1469271879;

         return switch (OpaqueControlFlow.transformSwitchKey(var82)) {
            case 162348544 -> {
               if (GLFW.glfwGetMouseButton(var5, 3) == 1) {
                  yield true;
               } else {
                  yield false;
               }
            }
            case 162348546 -> {
               if (GLFW.glfwGetMouseButton(var5, 4) == 1) {
                  yield true;
               } else {
                  yield false;
               }
            }
            case 162348548 -> {
               if (GLFW.glfwGetMouseButton(var5, 1) == 1) {
                  yield true;
               } else {
                  yield false;
               }
            }
            case 162348550 -> {
               if (GLFW.glfwGetMouseButton(var5, 2) == 1) {
                  yield true;
               } else {
                  yield false;
               }
            }
            case 162348554 -> {
               if (GLFW.glfwGetMouseButton(var5, 0) == 1) {
                  yield true;
               } else {
                  yield false;
               }
            }
            default -> {
               int var9 = a(var1);
               if (var9 != -1 && GLFW.glfwGetKey(var5, var9) == 1) {
                  yield true;
               } else {
                  yield false;
               }
            }
         };
      } else {
         return false;
      }
   }

   private static int a(String keyName) {
      return switch (keyName) {
         case "Space" -> GLFW.GLFW_KEY_SPACE;
         case "Esc" -> GLFW.GLFW_KEY_ESCAPE;
         case "Enter" -> GLFW.GLFW_KEY_ENTER;
         case "Tab" -> GLFW.GLFW_KEY_TAB;
         case "Backspace" -> GLFW.GLFW_KEY_BACKSPACE;
         case "Insert" -> GLFW.GLFW_KEY_INSERT;
         case "Delete" -> GLFW.GLFW_KEY_DELETE;
         case "Right" -> GLFW.GLFW_KEY_RIGHT;
         case "Left" -> GLFW.GLFW_KEY_LEFT;
         case "Down" -> GLFW.GLFW_KEY_DOWN;
         case "Up" -> GLFW.GLFW_KEY_UP;
         case "Page Up" -> GLFW.GLFW_KEY_PAGE_UP;
         case "Page Down" -> GLFW.GLFW_KEY_PAGE_DOWN;
         case "Home" -> GLFW.GLFW_KEY_HOME;
         case "End" -> GLFW.GLFW_KEY_END;
         case "Caps Lock" -> GLFW.GLFW_KEY_CAPS_LOCK;
         case "Shift" -> GLFW.GLFW_KEY_LEFT_SHIFT;
         case "Ctrl" -> GLFW.GLFW_KEY_LEFT_CONTROL;
         case "Alt" -> GLFW.GLFW_KEY_LEFT_ALT;
         case "F1" -> GLFW.GLFW_KEY_F1;
         case "F2" -> GLFW.GLFW_KEY_F2;
         case "F3" -> GLFW.GLFW_KEY_F3;
         case "F4" -> GLFW.GLFW_KEY_F4;
         case "F5" -> GLFW.GLFW_KEY_F5;
         case "F6" -> GLFW.GLFW_KEY_F6;
         case "F7" -> GLFW.GLFW_KEY_F7;
         case "F8" -> GLFW.GLFW_KEY_F8;
         case "F9" -> GLFW.GLFW_KEY_F9;
         case "F10" -> GLFW.GLFW_KEY_F10;
         case "F11" -> GLFW.GLFW_KEY_F11;
         case "F12" -> GLFW.GLFW_KEY_F12;
         default -> {
            if (keyName.length() == 1) {
               char key = keyName.charAt(0);
               yield (key >= 'A' && key <= 'Z') || (key >= '0' && key <= '9') ? key : -1;
            }
            yield -1;
         }
      };
   }

   private boolean c() {
      return "Silent".equals(this.getSetting("Safe Aim Mode", "Silent"));
   }

   private boolean a(float var1, float var2, float var3, float var4) {
      boolean var16;
      if (Math.abs(a(var1 - var3)) < 2.0F && Math.abs(a(var2 - var4)) < 2.0F) {
         var16 = true;
      } else {
         var16 = false;
      }

      return var16;
   }

   private float a(float var1, float var2, float var3) {
      float var6 = a(var2 - var1);
      float var19 = Math.min(Math.abs(var6), var3) * Math.signum(var6);
      return var1 + var19;
   }

   private void a(Minecraft var1, float var2, float var3, boolean var4) {
      float var19 = Math.max(-90.0F, Math.min(90.0F, var3));
      if (var4) {
         AimAssist.setSilentRotation(var2, var19);
      } else {
         var1.player.setYRot(var2);
         var1.player.setXRot(var19);
      }
   }

   private void d() {
      AimAssist.clearSilentRotation();
      this.f = null;
   }

   private static float[] a(Vec3 var0, Vec3 var1) {
      Vec3 var7 = var1.subtract(var0);
      double var10000 = Math.sqrt(var7.x * var7.x + var7.z * var7.z);
      float var10 = (float)(Math.atan2(var7.x * -1.0, var7.z) * 180.0 / Math.PI);
      double var35 = var7.y;
      double var64 = var10000;
      float var75 = (float)(Math.atan2(var35, var64) * -1.0 * 180.0 / Math.PI);
      float[] var47 = new float[]{var10, 0.0F};
      float var74 = var75;
      var47[1] = var74;
      return var47;
   }

   private InteractionResult a(Minecraft var1, BlockHitResult var2) {
      InteractionResult var7 = var1.gameMode.useItemOn(var1.player, InteractionHand.MAIN_HAND, var2);
      if (var7.consumesAction()) {
         var1.player.swing(InteractionHand.MAIN_HAND);
         this.a(var1, 4);
      }

      return var7;
   }

   private void t(Minecraft var1) {
      ((KeyMappingAccessor)var1.options.keyUse).setClickCount(0);
      this.a(var1, 4);
   }

   private void a(Minecraft var1, int var2) {
      if (q != null) {
         try {
            q.setInt(var1, var2);
         } catch (IllegalAccessException var3) {
         }
      }
   }

   private BlockHitResult u(Minecraft var1) {
      HitResult var4 = var1.hitResult;
      return var4 instanceof BlockHitResult ? (BlockHitResult)var4 : null;
   }

   private boolean d(Minecraft var1, BlockPos var2) {
      return var2 != null && var1.level != null ? var1.level.getBlockState(var2).is(Blocks.RESPAWN_ANCHOR) : false;
   }

   private int e(Minecraft var1, BlockPos var2) {
      return !this.d(var1, var2) ? 0 : (Integer)var1.level.getBlockState(var2).getValue(RespawnAnchorBlock.CHARGE);
   }

   private void e() {
      this.phase = AutoAnchorPhase.IDLE;
      this.e = null;
      this.f = null;
      this.h = 0;
      this.i = -1;
      this.j = 0.0F;
      this.k = 0.0F;
      this.l = 0.0F;
      this.m = 0.0F;
      this.n = 0.0F;
      this.o = 0.0F;
   }

   private void v(Minecraft var1) {
      if (this.g >= 0 && var1.player != null) {
         a(var1.player.getInventory(), this.g);
      }

      this.g = -1;
   }

   private int w(Minecraft var1) {
      for (int var4 = 0; var4 < 9; var4++) {
         if (var1.player.getInventory().getItem(var4).is(Items.GLOWSTONE)) {
            return var4;
         }
      }

      return -1;
   }

   private void b(Minecraft var1, int var2) {
      if (this.g == -1) {
         this.g = a(var1.player.getInventory());
      }

      a(var1.player.getInventory(), var2);
   }

   private static int a(Inventory var0) {
      return InventoryHelper.getSelected(var0);
   }

   private static void a(Inventory var0, int var1) {
      InventoryHelper.setSelected(var0, var1);
   }

   private static float a(float var0) {
      float var17 = var0 % 360.0F;
      if (var17 >= 180.0F) {
         var17 -= 360.0F;
      }

      if (var17 < -180.0F) {
         var17 += 360.0F;
      }

      return var17;
   }

   private static int a(Object var0) {
      if (var0 == null) {
         return 0;
      } else if (var0 instanceof Number) {
         return ((Number)var0).intValue();
      } else {
         try {
            return Integer.parseInt(var0.toString());
         } catch (NumberFormatException var13) {
            return 0;
         }
      }
   }

   private static float b(Object var0) {
      if (var0 == null) {
         return 0.0F;
      } else if (var0 instanceof Number) {
         return ((Number)var0).floatValue();
      } else {
         try {
            return Float.parseFloat(var0.toString());
         } catch (NumberFormatException var12) {
            return 0.0F;
         }
      }
   }
}
