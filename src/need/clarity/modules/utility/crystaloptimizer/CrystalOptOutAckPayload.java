package need.clarity.modules.utility.crystaloptimizer;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import org.jetbrains.annotations.NotNull;

public final class CrystalOptOutAckPayload implements CustomPacketPayload {
   public static final Type<CrystalOptOutAckPayload> TYPE = new Type<>(PayloadIds.id("opt_out_ack"));
   public static final CrystalOptOutAckPayload INSTANCE = new CrystalOptOutAckPayload();
   public static final StreamCodec<FriendlyByteBuf, CrystalOptOutAckPayload> CODEC = new CrystalOptOutAckPayloadCodec();

   private CrystalOptOutAckPayload() {
   }

   @NotNull
   @Override
   public Type<CrystalOptOutAckPayload> type() {
      return TYPE;
   }
}
