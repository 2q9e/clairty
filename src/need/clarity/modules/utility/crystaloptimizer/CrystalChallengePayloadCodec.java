package need.clarity.modules.utility.crystaloptimizer;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import org.jetbrains.annotations.NotNull;

final class CrystalChallengePayloadCodec implements StreamCodec<FriendlyByteBuf, CrystalChallengePayload> {
   @Override
   public void encode(FriendlyByteBuf buffer, CrystalChallengePayload payload) {
      buffer.writeInt(payload.challenge());
   }

   @NotNull
   @Override
   public CrystalChallengePayload decode(FriendlyByteBuf buffer) {
      return new CrystalChallengePayload(buffer.readInt());
   }
}
