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

public class WindCharge extends ModuleBase {
   public static WindCharge instance;
   private Phase phase = Phase.IDLE;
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
               boolean isMotionForLocalPlayer;
               if (minecraft.player != null && motionPacket.getId() == minecraft.player.getId()) {
                  isMotionForLocalPlayer = true;
               } else {
                  isMotionForLocalPlayer = false;
               }

               responseReceived = isMotionForLocalPlayer;
            }

            if (responseReceived) {
               this.serverResponseReceived = true;
            }
         } catch (Throwable ignored) {
         }
      }
   }

   private void onMovement(MovementEvent event) {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.player != null) {
         if (this.queuedUseCount > 0) {
            int queuedUseCount = this.queuedUseCount;
            this.queuedUseCount = 0;

            for (int useIndex = 0; useIndex < queuedUseCount; useIndex++) {
               this.useWindCharge(minecraft);
            }
         }

         if (this.jumpRequested && this.shouldJump()) {
            if (minecraft.player.onGround()) {
               event.jump = true;
               this.jumpRequested = false;
            }
         }
      }
   }

   private void updateSilentRotation() {
      if (this.isEnabled() && this.isSilentAimEnabled() && this.rotationPending) {
         if (this.phase == Phase.IDLE || this.phase == Phase.DONE) {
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
      int configuredTicks = this.getSetting("Aim Ticks", 1);
      return Math.max(1, configuredTicks);
   }

   private int configuredRestoreTicks() {
      int configuredTicks = this.getSetting("Restore Ticks", 1);
      return Math.max(1, configuredTicks);
   }

   private int configuredShotDelay() {
      int configuredTicks = this.getSetting("Shot Delay", 10);
      return Math.max(0, configuredTicks);
   }

   private boolean isComboEnabled() {
      return this.getSetting("Combo", true);
   }

   private int configuredComboCount() {
      int configuredCount = this.getSetting("Combo Count", 3);
      int minimumCount = Math.max(2, configuredCount);
      return Math.min(10, minimumCount);
   }

   private boolean shouldJump() {
      return this.getSetting("Jump", true);
   }

   private int configuredUpRange() {
      int configuredRange = this.getSetting("Up Range", 3);
      return Math.max(1, configuredRange);
   }

   private String configuredMode() {
      return this.getSetting("Mode", "Immediate");
   }

   private int configuredDelay() {
      int configuredTicks = this.getSetting("Delay", 10);
      return Math.max(1, configuredTicks);
   }

   @Override
   public void onEnable() {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.player == null) {
         this.setEnabled(false);
      } else {
         this.windChargeSlot = this.findWindChargeSlot();
         if (this.windChargeSlot < 0) {
            this.setEnabled(false);
         } else {
            this.originalSelectedSlot = -1;
            this.serverSelectedSlot = minecraft.player.getInventory().getSelectedSlot();
            this.originalYaw = minecraft.player.getYRot();
            this.originalPitch = minecraft.player.getXRot();
            this.blockOverhead = this.hasBlockAbove();
            float targetPitch;
            if (this.blockOverhead) {
               targetPitch = -90.0F;
            } else {
               targetPitch = Math.max(-90.0F, Math.min(90.0F, this.configuredTargetPitch()));
            }

            this.targetPitch = targetPitch;
            this.phase = Phase.AIM;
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
      Minecraft minecraft = Minecraft.getInstance();
      this.rotationPending = false;
      this.jumpRequested = false;
      this.queuedUseCount = 0;
      this.restoreOvertickState();
      if (minecraft.player != null) {
         this.setSelectedHotbarSlot(this.originalSelectedSlot);
         if (this.isSilentAimEnabled()) {
            AimAssist.clearSilentRotation();
         }
      }

      this.phase = Phase.IDLE;
   }

   private static Overtick getOvertickModule() {
      ModuleBase module = ModuleRegistry.get("Overtick");
      Overtick overtick;
      if (module instanceof Overtick overtickModule) {
         overtick = overtickModule;
      } else {
         overtick = null;
      }

      return overtick;
   }

   private void enableOvertickForRoutine() {
      Overtick overtick = getOvertickModule();
      if (overtick != null) {
         this.enabledOvertickForRoutine = !overtick.isEnabled();
         if (this.enabledOvertickForRoutine) {
            try {
               overtick.setEnabled(true);
            } catch (Throwable ignored) {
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
            } catch (Throwable ignored) {
            }

            try {
               overtick.prepareForDisable();
            } catch (Throwable ignored) {
            }

            if (overtick.isEnabled()) {
               try {
                  overtick.setEnabled(false);
               } catch (Throwable ignored) {
               }
            }
         }

         this.enabledOvertickForRoutine = false;
      }
   }

   @Override
   public void onTick() {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.player != null && minecraft.level != null) {
         switch (this.phase) {
            case RESTORE -> {
               if (this.phaseTicks == 0) {
                  this.setSelectedHotbarSlot(this.originalSelectedSlot);
               }

               this.phaseTicks = this.phaseTicks + 1;
               float restoreProgress = Math.min(1.0F, (float)this.phaseTicks / this.configuredRestoreTicks());
               float interpolatedPitch = this.targetPitch + (this.originalPitch - this.targetPitch) * restoreProgress;
               this.applyRotation(this.originalYaw, this.snapRotationToSensitivity(interpolatedPitch));
               if (this.phaseTicks >= this.configuredRestoreTicks()) {
                  this.applyRotation(this.originalYaw, this.originalPitch);
                  if (this.isSilentAimEnabled()) {
                     AimAssist.clearSilentRotation();
                  }

                  this.phase = Phase.DONE;
               }
            }
            case FIRE -> {
               if (this.phaseTicks == 0) {
                  this.applyRotation(this.originalYaw, this.snapRotationToSensitivity(this.targetPitch));
                  this.queuedUseCount = this.queuedUseCount + 1;
                  this.shotsFired = this.shotsFired + 1;
               }

               if (this.isComboEnabled() && this.shotsFired < this.configuredComboCount()) {
                  this.phaseTicks = this.phaseTicks + 1;
                  if (this.phaseTicks > this.configuredShotDelay()) {
                     this.phaseTicks = 0;
                  }
               } else {
                  this.phaseTicks = 0;
                  if (!"Hold".equalsIgnoreCase(this.configuredMode())) {
                     this.restoreOvertickState();
                  }

                  this.restorePlayerRotation();
                  this.phase = Phase.WAIT;
               }
            }
            case WAIT -> {
               this.phaseTicks = this.phaseTicks + 1;
               boolean holdMode = "Hold".equalsIgnoreCase(this.configuredMode());
               Overtick overtick = getOvertickModule();
               if (this.serverResponseReceived && !this.serverResponseHandled) {
                  this.jumpRequested = true;
                  this.serverResponseHandled = true;
                  this.phaseTicks = 0;
               } else if (holdMode) {
                  if (overtick == null || !overtick.hasQueuedPackets()) {
                     this.serverResponseReceived = false;
                     this.serverResponseHandled = false;
                     this.restoreOvertickState();
                     this.phaseTicks = 0;
                     this.phase = Phase.RESTORE;
                  }
               } else if (this.serverResponseHandled) {
                  this.serverResponseReceived = false;
                  this.serverResponseHandled = false;
                  this.phaseTicks = 0;
                  this.phase = Phase.RESTORE;
               }

               int maximumWaitTicks = Math.max(MAX_WAIT_TICKS, this.configuredDelay());
               if (this.phaseTicks > maximumWaitTicks && !this.serverResponseReceived && !this.serverResponseHandled) {
                  this.restoreOvertickState();
                  this.phaseTicks = 0;
                  if (this.shouldJump()) {
                     this.phase = Phase.JUMP;
                  } else {
                     this.phase = Phase.RESTORE;
                  }
               }
            }
            case AIM -> {
               this.phaseTicks = this.phaseTicks + 1;
               float aimProgress = Math.min(1.0F, (float)this.phaseTicks / this.configuredAimTicks());
               float interpolatedPitch = this.originalPitch + (this.targetPitch - this.originalPitch) * aimProgress;
               this.applyRotation(this.originalYaw, this.snapRotationToSensitivity(interpolatedPitch));
               if (this.phaseTicks >= this.configuredAimTicks()) {
                  this.phaseTicks = 0;
                  this.phase = Phase.SWITCH;
               }
            }
            case SWITCH -> {
               if (this.shotsFired == 0) {
                  this.setSelectedHotbarSlot(this.windChargeSlot);
               }

               this.phaseTicks = 0;
               this.phase = Phase.FIRE;
            }
            case DONE -> {
               this.setEnabled(false);
            }
            case JUMP -> {
               this.jumpRequested = true;
               this.phase = Phase.RESTORE;
            }
            case IDLE -> {
            }
         }
      } else {
         this.rotationPending = false;
         if (this.isEnabled()) {
            this.setEnabled(false);
         }
      }
   }

   private void applyRotation(float yaw, float pitch) {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.player != null) {
         this.appliedYaw = yaw;
         this.appliedPitch = pitch;
         this.rotationPending = true;
         if (this.isSilentAimEnabled()) {
            AimAssist.setSilentRotation(yaw, pitch);
         } else {
            minecraft.player.setYRot(yaw);
            minecraft.player.setXRot(pitch);
         }
      }
   }

   private float snapRotationToSensitivity(float pitch) {
      Minecraft minecraft = Minecraft.getInstance();

      float sensitivityStep;
      try {
         float normalizedSensitivity = (float)((Double)minecraft.options.sensitivity().get()).doubleValue() * 0.6F + 0.2F;
         sensitivityStep = normalizedSensitivity * normalizedSensitivity * normalizedSensitivity * 8.0F * 0.15F;
      } catch (Throwable ignored) {
         sensitivityStep = 0.15F;
      }

      return sensitivityStep < 1.0E-4F ? pitch : Math.round(pitch / sensitivityStep) * sensitivityStep;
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
      } catch (Throwable ignored) {
      }
   }

   private void restorePlayerRotation() {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.player != null) {
         minecraft.player.setYRot(this.originalYaw);
         minecraft.player.setXRot(this.originalPitch);
      }
   }

   private boolean hasBlockAbove() {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.player != null && minecraft.level != null) {
         BlockPos playerBlockPosition = minecraft.player.blockPosition();

         for (int verticalOffset = 1; verticalOffset <= this.configuredUpRange(); verticalOffset++) {
            BlockState blockState = minecraft.level.getBlockState(playerBlockPosition.above(verticalOffset));
            if (blockState != null && !blockState.isAir()) {
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   private int findWindChargeSlot() {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.player == null) {
         return -1;
      } else {
         Inventory inventory = minecraft.player.getInventory();

         for (int hotbarSlot = 0; hotbarSlot < 9; hotbarSlot++) {
            ItemStack itemStack = inventory.getItem(hotbarSlot);
            if (!itemStack.isEmpty() && String.valueOf(itemStack.getItem().getDescriptionId()).contains("wind_charge")) {
               return hotbarSlot;
            }
         }

         return -1;
      }
   }

   private void setSelectedHotbarSlot(int slot) {
      if (slot >= 0 && slot <= 8) {
         Minecraft minecraft = Minecraft.getInstance();
         if (minecraft.player != null) {
            if (this.originalSelectedSlot == -1) {
               this.originalSelectedSlot = minecraft.player.getInventory().getSelectedSlot();
            }

            if (slot != this.serverSelectedSlot && slot != this.lastRequestedSlot) {
               this.lastRequestedSlot = slot;

               try {
                  InventoryHelper.setSelected(minecraft.player.getInventory(), slot);
               } catch (Throwable ignored) {
               }
            }
         }
      }
   }

   private enum Phase {
      IDLE,
      AIM,
      SWITCH,
      FIRE,
      WAIT,
      JUMP,
      RESTORE,
      DONE
   }
}
