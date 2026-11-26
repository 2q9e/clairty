package need.clarity.util;

import need.clarity.config.ClarityConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

public final class RotDebug {
   public static final float LIMIT = 80.0F;
   private static long lastReportTimeMillis = 0L;

   private RotDebug() {
   }

   public static boolean enabled() {
      try {
         Object debugSettingValue = ClarityConfig.getSetting("Kill Aura", "Debug Pitch");
         return !(debugSettingValue instanceof Boolean) || (Boolean)debugSettingValue;
      } catch (Throwable ignoredSettingReadFailure) {
         return true;
      }
   }

   public static String callers(int startFrame, int frameLimit) {
      Throwable stackTraceCapture = new Throwable();
      StackTraceElement[] stackTrace = stackTraceCapture.getStackTrace();
      StringBuilder callChainBuilder = new StringBuilder();
      StringBuilder resultBuilder = callChainBuilder;

      for (int frameIndex = startFrame; frameIndex < stackTrace.length && frameIndex < startFrame + frameLimit; frameIndex++) {
         String className = stackTrace[frameIndex].getClassName();
         String simpleClassName = className.substring(className.lastIndexOf(46) + 1);
         if (resultBuilder.length() > 0) {
            resultBuilder.append(" <- ");
         }

         resultBuilder.append(simpleClassName).append('.').append(stackTrace[frameIndex].getMethodName()).append(':').append(stackTrace[frameIndex].getLineNumber());
      }

      return resultBuilder.toString();
   }

   public static void report(String message) {
      try {
         long currentTimeMillis = System.currentTimeMillis();
         if (currentTimeMillis - lastReportTimeMillis < 1000L) {
            return;
         }

         lastReportTimeMillis = currentTimeMillis;
         String prefixedMessage = "[Clarity rot] " + message;
         Minecraft minecraft = Minecraft.getInstance();
         if (minecraft != null && minecraft.player != null) {
            minecraft.player.displayClientMessage(Component.literal(prefixedMessage), false);
         }
      } catch (Throwable reportingFailure) {
      }
   }
}
