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
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.player != null && minecraft.level != null) {
         if (!minecraft.player.getAbilities().invulnerable) {
            String mode = this.getSetting("Mode", "Normal");
            if ("Grim".equals(mode)) {
               this.handleGrimMode(minecraft);
            } else {
               this.handleNormalMode(minecraft);
            }

            this.wasOnGround = minecraft.player.onGround();
         }
      }
   }

   private void handleNormalMode(Minecraft minecraft) {
      float fallDistance = (float)minecraft.player.fallDistance;
      if (!(fallDistance <= 0.0F)) {
         if (!this.getSetting("Only Lethal", true) || !(fallDistance - 3.0F < minecraft.player.getHealth())) {
            ClientPacketListener connection = minecraft.player.connection;
            boolean horizontalCollision = minecraft.player.horizontalCollision;
            StatusOnly groundStatusPacket = new StatusOnly(true, horizontalCollision);
            connection.send(groundStatusPacket);
         }
      }
   }

   private void handleGrimMode(Minecraft minecraft) {
      boolean onGround = minecraft.player.onGround();
      float fallDistance = (float)minecraft.player.fallDistance;
      if (!this.wasOnGround && onGround && fallDistance > 0.0F) {
         if (this.getSetting("Only Lethal", true) && fallDistance - 3.0F < minecraft.player.getHealth()) {
            return;
         }

         double playerX = minecraft.player.getX();
         double playerY = minecraft.player.getY();
         double playerZ = minecraft.player.getZ();
         ClientPacketListener connection = minecraft.player.connection;
         double groundedPacketY = playerY + 1.0E-7;
         boolean horizontalCollision = minecraft.player.horizontalCollision;
         Pos groundedPositionPacket = new Pos(playerX, groundedPacketY, playerZ, false, horizontalCollision);
         connection.send(groundedPositionPacket);
         minecraft.player.fallDistance = 0.0;
      }
   }
}
