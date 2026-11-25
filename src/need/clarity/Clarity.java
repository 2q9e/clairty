package need.clarity;

import need.clarity.config.ClarityConfig;
import need.clarity.config.ServerProfileLoader;
import need.clarity.modules.ModuleRegistry;
import need.clarity.sec.ModuleBootstrap;
import need.clarity.server.ClarityServer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents.ClientStopping;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Clarity implements ModInitializer {
   public static final Logger LOGGER = LoggerFactory.getLogger("clarity");
   private static boolean shutdownHooksRegistered = false;

   public void onInitialize() {
      ClarityConfig.load();
      boolean isClient = FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT;
      if (isClient) {
         ClarityServer.initialize();
      }

      ModuleBootstrap.loadLocalModules();

      if (isClient) {
         for (String className : new String[]{
            "need.clarity.render.ModelHands",
            "need.clarity.render.AnimationsRenderer",
            "need.clarity.render.ThroughWalls",
            "need.clarity.render.ShaderHelper",
            "need.clarity.render.GLCompat",
            "need.clarity.render.ChamsRenderer",
            "need.clarity.render.ChamsCollector",
            "need.clarity.nvg.ArrayListRenderer",
            "need.clarity.nvg.HudLayout",
            "need.clarity.render.esp.ShaderEspRenderer",
            "need.clarity.render.CrosshairRenderer",
            "need.clarity.render.MotionBlurRenderer",
            "need.clarity.render.sky.SkyShaderRenderer"
         }) {
            try {
               Class.forName(className, true, Clarity.class.getClassLoader());
            } catch (Throwable ignored) {
            }
         }
      }

      if (isClient) {
         ModuleRegistry.syncFromConfig();
         ModuleRegistry.registerTickEvent();
         ServerProfileLoader.register();
      }

      if (!shutdownHooksRegistered) {
         shutdownHooksRegistered = true;
         if (isClient) {
            ClientLifecycleEvents.CLIENT_STOPPING.register((ClientStopping)client -> {
               ClarityConfig.flushSync();
               ClarityServer.stop();
            });
         }

         Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            ClarityConfig.flushSync();
            ClarityServer.stop();
         }, "clarity-shutdown"));
      }
   }

   public static Identifier createIdentifier(String path) {
      return Identifier.fromNamespaceAndPath("clarity", path);
   }
}
