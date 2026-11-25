package need.clarity.modules.utility.crystaloptimizer;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import org.jetbrains.annotations.NotNull;

public record CrystalChallengePayload(int challenge) implements CustomPacketPayload {
   public static final Type<CrystalChallengePayload> TYPE = new Type<>(PayloadIds.id("challenge"));
   public static final StreamCodec<FriendlyByteBuf, CrystalChallengePayload> CODEC = new CrystalChallengePayloadCodec();

   @NotNull
   @Override
   public Type<CrystalChallengePayload> type() {
      return TYPE;
   }
}
