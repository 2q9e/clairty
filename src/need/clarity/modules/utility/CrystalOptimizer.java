package need.clarity.modules.utility;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import need.clarity.api.Hooks;
import need.clarity.modules.ModuleBase;
import need.clarity.modules.utility.crystaloptimizer.CrystalChallengePayload;
import need.clarity.modules.utility.crystaloptimizer.CrystalChallengeResponsePayload;
import need.clarity.modules.utility.crystaloptimizer.CrystalOptOutAckPayload;
import need.clarity.modules.utility.crystaloptimizer.CrystalOptOutPayload;
import need.clarity.modules.utility.crystaloptimizer.CrystalOptimizerState;
import need.clarity.modules.utility.crystaloptimizer.CrystalVersionPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents.Disconnect;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents.Join;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.HoverEvent.ShowText;
import net.minecraft.util.Util;

public class CrystalOptimizer extends ModuleBase {
   private static CrystalOptimizer instance;
   private final CrystalOptimizerState serverState;
   private static boolean payloadTypesRegistered = false;
   private static final Component CHAT_PREFIX = Component.literal("[")
      .withStyle(ChatFormatting.GRAY)
      .append(Component.literal("Crystal Optimizer").withStyle(ChatFormatting.AQUA))
      .append(Component.literal("] ").withStyle(ChatFormatting.GRAY));

   public static boolean isActive() {
      boolean var6;
      if (instance != null && instance.isEnabled() && !instance.serverState.isCurrentServerOptedOut()) {
         var6 = true;
      } else {
         var6 = false;
      }

      return var6;
   }

   public CrystalOptimizer() {
      super("Crystal Optimizer", "utility");
      CrystalOptimizerState state = new CrystalOptimizerState();
      this.serverState = state;
      instance = this;
      Hooks.bool0("CrystalOptimizer.isActive", CrystalOptimizer::isActive);
      if (!payloadTypesRegistered) {
         payloadTypesRegistered = true;
         registerPayloadTypes();
      }

      this.registerGlobalReceivers();
      ClientPlayConnectionEvents.JOIN.register((Join)(var1, var2, var3) -> {
         if (!var3.isLocalServer()) {
            CrystalVersionPayload version = new CrystalVersionPayload(1, 0, 0, false);
            var2.sendPacket(version);
            String serverAddress = currentServerAddress(var3);
            if (this.serverState.wasServerOptedOut(serverAddress)) {
               this.serverState.setCurrentServerOptedOut(true);
            }
         }
      });
      ClientPlayConnectionEvents.DISCONNECT.register((Disconnect)(var1, var2) -> this.serverState.clearCurrentServerOptOut());
   }

   @Override
   public void onEnable() {
      this.serverState.clearCurrentServerOptOut();
   }

   @Override
   public void onDisable() {
   }

   private static void registerPayloadTypes() {
      PayloadTypeRegistry.configurationS2C().register(CrystalOptOutPayload.TYPE, CrystalOptOutPayload.CODEC);
      PayloadTypeRegistry.playS2C().register(CrystalOptOutPayload.TYPE, CrystalOptOutPayload.CODEC);
      PayloadTypeRegistry.playS2C().register(CrystalChallengePayload.TYPE, CrystalChallengePayload.CODEC);
      PayloadTypeRegistry.playC2S().register(CrystalOptOutAckPayload.TYPE, CrystalOptOutAckPayload.CODEC);
      PayloadTypeRegistry.playC2S().register(CrystalVersionPayload.TYPE, CrystalVersionPayload.CODEC);
      PayloadTypeRegistry.playC2S().register(CrystalChallengeResponsePayload.TYPE, CrystalChallengeResponsePayload.CODEC);
   }

   private void registerGlobalReceivers() {
      ClientPlayNetworking.registerGlobalReceiver(CrystalOptOutPayload.TYPE, (var1, var2) -> {
         Minecraft var7 = var2.client();
         String serverAddress = currentServerAddress(var7);
         if (serverAddress != null) {
            this.serverState.recordOptedOutServer(serverAddress);
         } else {
            this.serverState.setCurrentServerOptedOut(true);
         }

         if (!this.serverState.wasNoticeShown(serverAddress)) {
            CompletableFuture.delayedExecutor(2L, TimeUnit.SECONDS, Util.backgroundExecutor()).execute(() -> var7.execute(() -> {
               if (var7.player != null) {
                  if (!this.serverState.wasNoticeShown(serverAddress)) {
                     this.serverState.markNoticeShown(serverAddress);
                     var7.player.displayClientMessage(disabledOnServerMessage(), false);
                  }
               }
            }));
         }

         ClientPlayNetworking.send(CrystalOptOutAckPayload.INSTANCE);
      });
      ClientPlayNetworking.registerGlobalReceiver(CrystalChallengePayload.TYPE, (var0, var1) -> {
         int challenge = var0.challenge();
         CrystalChallengeResponsePayload response = new CrystalChallengeResponsePayload(challenge);
         ClientPlayNetworking.send(response);
      });
   }

   private static String currentServerAddress(Minecraft var0) {
      String var5;
      if (var0.getCurrentServer() != null) {
         var5 = var0.getCurrentServer().ip;
      } else {
         var5 = null;
      }

      return var5;
   }

   private static Component disabledOnServerMessage() {
      MutableComponent var10000 = Component.empty()
         .append(Component.literal("Why is this disabled?\n").withStyle(ChatFormatting.AQUA))
         .append(Component.literal("• This server has requested Crystal Optimizer to be disabled.\n").withStyle(ChatFormatting.GRAY))
         .append(Component.literal("• This may be to enforce server rules or avoid compatibility issues.\n").withStyle(ChatFormatting.GRAY))
         .append(Component.literal("\nThis only applies while you are connected to this server.").withStyle(ChatFormatting.DARK_GRAY));
      Style var11 = Style.EMPTY;
      MutableComponent var3 = var10000;
      ShowText var31 = new ShowText(var3);
      Style var5 = var11.withHoverEvent(var31);
      var10000 = Component.literal("Crystal Optimizer disabled on this server.").withStyle(var5.withColor(ChatFormatting.RED));
      MutableComponent var18 = CHAT_PREFIX.copy().withStyle(var5);
      MutableComponent var35 = var10000;
      return var18.append(var35);
   }
}
