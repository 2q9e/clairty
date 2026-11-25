package need.clarity.modules.movement;

import need.clarity.PerFrameEvents;
import need.clarity.api.Hooks;
import need.clarity.modules.ModuleBase;
import need.clarity.modules.combat.AimAssist;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;

public class SpinBot extends ModuleBase {
   public static SpinBot instance;
   private boolean rotationInitialized;
   private int rotationStartTick;
   private float startingYaw;

   public SpinBot() {
      super("Spin Bot", "Movement");
      instance = this;
      Hooks.bool0("SpinBot.clientMode", SpinBot::isClientMode);
      Hooks.dbl1("SpinBot.yaw", value -> yaw(((Number)value).floatValue()));
      PerFrameEvents.register(this::updateRotation);
   }

   @Override
   public void onEnable() {
      this.rotationInitialized = false;
   }

   @Override
   public void onDisable() {
      this.rotationInitialized = false;
   }

   public static boolean isClientMode() {
      SpinBot activeInstance = instance;
      return activeInstance != null
         && activeInstance.isEnabled()
         && "Client".equals(activeInstance.getSetting("Mode", "Server"));
   }

   public static float yaw(float partialTick) {
      SpinBot activeInstance = instance;
      Minecraft minecraft = Minecraft.getInstance();
      return activeInstance != null && minecraft.player != null
         ? activeInstance.calculateYaw(minecraft.player, partialTick)
         : 0.0F;
   }

   private float calculateYaw(LocalPlayer player, float partialTick) {
      if (!this.rotationInitialized) {
         this.rotationInitialized = true;
         this.rotationStartTick = player.tickCount;
         this.startingYaw = player.getYRot();
      }

      float speedDegreesPerTick = Math.max(1.0F, Math.min(180.0F, this.getSetting("Speed", 30.0F)));
      float direction = "Left".equals(this.getSetting("Direction", "Right")) ? -1.0F : 1.0F;

      double rotationDelta = (double)(player.tickCount - this.rotationStartTick + partialTick) * speedDegreesPerTick;
      if (rotationDelta > 360000.0) {
         this.rotationStartTick += (int)(360000.0 / speedDegreesPerTick);
         rotationDelta = (double)(player.tickCount - this.rotationStartTick + partialTick) * speedDegreesPerTick;
      }

      return this.startingYaw + direction * (float)rotationDelta;
   }

   private void updateRotation() {
      if (this.isEnabled()) {
         Minecraft minecraft = Minecraft.getInstance();
         LocalPlayer player = minecraft.player;
         if (player != null && minecraft.level != null) {
            float partialTick = minecraft.getDeltaTracker().getGameTimeDeltaPartialTick(false);
            float targetYaw = this.calculateYaw(player, partialTick);
            if ("Client".equals(this.getSetting("Mode", "Server"))) {
               player.yBodyRotO = targetYaw;
               player.yBodyRot = targetYaw;
               player.yHeadRotO = targetYaw;
               player.yHeadRot = targetYaw;
            } else if (!this.getSetting("Yield To Combat", true) || !AimAssist.hasSilentRotation()) {
               String pitchMode = this.getSetting("Pitch", "Real");
               AimAssist.setSilentRotation(targetYaw, switch (pitchMode) {
                  case "Up" -> -90.0F;
                  case "Down" -> 90.0F;
                  case "Zero" -> 0.0F;
                  default -> player.getXRot();
               });
            }
         } else {
            this.rotationInitialized = false;
         }
      }
   }
}
