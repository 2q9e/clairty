package need.clarity.modules.movement;

import need.clarity.modules.ModuleBase;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket.Pos;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket.StatusOnly;

public class NoFall extends ModuleBase {
   private boolean wasOnGround = false;

   public NoFall() {
      super("NoFall", "Movement");
   }

   @Override
   public void onEnable() {
      this.wasOnGround = false;
   }

   @Override
   public void onTick() {
      Minecraft var4 = Minecraft.getInstance();
      if (var4.player != null && var4.level != null) {
         if (!var4.player.getAbilities().invulnerable) {
            String var10000 = this.getSetting("Mode", "Normal");
            String var17 = "Grim";
            String var22 = var10000;
            if (var17.equals(var22)) {
               this.handleGrimMode(var4);
            } else {
               this.handleNormalMode(var4);
            }

            this.wasOnGround = var4.player.onGround();
         }
      }
   }

   private void handleNormalMode(Minecraft var1) {
      float var7 = (float)var1.player.fallDistance;
      if (!(var7 <= 0.0F)) {
         if (!this.getSetting("Only Lethal", true) || !(var7 - 3.0F < var1.player.getHealth())) {
            ClientPacketListener var10000 = var1.player.connection;
            boolean var36 = var1.player.horizontalCollision;
            StatusOnly var33 = new StatusOnly(true, var36);
            var10000.send(var33);
         }
      }
   }

   private void handleGrimMode(Minecraft var1) {
      boolean var13 = var1.player.onGround();
      float var14 = (float)var1.player.fallDistance;
      if (!this.wasOnGround && var13 && var14 > 0.0F) {
         if (this.getSetting("Only Lethal", true) && var14 - 3.0F < var1.player.getHealth()) {
            return;
         }

         double var74 = var1.player.getX();
         double var10000 = var1.player.getY();
         double var19 = var1.player.getZ();
         ClientPacketListener var56 = var1.player.connection;
         double var68 = var10000 + 1.0E-7;
         boolean var73 = var1.player.horizontalCollision;
         Pos var64 = new Pos(var74, var68, var19, false, var73);
         var56.send(var64);
         var1.player.fallDistance = 0.0;
      }
   }
}
