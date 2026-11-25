package need.clarity.modules.combat;

import net.minecraft.network.protocol.Packet;

final class BacktrackPacket {
   final Packet<?> packet;
   final long enqueuedAtMs;

   BacktrackPacket(Packet<?> packet, long enqueuedAtMs) {
      this.packet = packet;
      this.enqueuedAtMs = enqueuedAtMs;
   }
}
