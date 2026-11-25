package need.clarity.modules.utility;

import java.util.Optional;
import need.clarity.api.Hooks;
import need.clarity.modules.ModuleBase;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.shapes.VoxelShape;

public class GhostHand extends ModuleBase {
   private static GhostHand a;
   private static final double b = 0.1;

   public GhostHand() {
      super("Ghost Hand", "Utility");
      a = this;
      Hooks.bool0("GhostHand.enabled", () -> {
         boolean var3;
         if (a != null && a.isEnabled()) {
            var3 = true;
         } else {
            var3 = false;
         }

         return var3;
      });
      Hooks.act1("GhostHand.pick", var0 -> {
         if (a != null) {
            a.a((Minecraft)var0);
         }
      });
   }

   public static GhostHand a() {
      return a;
   }

   public void a(Minecraft var1) {
      if (var1.player != null && var1.level != null) {
         if (var1.screen == null) {
            if (!this.b(var1)) {
               double var10000 = var1.player.blockInteractionRange();
               Vec3 var9 = var1.player.getEyePosition();
               Vec3 var36 = var1.player.getLookAngle();
               double var4 = var10000;
               Vec3 var37 = var36.scale(var4);
               Vec3 var6 = var9.add(var37);
               BlockHitResult var12 = this.a(var1, var9, var6);
               if (var12 != null) {
                  var1.hitResult = var12;
               }
            }
         }
      }
   }

   private BlockHitResult a(Minecraft var1, Vec3 var2, Vec3 var3) {
      double var15 = var3.x - var2.x;
      double var17 = var3.y - var2.y;
      double var19 = var3.z - var2.z;
      double var21 = Math.sqrt(var15 * var15 + var17 * var17 + var19 * var19);
      if (var21 < 0.001) {
         return null;
      } else {
         int var23 = (int)Math.ceil(var21 / 0.1);
         BlockPos var24 = null;

         for (int var25 = 1; var25 <= var23; var25++) {
            double var26 = (double)var25 / var23;
            BlockPos var28 = BlockPos.containing(var2.x + var15 * var26, var2.y + var17 * var26, var2.z + var19 * var26);
            if (!var28.equals(var24)) {
               var24 = var28;
               BlockState var29 = var1.level.getBlockState(var28);
               if (!var29.isAir() && var1.level.getBlockEntity(var28) instanceof MenuProvider) {
                  Vec3 var31 = this.a(var1, var28, var29, var2, var3);
                  Direction var143 = this.a(var31, var28);
                  return new BlockHitResult(var31, var143, var28, false);
               }
            }
         }

         return null;
      }
   }

   private boolean b(Minecraft var1) {
      if (var1.hitResult instanceof BlockHitResult var4) {
         return var4.getType() == Type.MISS ? false : var1.level.getBlockEntity(var4.getBlockPos()) instanceof MenuProvider;
      } else {
         return false;
      }
   }

   private Vec3 a(Minecraft var1, BlockPos var2, BlockState var3, Vec3 var4, Vec3 var5) {
      VoxelShape var15 = var3.getShape(var1.level, var2);
      if (!var15.isEmpty()) {
         Optional var17 = var15.bounds().move(var2).clip(var4, var5);
         if (var17.isPresent()) {
            return (Vec3)var17.get();
         }
      }

      double var40 = var2.getX() + 0.5;
      double var46 = var2.getY() + 0.5;
      double var52 = var2.getZ() + 0.5;
      return new Vec3(var40, var46, var52);
   }

   private Direction a(Vec3 var1, BlockPos var2) {
      double var7 = var1.x - (var2.getX() + 0.5);
      double var9 = var1.y - (var2.getY() + 0.5);
      double var11 = var1.z - (var2.getZ() + 0.5);
      double var13 = Math.abs(var7);
      double var15 = Math.abs(var9);
      double var17 = Math.abs(var11);
      if (var13 >= var15 && var13 >= var17) {
         Direction var68;
         if (var7 > 0.0) {
            var68 = Direction.EAST;
         } else {
            var68 = Direction.WEST;
         }

         return var68;
      } else if (var15 >= var13 && var15 >= var17) {
         Direction var64;
         if (var9 > 0.0) {
            var64 = Direction.UP;
         } else {
            var64 = Direction.DOWN;
         }

         return var64;
      } else {
         Direction var60;
         if (var11 > 0.0) {
            var60 = Direction.SOUTH;
         } else {
            var60 = Direction.NORTH;
         }

         return var60;
      }
   }
}
