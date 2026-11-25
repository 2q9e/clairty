package need.clarity.modules.utility;

import net.minecraft.network.protocol.Packet;

final class QueuedPacket {
   final Packet<?> packet;
   final long queuedAtMillis;

   QueuedPacket(Packet<?> packet) {
      this.packet = packet;
      this.queuedAtMillis = System.currentTimeMillis();
   }
}
