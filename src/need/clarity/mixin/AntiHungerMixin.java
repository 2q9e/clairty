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
   private void cl$antiHungerSend(Connection var1, Packet<?> var2) {
      if (var2 instanceof ServerboundMovePlayerPacket var3 && Modules.antiHungerSpoof()) {
         var2 = modifyOnGround(var3, false);
      }

      var1.send((Packet)var2);
   }

   private static ServerboundMovePlayerPacket modifyOnGround(ServerboundMovePlayerPacket var0, boolean var1) {
      if (var0 instanceof PosRot var4) {
         return new PosRot(var4.getX(0.0), var4.getY(0.0), var4.getZ(0.0), var4.getYRot(0.0F), var4.getXRot(0.0F), var1, var4.horizontalCollision());
      } else if (var0 instanceof Pos var3) {
         return new Pos(var3.getX(0.0), var3.getY(0.0), var3.getZ(0.0), var1, var3.horizontalCollision());
      } else {
         return (ServerboundMovePlayerPacket)(var0 instanceof Rot var2
            ? new Rot(var2.getYRot(0.0F), var2.getXRot(0.0F), var1, var2.horizontalCollision())
            : new StatusOnly(var1, var0.horizontalCollision()));
      }
   }
}
