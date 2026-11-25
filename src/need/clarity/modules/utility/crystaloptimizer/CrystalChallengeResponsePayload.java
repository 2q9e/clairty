package need.clarity.modules.utility.crystaloptimizer;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import org.jetbrains.annotations.NotNull;

public record CrystalChallengeResponsePayload(int challenge) implements CustomPacketPayload {
   public static final Type<CrystalChallengeResponsePayload> TYPE = new Type<>(PayloadIds.id("challenge_response"));
   public static final StreamCodec<FriendlyByteBuf, CrystalChallengeResponsePayload> CODEC = new CrystalChallengeResponsePayloadCodec();

   @NotNull
   @Override
   public Type<CrystalChallengeResponsePayload> type() {
      return TYPE;
   }
}
