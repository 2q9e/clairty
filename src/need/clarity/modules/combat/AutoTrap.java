package need.clarity.modules.combat;

import com.mojang.blaze3d.vertex.PoseStack;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;
import need.clarity.WorldRenderEvent;
import need.clarity.modules.ModuleBase;
import need.clarity.modules.utility.Targets;
import need.clarity.util.ClarityRenderUtils;
import need.clarity.util.InventoryHelper;
import need.clarity.util.ThemeColors;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;

public class AutoTrap extends ModuleBase {
   private static AutoTrap a;
   private static final long b = 750L;
   private static final int c = 90;
   private BlockPos d = null;
   private int e = -1;
   private static final int f = 4;
   private boolean g = false;
   private int h = 0;
   private int previousHotbarSlot = -1;
   private boolean j = false;
   private final List<AutoTrapPlacedBlock> placedBlocks;
   private static final Field l;
   private int autoSelectedSlot;

   public AutoTrap() {
      super("Auto Trap", "Combat");
      CopyOnWriteArrayList var21 = new CopyOnWriteArrayList();
      this.placedBlocks = var21;
      this.autoSelectedSlot = -1;
      a = this;
      WorldRenderEvent.register(this::a);
   }

   public static AutoTrap a() {
      return a;
   }

   @Override
   public void onDisable() {
      Minecraft var2 = Minecraft.getInstance();
      this.c(var2);
      AimAssist.clearSilentRotation();
      this.b();
   }

   private void b() {
      this.d = null;
      this.e = -1;
      this.h = 0;
      this.g = false;
      this.j = false;
      this.autoSelectedSlot = -1;
      this.placedBlocks.clear();
   }

   @Override
   public void onTick() {
      Minecraft var7 = Minecraft.getInstance();
      if (var7.player != null && var7.level != null && var7.screen == null) {
         int var8 = (int)var7.level.getGameTime();
         if (this.j) {
            if (this.b(var7)) {
               this.previousHotbarSlot = -1;
               this.j = false;
               AimAssist.clearSilentRotation();
            } else {
               if (var8 >= this.h) {
                  this.c(var7);
                  AimAssist.clearSilentRotation();
                  this.j = false;
               }
            }
         } else if (var8 >= this.h) {
            Player var9 = a(var7);
            if (var9 == null) {
               this.d(var7);
            } else {
               boolean var10 = this.getSetting("Block Whitelist", false);
               Set var62;
               if (var10) {
                  var62 = this.c();
               } else {
                  var62 = Collections.emptySet();
               }

               boolean var12 = this.getSetting("Piercing", false);
               List var13 = this.a(var7, var9, var10, var62, var12);
               if (var13.isEmpty()) {
                  if (a(var7, var9)) {
                     if (this.previousHotbarSlot != -1 && !this.j) {
                        this.a(var7, var8);
                     }

                     this.d = null;
                     this.e = -1;
                  }
               } else {
                  String var10000 = this.getSetting("Mode", "Instant");
                  String var57 = "Legit";
                  String var81 = var10000;
                  if (var57.equals(var81)) {
                     this.b(var7, var13, var8);
                  } else {
                     this.a(var7, var13, var8);
                  }
               }
            }
         }
      }
   }

   private void a(Minecraft var1, List<AutoTrapPlacementCandidate> var2, int var3) {
      for (AutoTrapPlacementCandidate var8 : var2) {
         this.b(var1, var8.slot());
         this.a(var1, var8);
      }

      this.a(var1, var3);
      this.d = null;
      this.g = false;
   }

   private void b(Minecraft var1, List<AutoTrapPlacementCandidate> var2, int var3) {
      if (this.previousHotbarSlot != -1 && this.b(var1)) {
         this.previousHotbarSlot = -1;
         this.g = false;
      }

      AutoTrapPlacementCandidate var8 = null;
      if (this.d != null) {
         for (AutoTrapPlacementCandidate var10 : var2) {
            if (var10.pos().equals(this.d)) {
               var8 = var10;
               break;
            }
         }

         if (var8 != null) {
            if (this.e >= 0 && var3 - this.e > 4) {
               var8 = null;
               this.d = null;
               this.e = -1;
               this.g = false;
               if (!var2.isEmpty()) {
                  Iterator var133 = var2.iterator();
                  if (var133.hasNext()) {
                     var8 = (AutoTrapPlacementCandidate)var133.next();
                  }
               }

               if (var8 == null) {
                  return;
               }
            }
         } else {
            this.g = false;
            this.e = -1;
         }
      }

      if (var8 == null) {
         var8 = (AutoTrapPlacementCandidate)var2.get(0);
         this.g = false;
         this.e = -1;
      }

      this.d = var8.pos();
      float[] var134 = a(var1.player.getEyePosition(), var8.hit().getLocation());
      AimAssist.setSilentRotation(var134[0], var134[1]);
      this.b(var1, var8.slot());
      if (!this.g) {
         int var12 = a(a(this.getSetting("Swap Delay_lo", 0), this.getSetting("Swap Delay_hi", 0)));
         this.g = true;
         if (var12 > 0) {
            this.h = var3 + var12;
            return;
         }
      }

      this.a(var1, var8);
      this.e = var3;
      this.h = var3 + 1;
      this.g = false;
   }

   private void a(Minecraft var1, int var2) {
      if (this.previousHotbarSlot != -1) {
         if (!this.getSetting("Swap Back", true)) {
            this.previousHotbarSlot = -1;
         } else {
            int var31 = a(a(this.getSetting("Swap Back Delay_lo", 50), this.getSetting("Swap Back Delay_hi", 150)));
            int var40 = Math.max(1, var31);
            int var33 = var2 + var40;
            this.h = var33;
            this.j = true;
         }
      }
   }

   private static boolean a(Minecraft var0, Player var1) {
      for (BlockPos var10000 : a(var1)) {
         ClientLevel var15 = var0.level;
         BlockPos var3 = var10000;
         if (var15.getBlockState(var3).canBeReplaced()) {
            return false;
         }
      }

      return true;
   }

   private List<AutoTrapPlacementCandidate> a(Minecraft var1, Player var2, boolean var3, Set<String> var4, boolean var5) {
      ArrayList var6 = new ArrayList();
      ArrayList var11 = var6;
      HashSet var18 = new HashSet();
      HashSet var12 = var18;

      for (BlockPos var14 : a(var2)) {
         if (var1.level.getBlockState(var14).canBeReplaced()) {
            int var16 = a(var1, var3, var4);
            if (var16 != -1) {
               BlockHitResult var17 = a(var1, var14, var12, var5);
               if (var17 != null) {
                  AutoTrapPlacementCandidate var47 = new AutoTrapPlacementCandidate(var14, var17, var16);
                  var11.add(var47);
                  var12.add(var14);
               }
            }
         }
      }

      return var11;
   }

   private static List<BlockPos> a(Player var0) {
      BlockPos var5 = BlockPos.containing(var0.getX(), var0.getY(), var0.getZ());
      BlockPos[] var10 = new BlockPos[11];
      BlockPos var25 = var5.below();
      var10[0] = var25;
      BlockPos var27 = var5.north();
      var10[1] = var27;
      BlockPos var29 = var5.south();
      var10[2] = var29;
      BlockPos var31 = var5.east();
      var10[3] = var31;
      BlockPos var33 = var5.west();
      var10[4] = var33;
      BlockPos var36 = var5.north().above();
      var10[5] = var36;
      BlockPos var39 = var5.south().above();
      var10[6] = var39;
      BlockPos var42 = var5.east().above();
      var10[7] = var42;
      BlockPos var45 = var5.west().above();
      var10[8] = var45;
      BlockPos var47 = var5.above(1);
      var10[9] = var47;
      BlockPos var49 = var5.above(2);
      var10[10] = var49;
      return List.of(var10);
   }

   private static BlockHitResult a(Minecraft var0, BlockPos var1, Set<BlockPos> var2, boolean var3) {
      double var12 = var0.player.blockInteractionRange() * var0.player.blockInteractionRange();
      Vec3 var14 = var0.player.getEyePosition();
      Vec3 var15 = Vec3.atCenterOf(var1);

      for (Direction var19 : Direction.values()) {
         BlockPos var20 = var1.relative(var19);
         boolean var10000 = var0.level.getBlockState(var20).isSolid();
         boolean var22 = var2.contains(var20);
         if (var10000 || var22) {
            Direction var23 = var19.getOpposite();
            double var95 = var23.getStepX();
            double var107 = var23.getStepY();
            double var115 = var23.getStepZ();
            Vec3 var57 = new Vec3(var95, var107, var115);
            Vec3 var59 = Vec3.atCenterOf(var20);
            Vec3 var84 = var57.scale(0.5);
            Vec3 var25 = var59.add(var84);
            if (!(var14.distanceToSqr(var25) > var12)) {
               if (var3 || var22) {
                  return new BlockHitResult(var25, var23, var20, false);
               }

               ClientLevel var119 = var0.level;
               Block var9 = Block.OUTLINE;
               Fluid var117 = Fluid.NONE;
               LocalPlayer var118 = var0.player;
               ClipContext var86 = new ClipContext(var14, var15, var9, var117, var118);
               BlockHitResult var26 = var119.clip(var86);
               if (var26.getType() == Type.BLOCK && var26.getBlockPos().equals(var20) && var26.getDirection() == var23) {
                  Vec3 var102 = var26.getLocation();
                  return new BlockHitResult(var102, var23, var20, false);
               }
            }
         }
      }

      return null;
   }

   private static int a(Minecraft var0, boolean var1, Set<String> var2) {
      Inventory var5 = var0.player.getInventory();

      for (int var6 = 0; var6 < 9; var6++) {
         ItemStack var7 = var5.getItem(var6);
         if (!var7.isEmpty() && var7.getItem() instanceof BlockItem) {
            if (!var1 || var2.isEmpty()) {
               return var6;
            }

            String var34 = BuiltInRegistries.ITEM.getKey(var7.getItem()).getPath();
            if (var2.contains(var34)) {
               return var6;
            }
         }
      }

      return -1;
   }

   private Set<String> c() {
      ArrayList var3 = new ArrayList();
      List var10000 = this.getSetting("Whitelist Blocks", var3);
      HashSet var13 = new HashSet();
      HashSet var5 = var13;

      for (Object var7 : var10000) {
         if (var7 instanceof String var36) {
            var5.add(var36);
         } else if (var7 instanceof Map) {
            Object var10 = ((Map)var7).get("id");
            if (var10 != null) {
               var5.add(var10.toString());
            }
         }
      }

      return var5;
   }

   private void a(Minecraft var1, AutoTrapPlacementCandidate var2) {
      if (var1.gameMode.useItemOn(var1.player, InteractionHand.MAIN_HAND, var2.hit()).consumesAction()) {
         var1.player.swing(InteractionHand.MAIN_HAND);
         this.c(var1, 4);
         if (this.getSetting("Render", false)) {
            List var10000 = this.placedBlocks;
            BlockPos var34 = var2.pos();
            long var7 = System.currentTimeMillis();
            AutoTrapPlacedBlock var28 = new AutoTrapPlacedBlock(var34, var7);
            var10000.add(var28);
         }
      }
   }

   private static Player a(Minecraft var0) {
      Player var5 = null;
      double var6 = Double.MAX_VALUE;

      for (Player var9 : var0.level.players()) {
         if (Targets.canTarget(var9, var0.player)) {
            double var10 = var0.player.distanceToSqr(var9);
            if (var10 < var6) {
               var6 = var10;
               var5 = var9;
            }
         }
      }

      return var5;
   }

   private boolean b(Minecraft var1) {
      if (this.autoSelectedSlot != -1 && var1.player != null) {
         boolean var13;
         if (InventoryHelper.getSelected(var1.player.getInventory()) != this.autoSelectedSlot) {
            var13 = true;
         } else {
            var13 = false;
         }

         return var13;
      } else {
         return false;
      }
   }

   private void b(Minecraft var1, int var2) {
      if (this.getSetting("Swap", true)) {
         int var6 = InventoryHelper.getSelected(var1.player.getInventory());
         if (var6 == var2) {
            this.autoSelectedSlot = var2;
         } else {
            if (this.previousHotbarSlot == -1) {
               this.previousHotbarSlot = var6;
            }

            InventoryHelper.setSelected(var1.player.getInventory(), var2);
            this.autoSelectedSlot = var2;
         }
      }
   }

   private void c(Minecraft var1) {
      if (this.previousHotbarSlot >= 0 && var1.player != null) {
         InventoryHelper.setSelected(var1.player.getInventory(), this.previousHotbarSlot);
      }

      this.previousHotbarSlot = -1;
      this.autoSelectedSlot = -1;
   }

   private void d(Minecraft var1) {
      AimAssist.clearSilentRotation();
      this.d = null;
      this.g = false;
      this.h = 0;
   }

   private void a(PoseStack var1, float var2) {
      if (this.isEnabled() && this.getSetting("Render", false)) {
         long var16 = System.currentTimeMillis();
         this.placedBlocks.removeIf(var2x -> {
            boolean var9;
            if (var16 - var2x.placedAtMs() > 750L) {
               var9 = true;
            } else {
               var9 = false;
            }

            return var9;
         });
         if (!this.placedBlocks.isEmpty()) {
            int var18 = a(this.getSetting("Render Color", "#3a7fcc"));

            for (AutoTrapPlacedBlock var20 : this.placedBlocks) {
               long var10000 = var16 - var20.placedAtMs();
               float var57 = 1.0F;
               float var79 = (float)var10000 / 750.0F;
               float var23 = var57 - var79;
               if (!(var23 <= 0.0F)) {
                  int var119 = ((int)(var23 * 90.0F) & 0xFF) << 24 | var18 & 16777215;
                  BlockPos var26 = var20.pos();
                  double var97 = var26.getX();
                  double var101 = var26.getY();
                  double var105 = var26.getZ();
                  double var109 = var26.getX() + 1;
                  double var113 = var26.getY() + 1;
                  double var117 = var26.getZ() + 1;
                  AABB var70 = new AABB(var97, var101, var105, var109, var113, var117);
                  List var87 = List.of(var70);
                  int var99 = var119;
                  ClarityRenderUtils.drawBoxes(var1, var87, var99, 0, true, false);
               }
            }
         }
      }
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

   private void c(Minecraft var1, int var2) {
      if (l != null) {
         try {
            l.setInt(var1, var2);
         } catch (IllegalAccessException var3) {
         }
      }
   }

   private static int a(int var0, int var1) {
      return var0 >= var1 ? var0 : var0 + (int)(Math.random() * (var1 - var0 + 1));
   }

   private static int a(int var0) {
      int var6 = (var0 + 49) / 50;
      return Math.max(0, var6);
   }

   private static int a(String var0) {
      return ThemeColors.resolveRgb(var0, 3833804, false);
   }

   static {
      Field var2 = null;

      try {
         var2 = Minecraft.class.getDeclaredField("rightClickDelay");
         var2.setAccessible(true);
      } catch (NoSuchFieldException var3) {
      }

      l = var2;
   }
}
