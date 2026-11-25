package need.clarity.modules.movement;

import com.mojang.blaze3d.platform.InputConstants.Key;
import com.mojang.blaze3d.platform.InputConstants.Type;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedDeque;
import java.util.stream.Stream;
import need.clarity.PerMovementEvents;
import need.clarity.PerPacketSendEvents;
import need.clarity.api.MovementEvent;
import need.clarity.event.EventPacketSend;
import need.clarity.mixin.CreativeModeInventoryScreenAccessor;
import need.clarity.mixin.KeyMappingAccessor;
import need.clarity.modules.ModuleBase;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerboundChatCommandPacket;
import net.minecraft.network.protocol.game.ServerboundChatPacket;
import net.minecraft.network.protocol.game.ServerboundContainerClickPacket;
import net.minecraft.network.protocol.game.ServerboundContainerClosePacket;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.world.item.CreativeModeTabs;
import org.lwjgl.glfw.GLFW;

public class InventoryWalk extends ModuleBase {
   private final Queue<Packet<?>> queuedPackets;
   private boolean replayingPackets;
   private boolean movementLockPending;
   private int movementPacketsAfterAction;

   public InventoryWalk() {
      super("Inventory Walk", "Movement");
      this.queuedPackets = new ConcurrentLinkedDeque<>();
      this.replayingPackets = false;
      this.movementLockPending = false;
      this.movementPacketsAfterAction = 0;
      PerMovementEvents.register(this::onMovement);
      PerPacketSendEvents.register(this::onPacketSend);
   }

   @Override
   public void onDisable() {
      this.replayQueuedPackets();
      this.movementLockPending = false;
      this.movementPacketsAfterAction = 0;
   }

   @Override
   public void onEnable() {
      this.queuedPackets.clear();
      this.movementLockPending = false;
      this.movementPacketsAfterAction = 0;
   }

   @Override
   public void onTick() {
      if (this.isEnabled() && this.isGrimMode()) {
         Minecraft minecraft = Minecraft.getInstance();
         if (minecraft.player != null && minecraft.level != null) {
            if (!this.queuedPackets.isEmpty() && !this.movementLockPending && !(minecraft.screen instanceof AbstractContainerScreen)) {
               this.movementLockPending = true;
               this.movementPacketsAfterAction = 0;
            }
         }
      }
   }

   private void onMovement(MovementEvent movementEvent) {
      if (this.isEnabled()) {
         Minecraft minecraft = Minecraft.getInstance();
         if (minecraft.player != null && minecraft.level != null) {
            if (this.isGrimMode() && this.movementLockPending) {
               movementEvent.forward = false;
               movementEvent.back = false;
               movementEvent.left = false;
               movementEvent.right = false;
               movementEvent.sprint = false;
            } else {
               Screen screen = minecraft.screen;
               if (screen != null && this.canControlScreen(screen)) {
                  long windowHandle = minecraft.getWindow().handle();
                  movementEvent.forward = this.isKeyDown(windowHandle, minecraft.options.keyUp);
                  movementEvent.back = this.isKeyDown(windowHandle, minecraft.options.keyDown);
                  movementEvent.left = this.isKeyDown(windowHandle, minecraft.options.keyLeft);
                  movementEvent.right = this.isKeyDown(windowHandle, minecraft.options.keyRight);
                  movementEvent.jump = this.isKeyDown(windowHandle, minecraft.options.keyJump);
                  movementEvent.sneak = this.isKeyDown(windowHandle, minecraft.options.keyShift);
                  movementEvent.sprint = this.isKeyDown(windowHandle, minecraft.options.keySprint);
               }
            }
         }
      }
   }

   private void onPacketSend(EventPacketSend packetSendEvent) {
      if (this.isEnabled() && this.isGrimMode()) {
         if (!this.replayingPackets) {
            Minecraft minecraft = Minecraft.getInstance();
            if (minecraft.player != null && minecraft.level != null) {
               Packet<?> packet = packetSendEvent.getPacket();
               if (!(minecraft.screen instanceof AbstractContainerScreen)
                  || !(packet instanceof ServerboundContainerClickPacket)
                     && !(packet instanceof ServerboundContainerClosePacket)
                     && !(packet instanceof ServerboundChatPacket)
                     && !(packet instanceof ServerboundChatCommandPacket)) {
                  if (this.movementLockPending && packet instanceof ServerboundMovePlayerPacket) {
                     this.movementPacketsAfterAction++;
                     if (this.movementPacketsAfterAction >= 1) {
                        this.replayQueuedPackets();
                        this.movementLockPending = false;
                        this.movementPacketsAfterAction = 0;
                     }
                  }
               } else {
                  this.queuedPackets.add(packet);
                  packetSendEvent.cancel();
                  this.movementLockPending = true;
                  this.movementPacketsAfterAction = 0;
               }
            }
         }
      }
   }

   private void replayQueuedPackets() {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.player == null) {
         this.queuedPackets.clear();
      } else {
         ClientPacketListener connection = minecraft.getConnection();
         if (connection == null) {
            this.queuedPackets.clear();
         } else {
            this.replayingPackets = true;

            while (!this.queuedPackets.isEmpty()) {
               Packet<?> queuedPacket = this.queuedPackets.poll();
               if (queuedPacket != null) {
                  connection.send(queuedPacket);
               }
            }

            this.replayingPackets = false;
         }
      }
   }

   private boolean canControlScreen(Screen screen) {
      if (screen instanceof InventoryScreen) {
         return true;
      } else if (screen instanceof CreativeModeInventoryScreen) {
         return !this.isCreativeSearchTab();
      } else if (screen instanceof AbstractContainerScreen) {
         return !this.containsTextInput(screen);
      } else {
         return false;
      }
   }

   private boolean isCreativeSearchTab() {
      return CreativeModeInventoryScreenAccessor.getSelectedTab() == CreativeModeTabs.searchTab();
   }

   private boolean containsTextInput(Screen screen) {
      Stream<?> screenChildren = screen.children().stream();
      return screenChildren.anyMatch(EditBox.class::isInstance);
   }

   private boolean isKeyDown(long windowHandle, KeyMapping keyMapping) {
      Key boundKey = ((KeyMappingAccessor)keyMapping).getBoundKey();
      int keyCode = boundKey.getValue();
      if (boundKey.getType() == Type.MOUSE) {
         return GLFW.glfwGetMouseButton(windowHandle, keyCode) == 1;
      } else {
         return GLFW.glfwGetKey(windowHandle, keyCode) == 1;
      }
   }

   private boolean isGrimMode() {
      return this.getSetting("Grim", false);
   }
}
