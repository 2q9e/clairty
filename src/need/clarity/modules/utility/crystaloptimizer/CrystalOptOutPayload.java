package need.clarity.modules.utility.crystaloptimizer;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import org.jetbrains.annotations.NotNull;

public final class CrystalOptOutPayload implements CustomPacketPayload {
   public static final Type<CrystalOptOutPayload> TYPE = new Type<>(PayloadIds.id("opt_out"));
   public static final CrystalOptOutPayload INSTANCE = new CrystalOptOutPayload();
   public static final StreamCodec<FriendlyByteBuf, CrystalOptOutPayload> CODEC = new CrystalOptOutPayloadCodec();

   private CrystalOptOutPayload() {
   }

   @NotNull
   @Override
   public Type<CrystalOptOutPayload> type() {
      return TYPE;
   }
}
