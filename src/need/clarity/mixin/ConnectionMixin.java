package need.clarity.mixin;

import need.clarity.PerPacketEvents;
import need.clarity.event.EventPacketReceive;
import net.minecraft.network.Connection;
import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.Packet;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({Connection.class})
public class ConnectionMixin {
   @Inject(
      method = {"genericsFtw"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static <T extends PacketListener> void cl$onPacketReceive(Packet<T> var0, PacketListener var1, CallbackInfo var2) {
      if (PerPacketEvents.fire(new EventPacketReceive(var0)).isCancelled()) {
         var2.cancel();
      }
   }
}
