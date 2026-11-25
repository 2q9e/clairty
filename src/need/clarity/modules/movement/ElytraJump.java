package need.clarity.modules.movement;

import need.clarity.modules.ModuleBase;
import need.clarity.util.ContainerScreenHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket.Action;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

public class ElytraJump extends ModuleBase {
   private static final String AUTO_SWAP_SETTING = "Auto Swap";
   private boolean jumpAssistActive = false;

   public ElytraJump() {
      super("Elytra Jump", "Movement");
   }

   private int findContainerSlot(Item itemToFind) {
      Minecraft minecraft = Minecraft.getInstance();
      int containerSlot = -1;

      for (int inventorySlot = 0; inventorySlot < 36; inventorySlot++) {
         if (minecraft.player.getInventory().getItem(inventorySlot).getItem() == itemToFind) {
            containerSlot = inventorySlot;
            break;
         }
      }

      if (containerSlot < 9 && containerSlot != -1) {
         containerSlot += 36;
      }

      return containerSlot;
   }

   private int findChestplateSlot() {
      Minecraft minecraft = Minecraft.getInstance();
      Item[] chestplatePriority = {
         Items.NETHERITE_CHESTPLATE,
         Items.DIAMOND_CHESTPLATE,
         Items.GOLDEN_CHESTPLATE,
         Items.IRON_CHESTPLATE,
         Items.LEATHER_CHESTPLATE,
         Items.CHAINMAIL_CHESTPLATE
      };

      for (Item chestplate : chestplatePriority) {
         for (int inventorySlot = 0; inventorySlot < 36; inventorySlot++) {
            if (minecraft.player.getInventory().getItem(inventorySlot).getItem() == chestplate) {
               if (inventorySlot < 9) {
                  inventorySlot += 36;
               }

               return inventorySlot;
            }
         }
      }

      return -1;
   }

   private void swapElytraIntoChestSlot() {
      Minecraft minecraft = Minecraft.getInstance();
      int elytraContainerSlot = this.findContainerSlot(Items.ELYTRA);
      if (elytraContainerSlot != -1 && minecraft.gameMode != null) {
         int inventorySlot;
         if (elytraContainerSlot >= 36) {
            inventorySlot = elytraContainerSlot - 36;
         } else {
            inventorySlot = elytraContainerSlot;
         }

         int menuSlot;
         if (inventorySlot < 9) {
            menuSlot = inventorySlot + 36;
         } else {
            menuSlot = inventorySlot;
         }

         MultiPlayerGameMode gameMode = minecraft.gameMode;
         int containerId = minecraft.player.inventoryMenu.containerId;
         LocalPlayer player = minecraft.player;
         ContainerScreenHelper.shiftClick(gameMode, containerId, menuSlot, player);
      }
   }

   private void restoreChestArmor() {
      Minecraft minecraft = Minecraft.getInstance();
      int chestplateContainerSlot = this.findChestplateSlot();
      if (chestplateContainerSlot != -1 && minecraft.gameMode != null) {
         int inventorySlot;
         if (chestplateContainerSlot >= 36) {
            inventorySlot = chestplateContainerSlot - 36;
         } else {
            inventorySlot = chestplateContainerSlot;
         }

         int menuSlot;
         if (inventorySlot < 9) {
            menuSlot = inventorySlot + 36;
         } else {
            menuSlot = inventorySlot;
         }

         MultiPlayerGameMode gameMode = minecraft.gameMode;
         int containerId = minecraft.player.inventoryMenu.containerId;
         LocalPlayer player = minecraft.player;
         ContainerScreenHelper.shiftClick(gameMode, containerId, menuSlot, player);
      }
   }

   @Override
   public void onEnable() {
      this.jumpAssistActive = false;
      if (this.getSetting(AUTO_SWAP_SETTING, false)) {
         this.swapElytraIntoChestSlot();
      }

      super.onEnable();
   }

   @Override
   public void onDisable() {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.player != null) {
         if (this.getSetting(AUTO_SWAP_SETTING, false) && minecraft.player.getItemBySlot(EquipmentSlot.CHEST).getItem() == Items.ELYTRA) {
            this.restoreChestArmor();
         }

         super.onDisable();
      }
   }

   @Override
   public void onTick() {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.player != null && minecraft.level != null) {
         LocalPlayer player = minecraft.player;
         if (!player.getAbilities().flying
            && player.onGround()
            && !player.isInWater()
            && !player.isInLava()
            && player.getItemBySlot(EquipmentSlot.CHEST).getItem() == Items.ELYTRA
            && !minecraft.options.keyJump.isDown()) {
            player.jumpFromGround();
         }

         if (!player.getAbilities().flying
            && !player.onGround()
            && !player.isInWater()
            && !player.isFallFlying()
            && player.getItemBySlot(EquipmentSlot.CHEST).getItem() == Items.ELYTRA) {
            player.startFallFlying();
            ClientPacketListener connection = player.connection;
            Action action = Action.START_FALL_FLYING;
            ServerboundPlayerCommandPacket startFallFlyingPacket = new ServerboundPlayerCommandPacket(player, action);
            connection.send(startFallFlyingPacket);
         }

         if (player.onGround() || player.isInWater() || player.isInLava()) {
            this.jumpAssistActive = false;
         }

         if (player.hurtTime > 0 && this.getSetting(AUTO_SWAP_SETTING, false) && player.getItemBySlot(EquipmentSlot.CHEST).getItem() == Items.ELYTRA) {
            this.restoreChestArmor();
         } else {
            if (player.getInventory() != null && this.findContainerSlot(Items.ELYTRA) == 38 && minecraft.options.keyJump.isDown() && !player.isFallFlying()) {
               minecraft.options.keyJump.setDown(false);
            }

            if (player.getItemBySlot(EquipmentSlot.CHEST).getItem() == Items.ELYTRA) {
               player.setDeltaMovement(0.0, player.getDeltaMovement().y, 0.0);
               minecraft.options.keyJump.setDown(true);
               if (player.isFallFlying()) {
                  float verticalAcceleration = 0.06F + (float)(Math.random() * 0.001F);
                  double currentVelocityX = player.getDeltaMovement().x;
                  double currentVelocityY = player.getDeltaMovement().y;
                  double updatedVelocityY = currentVelocityY + verticalAcceleration;
                  double currentVelocityZ = player.getDeltaMovement().z;
                  player.setDeltaMovement(currentVelocityX, updatedVelocityY, currentVelocityZ);
               }
            } else if (this.getSetting(AUTO_SWAP_SETTING, false)) {
               this.swapElytraIntoChestSlot();
            }
         }
      }
   }
}
