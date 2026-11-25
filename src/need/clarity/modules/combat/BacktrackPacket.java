package need.clarity.modules.combat;

import net.minecraft.network.protocol.Packet;

final class BacktrackPacket {
   final Packet<?> packet;
   final long enqueuedAtMs;

   BacktrackPacket(Packet<?> var1, long var2) {
      this.packet = var1;
      this.enqueuedAtMs = var2;
   }
}
