package need.clarity.modules.utility.crystaloptimizer;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import org.jetbrains.annotations.NotNull;

final class CrystalOptOutAckPayloadCodec implements StreamCodec<FriendlyByteBuf, CrystalOptOutAckPayload> {
   @Override
   public void encode(FriendlyByteBuf buffer, CrystalOptOutAckPayload payload) {
   }

   @NotNull
   @Override
   public CrystalOptOutAckPayload decode(FriendlyByteBuf buffer) {
      return CrystalOptOutAckPayload.INSTANCE;
   }

   public void encodePayload(FriendlyByteBuf buffer, CrystalOptOutAckPayload payload) {
      this.encode(buffer, payload);
   }

   @NotNull
   public CrystalOptOutAckPayload decodePayload(FriendlyByteBuf buffer) {
      return this.decode(buffer);
   }
}
