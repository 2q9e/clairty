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
      ConcurrentLinkedDeque var12 = new ConcurrentLinkedDeque();
      this.queuedPackets = var12;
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
         Minecraft var3 = Minecraft.getInstance();
         if (var3.player != null && var3.level != null) {
            if (!this.queuedPackets.isEmpty() && !this.movementLockPending && !(var3.screen instanceof AbstractContainerScreen)) {
               this.movementLockPending = true;
               this.movementPacketsAfterAction = 0;
            }
         }
      }
   }

   private void onMovement(MovementEvent var1) {
      if (this.isEnabled()) {
         Minecraft var7 = Minecraft.getInstance();
         if (var7.player != null && var7.level != null) {
            if (this.isGrimMode() && this.movementLockPending) {
               var1.forward = false;
               var1.back = false;
               var1.left = false;
               var1.right = false;
               var1.sprint = false;
            } else {
               Screen var8 = var7.screen;
               if (var8 != null && this.canControlScreen(var8)) {
                  long var9 = var7.getWindow().handle();
                  var1.forward = this.isKeyDown(var9, var7.options.keyUp);
                  var1.back = this.isKeyDown(var9, var7.options.keyDown);
                  var1.left = this.isKeyDown(var9, var7.options.keyLeft);
                  var1.right = this.isKeyDown(var9, var7.options.keyRight);
                  var1.jump = this.isKeyDown(var9, var7.options.keyJump);
                  var1.sneak = this.isKeyDown(var9, var7.options.keyShift);
                  var1.sprint = this.isKeyDown(var9, var7.options.keySprint);
               }
            }
         }
      }
   }

   private void onPacketSend(EventPacketSend var1) {
      if (this.isEnabled() && this.isGrimMode()) {
         if (!this.replayingPackets) {
            Minecraft var5 = Minecraft.getInstance();
            if (var5.player != null && var5.level != null) {
               Packet var6 = var1.getPacket();
               if (!(var5.screen instanceof AbstractContainerScreen)
                  || !(var6 instanceof ServerboundContainerClickPacket)
                     && !(var6 instanceof ServerboundContainerClosePacket)
                     && !(var6 instanceof ServerboundChatPacket)
                     && !(var6 instanceof ServerboundChatCommandPacket)) {
                  if (this.movementLockPending && var6 instanceof ServerboundMovePlayerPacket) {
                     int var49 = this.movementPacketsAfterAction + 1;
                     this.movementPacketsAfterAction = var49;
                     if (this.movementPacketsAfterAction >= 1) {
                        this.replayQueuedPackets();
                        this.movementLockPending = false;
                        this.movementPacketsAfterAction = 0;
                     }
                  }
               } else {
                  this.queuedPackets.add(var6);
                  var1.cancel();
                  this.movementLockPending = true;
                  this.movementPacketsAfterAction = 0;
               }
            }
         }
      }
   }

   private void replayQueuedPackets() {
      Minecraft var3 = Minecraft.getInstance();
      if (var3.player == null) {
         this.queuedPackets.clear();
      } else {
         ClientPacketListener var4 = var3.getConnection();
         if (var4 == null) {
            this.queuedPackets.clear();
         } else {
            this.replayingPackets = true;

            while (!this.queuedPackets.isEmpty()) {
               Packet var5 = this.queuedPackets.poll();
               if (var5 != null) {
                  var4.send(var5);
               }
            }

            this.replayingPackets = false;
         }
      }
   }

   private boolean canControlScreen(Screen var1) {
      if (var1 instanceof InventoryScreen) {
         return true;
      } else if (var1 instanceof CreativeModeInventoryScreen) {
         boolean var15;
         if (!this.isCreativeSearchTab()) {
            var15 = true;
         } else {
            var15 = false;
         }

         return var15;
      } else if (var1 instanceof AbstractContainerScreen) {
         boolean var16;
         if (!this.hasFocusedTextField(var1)) {
            var16 = true;
         } else {
            var16 = false;
         }

         return var16;
      } else {
         return false;
      }
   }

   private boolean isCreativeSearchTab() {
      boolean var3;
      if (CreativeModeInventoryScreenAccessor.getSelectedTab() == CreativeModeTabs.searchTab()) {
         var3 = true;
      } else {
         var3 = false;
      }

      return var3;
   }

   private boolean hasFocusedTextField(Screen var1) {
      Stream var10000 = var1.children().stream();
      Class<EditBox> var3 = EditBox.class;
      return var10000.anyMatch(var3::isInstance);
   }

   private boolean isKeyDown(long var1, KeyMapping var3) {
      Key var7 = ((KeyMappingAccessor)var3).getBoundKey();
      int var8 = var7.getValue();
      if (var7.getType() == Type.MOUSE) {
         boolean var22;
         if (GLFW.glfwGetMouseButton(var1, var8) == 1) {
            var22 = true;
         } else {
            var22 = false;
         }

         return var22;
      } else {
         boolean var18;
         if (GLFW.glfwGetKey(var1, var8) == 1) {
            var18 = true;
         } else {
            var18 = false;
         }

         return var18;
      }
   }

   private boolean isGrimMode() {
      return this.getSetting("Grim", false);
   }
}
