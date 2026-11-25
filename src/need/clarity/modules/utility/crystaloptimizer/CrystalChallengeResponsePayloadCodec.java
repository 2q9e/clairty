package need.clarity.modules.utility.crystaloptimizer;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import org.jetbrains.annotations.NotNull;

final class CrystalChallengeResponsePayloadCodec implements StreamCodec<FriendlyByteBuf, CrystalChallengeResponsePayload> {
   @Override
   public void encode(FriendlyByteBuf buffer, CrystalChallengeResponsePayload payload) {
      buffer.writeInt(payload.challenge());
   }

   @NotNull
   @Override
   public CrystalChallengeResponsePayload decode(FriendlyByteBuf buffer) {
      return new CrystalChallengeResponsePayload(buffer.readInt());
   }
}
