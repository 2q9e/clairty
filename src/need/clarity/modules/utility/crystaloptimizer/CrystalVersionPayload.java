package need.clarity.modules.utility.crystaloptimizer;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import org.jetbrains.annotations.NotNull;

public record CrystalVersionPayload(int major, int minor, int patch, boolean snapshot) implements CustomPacketPayload {
   public static final Type<CrystalVersionPayload> TYPE = new Type<>(PayloadIds.id("version"));
   public static final StreamCodec<FriendlyByteBuf, CrystalVersionPayload> CODEC = new CrystalVersionPayloadCodec();

   @NotNull
   @Override
   public Type<CrystalVersionPayload> type() {
      return TYPE;
   }

   public final String formatVersion() {
      return this.toString();
   }

   public final int versionHash() {
      return this.hashCode();
   }

   public final boolean isSameVersion(Object other) {
      return this.equals(other);
   }
}
