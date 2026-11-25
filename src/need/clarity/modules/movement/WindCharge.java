package need.clarity.modules.movement;

import need.clarity.PerFrameEvents;
import need.clarity.PerMovementEvents;
import need.clarity.PerPacketEvents;
import need.clarity.PerPacketSendEvents;
import need.clarity.api.MovementEvent;
import need.clarity.event.EventPacketReceive;
import need.clarity.event.EventPacketSend;
import need.clarity.modules.ModuleBase;
import need.clarity.modules.ModuleRegistry;
import need.clarity.modules.combat.AimAssist;
import need.clarity.modules.utility.Overtick;
import need.clarity.util.InventoryHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundExplodePacket;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import need.clarity.util.OpaqueControlFlow;

public class WindCharge extends ModuleBase {
   public static WindCharge instance;
   private String phase = "IDLE";
   private int phaseTicks = 0;
   private int shotsFired = 0;
   private boolean blockOverhead = false;
   private float originalYaw;
   private float originalPitch;
   private float targetPitch;
   private float appliedYaw;
   private float appliedPitch;
   private boolean rotationPending = false;
   private int windChargeSlot = -1;
   private int originalSelectedSlot = -1;
   private int lastRequestedSlot = -1;
   private int serverSelectedSlot = -1;
   private boolean jumpRequested = false;
   private boolean enabledOvertickForRoutine = false;
   private int queuedUseCount = 0;
   private volatile boolean serverResponseReceived = false;
   private boolean serverResponseHandled = false;
   private static final int MAX_WAIT_TICKS = 20;

   public WindCharge() {
      super("WindCharge", "Utility");
      instance = this;
      PerFrameEvents.register(this::updateSilentRotation);
      PerMovementEvents.register(this::onMovement);
      PerPacketEvents.register(this::onPacketReceive);
      PerPacketSendEvents.register(this::onPacketSend);
   }

   private void onPacketSend(EventPacketSend event) {
      Packet packet = event.getPacket();
      if (packet instanceof ServerboundSetCarriedItemPacket) {
         int selectedSlot = ((ServerboundSetCarriedItemPacket)packet).getSlot();
         this.serverSelectedSlot = selectedSlot;
      }
   }

   private void onPacketReceive(EventPacketReceive event) {
      if (this.isEnabled()) {
         try {
            Packet packet = event.getPacket();
            boolean responseReceived = packet instanceof ClientboundExplodePacket;
            if (!responseReceived && packet instanceof ClientboundSetEntityMotionPacket motionPacket) {
               Minecraft minecraft = Minecraft.getInstance();
               boolean var26;
               if (minecraft.player != null && motionPacket.getId() == minecraft.player.getId()) {
                  var26 = true;
               } else {
                  var26 = false;
               }

               responseReceived = var26;
            }

            if (responseReceived) {
               this.serverResponseReceived = true;
            }
         } catch (Throwable var27) {
         }
      }
   }

   private void onMovement(MovementEvent event) {
      Minecraft var4 = Minecraft.getInstance();
      if (var4.player != null) {
         if (this.queuedUseCount > 0) {
            int var5 = this.queuedUseCount;
            this.queuedUseCount = 0;

            for (int var6 = 0; var6 < var5; var6++) {
               this.useWindCharge(var4);
            }
         }

         if (this.jumpRequested && this.shouldJump()) {
            if (var4.player.onGround()) {
               event.jump = true;
               this.jumpRequested = false;
            }
         }
      }
   }

   private void updateSilentRotation() {
      if (this.isEnabled() && this.isSilentAimEnabled() && this.rotationPending) {
         if ("IDLE".equals(this.phase) || "DONE".equals(this.phase)) {
            this.rotationPending = false;
         } else if (Minecraft.getInstance().player != null) {
            AimAssist.setSilentRotation(this.appliedYaw, this.appliedPitch);
         }
      }
   }

   private boolean isSilentAimEnabled() {
      return this.getSetting("Silent Aim", true);
   }

   private float configuredTargetPitch() {
      return this.getSetting("Target Pitch", 90.0F);
   }

   private int configuredAimTicks() {
      int var8 = this.getSetting("Aim Ticks", 1);
      return Math.max(1, var8);
   }

   private int configuredRestoreTicks() {
      int var8 = this.getSetting("Restore Ticks", 1);
      return Math.max(1, var8);
   }

   private int configuredShotDelay() {
      int var8 = this.getSetting("Shot Delay", 10);
      return Math.max(0, var8);
   }

   private boolean isComboEnabled() {
      return this.getSetting("Combo", true);
   }

   private int configuredComboCount() {
      int var10 = this.getSetting("Combo Count", 3);
      int var7 = Math.max(2, var10);
      return Math.min(10, var7);
   }

   private boolean shouldJump() {
      return this.getSetting("Jump", true);
   }

   private int configuredUpRange() {
      int var8 = this.getSetting("Up Range", 3);
      return Math.max(1, var8);
   }

   private String configuredMode() {
      return this.getSetting("Mode", "Immediate");
   }

   private int configuredDelay() {
      int var8 = this.getSetting("Delay", 10);
      return Math.max(1, var8);
   }

   @Override
   public void onEnable() {
      Minecraft var5 = Minecraft.getInstance();
      if (var5.player == null) {
         this.setEnabled(false);
      } else {
         this.windChargeSlot = this.findWindChargeSlot();
         if (this.windChargeSlot < 0) {
            this.setEnabled(false);
         } else {
            this.originalSelectedSlot = -1;
            this.serverSelectedSlot = var5.player.getInventory().getSelectedSlot();
            this.originalYaw = var5.player.getYRot();
            this.originalPitch = var5.player.getXRot();
            this.blockOverhead = this.hasBlockAbove();
            float var51;
            if (this.blockOverhead) {
               var51 = -90.0F;
            } else {
               var51 = Math.max(-90.0F, Math.min(90.0F, this.configuredTargetPitch()));
            }

            this.targetPitch = var51;
            this.phase = "AIM";
            this.phaseTicks = 0;
            this.shotsFired = 0;
            this.serverResponseReceived = false;
            this.serverResponseHandled = false;
            this.queuedUseCount = 0;
            this.enableOvertickForRoutine();
         }
      }
   }

   @Override
   public void onDisable() {
      Minecraft var10000 = Minecraft.getInstance();
      this.rotationPending = false;
      this.jumpRequested = false;
      this.queuedUseCount = 0;
      this.restoreOvertickState();
      if (var10000.player != null) {
         this.setSelectedHotbarSlot(this.originalSelectedSlot);
         if (this.isSilentAimEnabled()) {
            AimAssist.clearSilentRotation();
         }
      }

      this.phase = "IDLE";
   }

   private static Overtick getOvertickModule() {
      ModuleBase var7 = ModuleRegistry.get("Overtick");
      Overtick var8;
      if (var7 instanceof Overtick) {
         var8 = (Overtick)var7;
      } else {
         var8 = null;
      }

      return var8;
   }

   private void enableOvertickForRoutine() {
      Overtick var3 = getOvertickModule();
      if (var3 != null) {
         boolean var12;
         if (!var3.isEnabled()) {
            var12 = true;
         } else {
            var12 = false;
         }

         this.enabledOvertickForRoutine = var12;
         if (this.enabledOvertickForRoutine) {
            try {
               var3.setEnabled(true);
            } catch (Throwable var13) {
            }
         }
      }
   }

   private void restoreOvertickState() {
      if (this.enabledOvertickForRoutine) {
         Overtick overtick = getOvertickModule();
         if (overtick != null) {
            try {
               overtick.flushQueuedPackets();
            } catch (Throwable var6) {
            }

            try {
               overtick.prepareForDisable();
            } catch (Throwable var5) {
            }

            if (overtick.isEnabled()) {
               try {
                  overtick.setEnabled(false);
               } catch (Throwable var4) {
               }
            }
         }

         this.enabledOvertickForRoutine = false;
      }
   }

   @Override
   public void onTick() {
      Minecraft var5 = Minecraft.getInstance();
      if (var5.player != null && var5.level != null) {
         String var6 = this.phase;
         byte var7 = -1;
         int var260 = var6.hashCode() ^ 1924002562;
         switch (OpaqueControlFlow.transformSwitchKey(var260)) {
            case 38050507:
               if (var6.equals("SWITCH")) {
                  var7 = 1;
               }
               break;
            case 189644442:
               if (var6.equals("RESTORE")) {
                  var7 = 5;
               }
               break;
            case 232976323:
               if (var6.equals("WAIT")) {
                  var7 = 3;
               }
               break;
            case 233904665:
               if (var6.equals("FIRE")) {
                  var7 = 2;
               }
               break;
            case 233996533:
               if (var6.equals("DONE")) {
                  var7 = 6;
               }
               break;
            case 234176234:
               if (var6.equals("JUMP")) {
                  var7 = 4;
               }
               break;
            case 237976006:
               if (var6.equals("AIM")) {
                  var7 = 0;
               }
         }

         var260 = var7 ^ 1800453446;
         switch (OpaqueControlFlow.transformSwitchKey(var260)) {
            case 267126241:
               if (this.phaseTicks == 0) {
                  this.setSelectedHotbarSlot(this.originalSelectedSlot);
               }

               int var198 = this.phaseTicks + 1;
               this.phaseTicks = var198;
               float var253 = Math.min(1.0F, (float)this.phaseTicks / this.configuredRestoreTicks());
               float var255 = this.targetPitch + (this.originalPitch - this.targetPitch) * var253;
               this.applyRotation(this.originalYaw, this.snapRotationToSensitivity(var255));
               if (this.phaseTicks >= this.configuredRestoreTicks()) {
                  this.applyRotation(this.originalYaw, this.originalPitch);
                  if (this.isSilentAimEnabled()) {
                     AimAssist.clearSilentRotation();
                  }

                  this.phase = "DONE";
               }
               break;
            case 267126243:
               if (this.phaseTicks == 0) {
                  this.applyRotation(this.originalYaw, this.snapRotationToSensitivity(this.targetPitch));
                  int var160 = this.queuedUseCount + 1;
                  this.queuedUseCount = var160;
                  int var162 = this.shotsFired + 1;
                  this.shotsFired = var162;
               }

               if (this.isComboEnabled() && this.shotsFired < this.configuredComboCount()) {
                  int var166 = this.phaseTicks + 1;
                  this.phaseTicks = var166;
                  if (this.phaseTicks > this.configuredShotDelay()) {
                     this.phaseTicks = 0;
                  }
               } else {
                  this.phaseTicks = 0;
                  if (!"Hold".equalsIgnoreCase(this.configuredMode())) {
                     this.restoreOvertickState();
                  }

                  this.restorePlayerRotation();
                  this.phase = "WAIT";
               }
               break;
            case 267126245:
               int var137 = this.phaseTicks + 1;
               this.phaseTicks = var137;
               boolean var8 = "Hold".equalsIgnoreCase(this.configuredMode());
               Overtick overtick = getOvertickModule();
               if (this.serverResponseReceived && !this.serverResponseHandled) {
                  this.jumpRequested = true;
                  this.serverResponseHandled = true;
                  this.phaseTicks = 0;
               } else if (var8) {
                  if (overtick == null || !overtick.hasQueuedPackets()) {
                     this.serverResponseReceived = false;
                     this.serverResponseHandled = false;
                     this.restoreOvertickState();
                     this.phaseTicks = 0;
                     this.phase = "RESTORE";
                  }
               } else if (this.serverResponseHandled) {
                  this.serverResponseReceived = false;
                  this.serverResponseHandled = false;
                  this.phaseTicks = 0;
                  this.phase = "RESTORE";
               }

               int var10000 = this.phaseTicks;
               int var223 = this.configuredDelay();
               if (var10000 > Math.max(MAX_WAIT_TICKS, var223) && !this.serverResponseReceived && !this.serverResponseHandled) {
                  this.restoreOvertickState();
                  this.phaseTicks = 0;
                  String var148;
                  if (this.shouldJump()) {
                     var148 = "JUMP";
                  } else {
                     var148 = "RESTORE";
                  }

                  this.phase = var148;
               }
               break;
            case 267126247:
               int var179 = this.phaseTicks + 1;
               this.phaseTicks = var179;
               float var252 = Math.min(1.0F, (float)this.phaseTicks / this.configuredAimTicks());
               float var254 = this.originalPitch + (this.targetPitch - this.originalPitch) * var252;
               this.applyRotation(this.originalYaw, this.snapRotationToSensitivity(var254));
               if (this.phaseTicks >= this.configuredAimTicks()) {
                  this.phaseTicks = 0;
                  this.phase = "SWITCH";
               }
               break;
            case 267126249:
               if (this.shotsFired == 0) {
                  this.setSelectedHotbarSlot(this.windChargeSlot);
               }

               this.phaseTicks = 0;
               this.phase = "FIRE";
               break;
            case 267126268:
               this.setEnabled(false);
               break;
            case 267126271:
               this.jumpRequested = true;
               this.phase = "RESTORE";
         }
      } else {
         this.rotationPending = false;
         if (this.isEnabled()) {
            this.setEnabled(false);
         }
      }
   }

   private void applyRotation(float yaw, float pitch) {
      Minecraft var5 = Minecraft.getInstance();
      if (var5.player != null) {
         this.appliedYaw = yaw;
         this.appliedPitch = pitch;
         this.rotationPending = true;
         if (this.isSilentAimEnabled()) {
            AimAssist.setSilentRotation(yaw, pitch);
         } else {
            var5.player.setYRot(yaw);
            var5.player.setXRot(pitch);
         }
      }
   }

   private float snapRotationToSensitivity(float pitch) {
      Minecraft var4 = Minecraft.getInstance();

      float var5;
      try {
         float var8 = (float)((Double)var4.options.sensitivity().get()).doubleValue() * 0.6F + 0.2F;
         var5 = var8 * var8 * var8 * 8.0F * 0.15F;
      } catch (Throwable var9) {
         var5 = 0.15F;
      }

      return var5 < 1.0E-4F ? pitch : Math.round(pitch / var5) * var5;
   }

   private void useWindCharge(Minecraft minecraft) {
      try {
         LocalPlayer player = minecraft.player;
         if (player == null || minecraft.gameMode == null) {
            return;
         }

         if (player.isUsingItem()) {
            player.stopUsingItem();
         }

         minecraft.gameMode.useItem(player, InteractionHand.MAIN_HAND);
      } catch (Throwable var6) {
      }
   }

   private void restorePlayerRotation() {
      Minecraft var3 = Minecraft.getInstance();
      if (var3.player != null) {
         var3.player.setYRot(this.originalYaw);
         var3.player.setXRot(this.originalPitch);
      }
   }

   private boolean hasBlockAbove() {
      Minecraft var4 = Minecraft.getInstance();
      if (var4.player != null && var4.level != null) {
         BlockPos var5 = var4.player.blockPosition();

         for (int var6 = 1; var6 <= this.configuredUpRange(); var6++) {
            BlockState var7 = var4.level.getBlockState(var5.above(var6));
            if (var7 != null && !var7.isAir()) {
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   private int findWindChargeSlot() {
      Minecraft var3 = Minecraft.getInstance();
      if (var3.player == null) {
         return -1;
      } else {
         Inventory var4 = var3.player.getInventory();

         for (int var5 = 0; var5 < 9; var5++) {
            ItemStack var6 = var4.getItem(var5);
            if (!var6.isEmpty() && String.valueOf(var6.getItem().getDescriptionId()).contains("wind_charge")) {
               return var5;
            }
         }

         return -1;
      }
   }

   private void setSelectedHotbarSlot(int slot) {
      if (slot >= 0 && slot <= 8) {
         Minecraft var4 = Minecraft.getInstance();
         if (var4.player != null) {
            if (this.originalSelectedSlot == -1) {
               this.originalSelectedSlot = var4.player.getInventory().getSelectedSlot();
            }

            if (slot != this.serverSelectedSlot && slot != this.lastRequestedSlot) {
               this.lastRequestedSlot = slot;

               try {
                  InventoryHelper.setSelected(var4.player.getInventory(), slot);
               } catch (Throwable var5) {
               }
            }
         }
      }
   }
}
