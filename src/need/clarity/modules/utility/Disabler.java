package need.clarity.modules.utility;

import need.clarity.PerPacketEvents;
import need.clarity.event.EventPacketReceive;
import need.clarity.modules.ModuleBase;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
import net.minecraft.network.protocol.game.ServerboundAcceptTeleportationPacket;
import net.minecraft.world.InteractionHand;

public class Disabler extends ModuleBase {
   private int mainHandUseCount = 0;

   public Disabler() {
      super("Disabler", "utility");
      PerPacketEvents.register(this::handlePacketReceive);
   }

   @Override
   public void onEnable() {
      this.mainHandUseCount = 0;
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void onTick() {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.player != null && minecraft.level != null && minecraft.player.connection != null) {
         if ("Spartan Trident".equals(this.getSetting("Mode", "Spartan Trident"))) {
            this.useMainHandItem(minecraft);
         }
      }
   }

   private void useMainHandItem(Minecraft minecraft) {
      minecraft.gameMode.useItem(minecraft.player, InteractionHand.MAIN_HAND);
      this.mainHandUseCount++;
   }

   private void handlePacketReceive(EventPacketReceive event) {
      if (this.isEnabled() && "Grim NoFlag".equals(this.getSetting("Mode", "Spartan Trident"))) {
         if (event.getPacket() instanceof ClientboundPlayerPositionPacket positionPacket) {
            event.cancel();
            int teleportId = positionPacket.id();
            Minecraft minecraft = Minecraft.getInstance();
            minecraft.execute(() -> {
               if (minecraft.player != null && minecraft.player.connection != null) {
                  ClientPacketListener connection = minecraft.player.connection;
                  connection.send(new ServerboundAcceptTeleportationPacket(teleportId));
               }
            });
         }
      }
   }
}
