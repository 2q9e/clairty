package need.clarity.mixin;

import need.clarity.api.Modules;
import net.minecraft.client.multiplayer.ClientCommonPacketListenerImpl;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket.Pos;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket.PosRot;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket.Rot;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket.StatusOnly;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin({ClientCommonPacketListenerImpl.class})
public class AntiHungerMixin {
   @Redirect(
      method = {"send(Lnet/minecraft/network/protocol/Packet;)V"},
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/network/Connection;send(Lnet/minecraft/network/protocol/Packet;)V"
      )
   )
   private void cl$antiHungerSend(Connection connection, Packet<?> packet) {
      if (packet instanceof ServerboundMovePlayerPacket movementPacket && Modules.antiHungerSpoof()) {
         packet = modifyOnGround(movementPacket, false);
      }

      connection.send(packet);
   }

   private static ServerboundMovePlayerPacket modifyOnGround(ServerboundMovePlayerPacket packet, boolean onGround) {
      if (packet instanceof PosRot positionRotationPacket) {
         return new PosRot(
            positionRotationPacket.getX(0.0),
            positionRotationPacket.getY(0.0),
            positionRotationPacket.getZ(0.0),
            positionRotationPacket.getYRot(0.0F),
            positionRotationPacket.getXRot(0.0F),
            onGround,
            positionRotationPacket.horizontalCollision()
         );
      } else if (packet instanceof Pos positionPacket) {
         return new Pos(
            positionPacket.getX(0.0), positionPacket.getY(0.0), positionPacket.getZ(0.0), onGround, positionPacket.horizontalCollision()
         );
      } else {
         return packet instanceof Rot rotationPacket
            ? new Rot(rotationPacket.getYRot(0.0F), rotationPacket.getXRot(0.0F), onGround, rotationPacket.horizontalCollision())
            : new StatusOnly(onGround, packet.horizontalCollision());
      }
   }
}
