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
   private int a = 0;

   public Disabler() {
      super("Disabler", "utility");
      PerPacketEvents.register(this::a);
   }

   @Override
   public void onEnable() {
      this.a = 0;
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void onTick() {
      Minecraft var4 = Minecraft.getInstance();
      if (var4.player != null && var4.level != null && var4.player.connection != null) {
         String var10000 = this.getSetting("Mode", "Spartan Trident");
         String var16 = "Spartan Trident";
         String var19 = var10000;
         if (var16.equals(var19)) {
            this.a(var4);
         }
      }
   }

   private void a(Minecraft var1) {
      var1.gameMode.useItem(var1.player, InteractionHand.MAIN_HAND);
      int var10 = this.a + 1;
      this.a = var10;
   }

   private void a(EventPacketReceive var1) {
      if (this.isEnabled()) {
         if ("Grim NoFlag".equals(this.getSetting("Mode", "Spartan Trident"))) {
            if (var1.getPacket() instanceof ClientboundPlayerPositionPacket var7) {
               var1.cancel();
               int var10000 = var7.id();
               Minecraft var9 = Minecraft.getInstance();
               int var27 = var10000;
               Runnable var26 = () -> {
                  if (var9.player != null && var9.player.connection != null) {
                     ClientPacketListener var10000x = var9.player.connection;
                     ServerboundAcceptTeleportationPacket var3 = new ServerboundAcceptTeleportationPacket(var27);
                     var10000x.send(var3);
                  }
               };
               var9.execute(var26);
            }
         }
      }
   }
}
