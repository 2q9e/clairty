package need.clarity.modules.movement;

import need.clarity.PerFrameEvents;
import need.clarity.api.Hooks;
import need.clarity.modules.ModuleBase;
import need.clarity.modules.combat.AimAssist;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import need.clarity.util.OpaqueControlFlow;

public class SpinBot extends ModuleBase {
   public static SpinBot instance;
   private boolean rotationStarted;
   private int startTick;
   private float initialYaw;

   public SpinBot() {
      super("Spin Bot", "Movement");
      instance = this;
      Hooks.bool0("SpinBot.clientMode", SpinBot::isClientMode);
      Hooks.dbl1("SpinBot.yaw", var0 -> yaw(((Number)var0).floatValue()));
      PerFrameEvents.register(this::updateRotation);
   }

   @Override
   public void onEnable() {
      this.rotationStarted = false;
   }

   @Override
   public void onDisable() {
      this.rotationStarted = false;
   }

   public static boolean isClientMode() {
      SpinBot var4 = instance;
      boolean var10;
      if (var4 != null && var4.isEnabled() && "Client".equals(var4.getSetting("Mode", "Server"))) {
         var10 = true;
      } else {
         var10 = false;
      }

      return var10;
   }

   public static float yaw(float var0) {
      SpinBot var4 = instance;
      Minecraft var5 = Minecraft.getInstance();
      return var4 != null && var5.player != null ? var4.calculateYaw(var5.player, var0) : 0.0F;
   }

   private float calculateYaw(LocalPlayer player, float partialTick) {
      if (!this.rotationStarted) {
         this.rotationStarted = true;
         this.startTick = player.tickCount;
         this.initialYaw = player.getYRot();
      }

      float var8 = Math.max(1.0F, Math.min(180.0F, this.getSetting("Speed", 30.0F)));
      float var57;
      if ("Left".equals(this.getSetting("Direction", "Right"))) {
         var57 = -1.0F;
      } else {
         var57 = 1.0F;
      }

      double var12 = (double)(player.tickCount - this.startTick + partialTick) * var8;
      if (var12 > 360000.0) {
         int var10000 = (int)(360000.0 / var8);
         int var69 = this.startTick;
         int var88 = var10000;
         int var70 = var69 + var88;
         this.startTick = var70;
         var12 = (double)(player.tickCount - this.startTick + partialTick) * var8;
      }

      return this.initialYaw + var57 * (float)var12;
   }

   private void updateRotation() {
      if (this.isEnabled()) {
         Minecraft var5 = Minecraft.getInstance();
         LocalPlayer var6 = var5.player;
         if (var6 != null && var5.level != null) {
            float var3 = var5.getDeltaTracker().getGameTimeDeltaPartialTick(false);
            float var8 = this.calculateYaw(var6, var3);
            if ("Client".equals(this.getSetting("Mode", "Server"))) {
               var6.yBodyRotO = var8;
               var6.yBodyRot = var8;
               var6.yHeadRotO = var8;
               var6.yHeadRot = var8;
            } else if (!this.getSetting("Yield To Combat", true) || !AimAssist.hasSilentRotation()) {
               String var11 = this.getSetting("Pitch", "Real");
               byte var12 = -1;
               int var79 = var11.hashCode() ^ 1179213352;
               switch (OpaqueControlFlow.transformSwitchKey(var79)) {
                  case 137254293:
                     if (var11.equals("Up")) {
                        var12 = 1;
                     }
                     break;
                  case 140533905:
                     if (var11.equals("Zero")) {
                        var12 = 2;
                     }
                     break;
                  case 141342476:
                     if (var11.equals("Down")) {
                        var12 = 0;
                     }
               }

               var79 = var12 ^ 351982638;

               AimAssist.setSilentRotation(var8, switch (OpaqueControlFlow.transformSwitchKey(var79)) {
                  case 145092577 -> -90.0F;
                  case 145092579 -> 90.0F;
                  case 145092591 -> 0.0F;
                  default -> var6.getXRot();
               });
            }
         } else {
            this.rotationStarted = false;
         }
      }
   }
}
