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

   private int findContainerSlot(Item var1) {
      Minecraft var4 = Minecraft.getInstance();
      int var5 = -1;

      for (int var6 = 0; var6 < 36; var6++) {
         if (var4.player.getInventory().getItem(var6).getItem() == var1) {
            var5 = var6;
            break;
         }
      }

      if (var5 < 9 && var5 != -1) {
         var5 += 36;
      }

      return var5;
   }

   private int findChestplateSlot() {
      Minecraft var4 = Minecraft.getInstance();
      Item[] var13 = new Item[6];
      Item var3 = Items.NETHERITE_CHESTPLATE;
      var13[0] = var3;
      Item var43 = Items.DIAMOND_CHESTPLATE;
      var13[1] = var43;
      Item var44 = Items.GOLDEN_CHESTPLATE;
      var13[2] = var44;
      Item var45 = Items.IRON_CHESTPLATE;
      var13[3] = var45;
      Item var46 = Items.LEATHER_CHESTPLATE;
      var13[4] = var46;
      Item var47 = Items.CHAINMAIL_CHESTPLATE;
      var13[5] = var47;

      for (Item var9 : var13) {
         for (int var10 = 0; var10 < 36; var10++) {
            if (var4.player.getInventory().getItem(var10).getItem() == var9) {
               if (var10 < 9) {
                  var10 += 36;
               }

               return var10;
            }
         }
      }

      return -1;
   }

   private void swapElytraIntoChestSlot() {
      Minecraft var5 = Minecraft.getInstance();
      int var6 = this.findContainerSlot(Items.ELYTRA);
      if (var6 != -1 && var5.gameMode != null) {
         int var21;
         if (var6 >= 36) {
            var21 = var6 - 36;
         } else {
            var21 = var6;
         }

         int var20;
         if (var21 < 9) {
            var20 = var21 + 36;
         } else {
            var20 = var21;
         }

         MultiPlayerGameMode var18 = var5.gameMode;
         int var29 = var5.player.inventoryMenu.containerId;
         LocalPlayer var31 = var5.player;
         ContainerScreenHelper.shiftClick(var18, var29, var20, var31);
      }
   }

   private void restoreChestArmor() {
      Minecraft var5 = Minecraft.getInstance();
      int var6 = this.findChestplateSlot();
      if (var6 != -1 && var5.gameMode != null) {
         int var21;
         if (var6 >= 36) {
            var21 = var6 - 36;
         } else {
            var21 = var6;
         }

         int var17;
         if (var21 < 9) {
            var17 = var21 + 36;
         } else {
            var17 = var21;
         }

         MultiPlayerGameMode var19 = var5.gameMode;
         int var28 = var5.player.inventoryMenu.containerId;
         LocalPlayer var30 = var5.player;
         ContainerScreenHelper.shiftClick(var19, var28, var17, var30);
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
      Minecraft var4 = Minecraft.getInstance();
      if (var4.player != null) {
         if (this.getSetting(AUTO_SWAP_SETTING, false) && var4.player.getItemBySlot(EquipmentSlot.CHEST).getItem() == Items.ELYTRA) {
            this.restoreChestArmor();
         }

         super.onDisable();
      }
   }

   @Override
   public void onTick() {
      Minecraft var7 = Minecraft.getInstance();
      if (var7.player != null && var7.level != null) {
         if (!var7.player.getAbilities().flying
            && var7.player.onGround()
            && !var7.player.isInWater()
            && !var7.player.isInLava()
            && var7.player.getItemBySlot(EquipmentSlot.CHEST).getItem() == Items.ELYTRA
            && !var7.options.keyJump.isDown()) {
            var7.player.jumpFromGround();
         }

         if (!var7.player.getAbilities().flying
            && !var7.player.onGround()
            && !var7.player.isInWater()
            && !var7.player.isFallFlying()
            && var7.player.getItemBySlot(EquipmentSlot.CHEST).getItem() == Items.ELYTRA) {
            var7.player.startFallFlying();
            ClientPacketListener var10000 = var7.player.connection;
            LocalPlayer var147 = var7.player;
            Action var4 = Action.START_FALL_FLYING;
            ServerboundPlayerCommandPacket var119 = new ServerboundPlayerCommandPacket(var147, var4);
            var10000.send(var119);
         }

         if (var7.player.onGround() || var7.player.isInWater() || var7.player.isInLava()) {
            this.jumpAssistActive = false;
         }

         if (var7.player.hurtTime > 0 && this.getSetting(AUTO_SWAP_SETTING, false) && var7.player.getItemBySlot(EquipmentSlot.CHEST).getItem() == Items.ELYTRA) {
            this.restoreChestArmor();
         } else {
            if (var7.player.getInventory() != null && this.findContainerSlot(Items.ELYTRA) == 38 && var7.options.keyJump.isDown() && !var7.player.isFallFlying()) {
               var7.options.keyJump.setDown(false);
            }

            if (var7.player.getItemBySlot(EquipmentSlot.CHEST).getItem() == Items.ELYTRA) {
               var7.player.setDeltaMovement(0.0, var7.player.getDeltaMovement().y, 0.0);
               var7.options.keyJump.setDown(true);
               if (var7.player.isFallFlying()) {
                  float var170 = 0.06F + (float)(Math.random() * 0.001F);
                  LocalPlayer var115 = var7.player;
                  double var141 = var7.player.getDeltaMovement().x;
                  double var158 = var7.player.getDeltaMovement().y;
                  double var163 = var170;
                  double var160 = var158 + var163;
                  double var168 = var7.player.getDeltaMovement().z;
                  var115.setDeltaMovement(var141, var160, var168);
               }
            } else if (this.getSetting(AUTO_SWAP_SETTING, false)) {
               this.swapElytraIntoChestSlot();
            }
         }
      }
   }
}
