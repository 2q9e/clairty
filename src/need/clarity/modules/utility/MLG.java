package need.clarity.modules.utility;

import need.clarity.PerFrameEvents;
import need.clarity.mixin.KeyMappingAccessor;
import need.clarity.modules.ModuleBase;
import need.clarity.modules.combat.AimAssist;
import need.clarity.util.InventoryHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import need.clarity.util.OpaqueControlFlow;

public class MLG extends ModuleBase {
   private MlgState stage;
   private int b;
   private int c;
   private boolean d;
   private long e;
   private boolean f;
   private int g;
   private int h;
   private boolean i;
   private float j;
   private float k;
   private boolean l;
   private float m;

   public MLG() {
      super("MLG", "utility");
      this.stage = MlgState.IDLE;
      this.b = -1;
      this.c = 0;
      this.d = false;
      this.e = 0L;
      this.f = false;
      this.g = -1;
      this.h = 0;
      this.i = false;
      this.j = 0.0F;
      this.k = 0.0F;
      this.l = false;
      this.m = 512.0F;
      PerFrameEvents.register(this::a);
   }

   @Override
   public void onEnable() {
      this.c();
   }

   @Override
   public void onDisable() {
      Minecraft var3 = Minecraft.getInstance();
      if (this.b >= 0 && var3.player != null) {
         InventoryHelper.setSelected(var3.player.getInventory(), this.b);
      }

      this.b();
      this.d();
   }

   @Override
   public void onTick() {
      Minecraft var4 = Minecraft.getInstance();
      if (var4.player != null && var4.level != null) {
         if (this.c > 0) {
            int var191 = this.c - 1;
            this.c = var191;
            if (this.c == 0 && this.b >= 0) {
               if (this.getSetting("Swap Back", false)) {
                  this.d = true;
                  this.e = System.currentTimeMillis();
               } else {
                  InventoryHelper.setSelected(var4.player.getInventory(), this.b);
                  this.b = -1;
               }
            }
         }

         if (this.d && this.b >= 0) {
            int var284 = this.getSetting("Swap Back Delay", 0);
            if (System.currentTimeMillis() - this.e >= var284) {
               InventoryHelper.setSelected(var4.player.getInventory(), this.b);
               this.b = -1;
               this.d = false;
            }
         }

         if (this.stage == MlgState.PICKUP) {
            this.a(var4);
         } else if (!var4.player.onGround() && !var4.player.isInWater() && !var4.player.isInLava()) {
            double var286 = var4.player.getDeltaMovement().y;
            if (var286 >= 0.0) {
               if (this.stage == MlgState.DONE) {
                  this.i = false;
               }

               if (this.stage == MlgState.IDLE) {
                  return;
               }
            }

            this.m = this.b(var4);
            float var288 = this.getSetting("Fall Threshold", 5.0F);
            float var8 = (float)var4.player.fallDistance;
            if (var8 + this.m < var288) {
               if (this.stage == MlgState.DONE) {
                  this.i = false;
               }

               if (this.stage == MlgState.IDLE) {
                  return;
               }
            }

            if (this.getSetting("Only Lethal Fall", false) && !this.a(var4, var8)) {
               if (this.stage == MlgState.IDLE) {
                  return;
               }

               if (this.stage == MlgState.AIMING) {
                  this.c();
                  return;
               }
            }

            int var11 = this.d(var4);
            if (var11 < 0) {
               this.i = false;
            } else {
               float var12 = this.a(var286, this.m);
               float var13 = 5.0F;
               switch (OpaqueControlFlow.transformSwitchKey(this.stage.ordinal() ^ 86487214)) {
                  case 81080451:
                     this.i = true;
                     float var14 = Math.abs(90.0F - this.k);
                     float var167;
                     if (var12 <= 1.0F) {
                        var167 = 90.0F;
                     } else if (var12 <= 3.0F) {
                        var167 = 30.0F;
                     } else {
                        var167 = 5.0F;
                     }

                     boolean var189;
                     if (var14 <= var167) {
                        var189 = true;
                     } else {
                        var189 = false;
                     }

                     boolean var172;
                     if (var12 <= var13) {
                        var172 = true;
                     } else {
                        var172 = false;
                     }

                     if (var189 && var172 || var12 <= 2.0F) {
                        this.stage = MlgState.PLACING;
                     }
                     break;
                  case 81080452:
                     this.stage = MlgState.AIMING;
                     this.l = false;
                     this.i = true;
                     this.f = false;
                     this.g = -1;
                     break;
                  case 81080453:
                     this.i = true;
                     if (this.c <= 0) {
                        this.stage = MlgState.DONE;
                     }
                     break;
                  case 81080454:
                     this.i = true;
                     this.a(var4, var11);
                     this.stage = MlgState.WAITING;
                     break;
                  case 81080504:
                     this.i = true;
               }
            }
         } else {
            if (this.stage == MlgState.DONE || this.stage == MlgState.WAITING || this.stage == MlgState.AIMING) {
               boolean var10000 = this.getSetting("Pick Up Water", false);
               boolean var6 = this.getSetting("Water Bucket", true);
               if (var10000 && var6 && this.f && var4.player.isInWater()) {
                  this.b();
                  this.i = false;
                  this.stage = MlgState.PICKUP;
                  int var212 = this.getSetting("Pick Up Delay", 0) / 50;
                  this.h = var212;
                  return;
               }
            }

            if (this.stage != MlgState.IDLE) {
               this.b();
               this.c();
            }
         }
      }
   }

   private void a(Minecraft var1) {
      if (this.h > 0) {
         int var89 = this.h - 1;
         this.h = var89;
      } else if (!var1.player.isInWater()) {
         this.stage = MlgState.IDLE;
         this.f = false;
      } else {
         int var5 = -1;
         if (this.g >= 0 && this.g < 9 && var1.player.getInventory().getItem(this.g).is(Items.BUCKET)) {
            var5 = this.g;
         }

         if (var5 < 0) {
            for (int var6 = 0; var6 < 9; var6++) {
               if (var1.player.getInventory().getItem(var6).is(Items.BUCKET)) {
                  var5 = var6;
                  break;
               }
            }
         }

         if (var5 < 0) {
            this.stage = MlgState.IDLE;
            this.f = false;
         } else {
            int var93 = InventoryHelper.getSelected(var1.player.getInventory());
            if (this.b < 0) {
               this.b = var93;
            }

            InventoryHelper.setSelected(var1.player.getInventory(), var5);
            if (this.getSetting("Silent Rotations", true)) {
               AimAssist.setUseItemRotation(var1.player.getYRot(), 89.0F);
            }

            KeyMappingAccessor var8 = (KeyMappingAccessor)var1.options.keyUse;
            var8.setClickCount(var8.getClickCount() + 1);
            this.c = 2;
            this.stage = MlgState.IDLE;
            this.f = false;
            this.g = -1;
         }
      }
   }

   private void a() {
      if (this.isEnabled() && this.i) {
         Minecraft var6 = Minecraft.getInstance();
         if (var6.player != null) {
            boolean var7 = this.getSetting("Silent Rotations", true);
            float var8 = this.getSetting("Aim Speed", 10).intValue();
            if (!this.l) {
               this.l = true;
               if (var7 && AimAssist.hasSilentRotation()) {
                  this.j = AimAssist.getSilentServerYaw();
                  this.k = AimAssist.getSilentServerPitch();
               } else {
                  this.j = var6.player.getYRot();
                  this.k = var6.player.getXRot();
               }
            }

            float var10 = this.j;
            float var11 = var8 / 3.0F;
            float var12 = 90.0F - this.k;
            float var13 = Math.min(Math.abs(var12), var11) * Math.signum(var12);
            this.k = Math.max(-90.0F, Math.min(90.0F, this.k + var13));
            this.j = var10;
            if (var7) {
               AimAssist.setUseItemRotation(this.j, this.k);
            } else {
               var6.player.setYRot(this.j);
               var6.player.setXRot(this.k);
            }
         }
      }
   }

   private void a(Minecraft var1, int var2) {
      int var6 = InventoryHelper.getSelected(var1.player.getInventory());
      if (var6 != var2) {
         this.b = var6;
         InventoryHelper.setSelected(var1.player.getInventory(), var2);
      } else {
         this.b = -1;
      }

      this.f = var1.player.getInventory().getItem(var2).is(Items.WATER_BUCKET);
      this.g = var2;
      if (this.m <= 4.5F) {
         BlockHitResult var7 = this.c(var1);
         if (var7 != null) {
            var1.hitResult = var7;
         }
      }

      KeyMappingAccessor var50 = (KeyMappingAccessor)var1.options.keyUse;
      var50.setClickCount(var50.getClickCount() + 1);
      this.c = 2;
   }

   private float a(double var1, float var3) {
      if (var3 <= 0.0F) {
         return 0.0F;
      } else {
         double var10 = 0.0;
         double var12 = var1;
         int var14 = 0;

         while (var14 < 2000) {
            var12 = (var12 - 0.08) * 0.98;
            var10 += var12;
            var14++;
            if (var10 <= var3 * -1.0) {
               return var14;
            }
         }

         return 2000.0F;
      }
   }

   private float b(Minecraft var1) {
      Vec3 var12 = var1.player.position();
      Vec3 var10000 = var12.add(0.0, -512.0, 0.0);
      ClientLevel var20 = var1.level;
      Vec3 var7 = var10000;
      Block var38 = Block.COLLIDER;
      Fluid var10 = Fluid.NONE;
      LocalPlayer var39 = var1.player;
      ClipContext var31 = new ClipContext(var12, var7, var38, var10, var39);
      BlockHitResult var14 = var20.clip(var31);
      return var14.getType() == Type.MISS ? 512.0F : (float)(var12.y - var14.getLocation().y);
   }

   private BlockHitResult c(Minecraft var1) {
      Vec3 var12 = var1.player.position();
      Vec3 var10000 = var12.add(0.0, -512.0, 0.0);
      ClientLevel var20 = var1.level;
      Vec3 var7 = var10000;
      Block var34 = Block.COLLIDER;
      Fluid var10 = Fluid.NONE;
      LocalPlayer var36 = var1.player;
      ClipContext var26 = new ClipContext(var12, var7, var34, var10, var36);
      BlockHitResult var14 = var20.clip(var26);
      if (var14.getType() == Type.MISS) {
         return null;
      } else {
         Vec3 var29 = var14.getLocation();
         Direction var31 = Direction.UP;
         BlockPos var33 = var14.getBlockPos();
         return new BlockHitResult(var29, var31, var33, false);
      }
   }

   private boolean a(Minecraft var1, float var2) {
      float var10000 = var2 + this.m;
      float var9 = 0.0F;
      float var16 = var10000 - 3.0F;
      boolean var13;
      if (Math.max(var9, var16) >= var1.player.getHealth()) {
         var13 = true;
      } else {
         var13 = false;
      }

      return var13;
   }

   private int d(Minecraft var1) {
      if (!this.getSetting("Water Bucket", true)) {
         return -1;
      } else {
         for (int var5 = 0; var5 < 9; var5++) {
            if (var1.player.getInventory().getItem(var5).is(Items.WATER_BUCKET)) {
               return var5;
            }
         }

         return -1;
      }
   }

   private void b() {
      if (this.getSetting("Silent Rotations", true)) {
         AimAssist.clearSilentRotation();
      }
   }

   private void c() {
      this.stage = MlgState.IDLE;
      this.i = false;
      this.l = false;
      this.f = false;
      this.g = -1;
      this.h = 0;
      this.m = 512.0F;
   }

   private void d() {
      this.c();
      this.b = -1;
      this.c = 0;
      this.d = false;
      this.e = 0L;
   }
}
