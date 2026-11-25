package need.clarity.modules.utility.crystaloptimizer;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

final class CrystalVersionPayloadCodec implements StreamCodec<FriendlyByteBuf, CrystalVersionPayload> {
   @Override
   public void encode(FriendlyByteBuf buffer, CrystalVersionPayload payload) {
      buffer.writeVarInt(payload.major());
      buffer.writeVarInt(payload.minor());
      buffer.writeVarInt(payload.patch());
      buffer.writeBoolean(payload.snapshot());
   }

   @Override
   public CrystalVersionPayload decode(FriendlyByteBuf buffer) {
      return new CrystalVersionPayload(buffer.readVarInt(), buffer.readVarInt(), buffer.readVarInt(), buffer.readBoolean());
   }

   public void encodePayload(FriendlyByteBuf buffer, CrystalVersionPayload payload) {
      this.encode(buffer, payload);
   }

   public CrystalVersionPayload decodePayload(FriendlyByteBuf buffer) {
      return this.decode(buffer);
   }
}
