package need.clarity.modules.utility.crystaloptimizer;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import org.jetbrains.annotations.NotNull;

final class CrystalOptOutPayloadCodec implements StreamCodec<FriendlyByteBuf, CrystalOptOutPayload> {
   @Override
   public void encode(FriendlyByteBuf buffer, CrystalOptOutPayload payload) {
   }

   @NotNull
   @Override
   public CrystalOptOutPayload decode(FriendlyByteBuf buffer) {
      return CrystalOptOutPayload.INSTANCE;
   }

   public void encodePayload(FriendlyByteBuf buffer, CrystalOptOutPayload payload) {
      this.encode(buffer, payload);
   }

   @NotNull
   public CrystalOptOutPayload decodePayload(FriendlyByteBuf buffer) {
      return this.decode(buffer);
   }
}
