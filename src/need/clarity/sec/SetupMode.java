package need.clarity.sec;

import java.io.PrintStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpResponse.BodyHandlers;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Base64;
import java.util.Map;
import java.util.Map.Entry;
import need.clarity.util.HWIDUtil;

public final class SetupMode {
   public static void run() {
      try {
         Map var3 = Fingerprint.cachedRaw();
         String var1 = "{\"user\":\"";
         StringBuilder var9 = new StringBuilder(var1);
         String var59 = esc(JarIdentity.user);
         StringBuilder var4 = var9.append(var59)
            .append("\",\"sig\":\"")
            .append(esc(JarIdentity.signature))
            .append("\",\"manifestB64\":\"")
            .append(esc(Base64.getEncoder().encodeToString(JarIdentity.manifest.getBytes(StandardCharsets.UTF_8))))
            .append("\",\"build\":\"")
            .append(esc(CoreConfig.build()))
            .append("\",\"hwid\":\"")
            .append(esc(HWIDUtil.getHWID()))
            .append("\",\"os\":\"")
            .append(esc(String.valueOf(var3.get("os"))))
            .append("\",\"signals\":{");
         boolean var5 = true;

         for (Entry var7 : var3.entrySet()) {
            if (!var5) {
               var4.append(',');
            }

            var5 = false;
            var4.append('"').append(esc((String)var7.getKey())).append("\":\"").append(esc(String.valueOf(var7.getValue()))).append('"');
         }

         var4.append("}}");
         HttpResponse var8 = HttpClient.newHttpClient()
            .send(
               HttpRequest.newBuilder(URI.create(CoreConfig.coreUrl().replaceAll("/+$", "") + "/setup"))
                  .header("Content-Type", "application/json")
                  .timeout(Duration.ofSeconds(15L))
                  .POST(BodyPublishers.ofString(var4.toString(), StandardCharsets.UTF_8))
                  .build(),
               BodyHandlers.ofString()
            );
         PrintStream var57 = System.out;
         String var109;
         if (var8.statusCode() == 200) {
            var109 = "complete";
         } else {
            var109 = "failed (" + var8.statusCode() + ")";
         }

         String var108 = "[Clarity] Setup " + var109 + ". You can close the game and press Download Client in Discord.";
         var57.println(var108);
      } catch (Throwable var119) {
         System.out.println("[Clarity] Setup could not reach the server: " + var119);
      }
   }

   private static String esc(String var0) {
      return var0 == null ? "" : var0.replace("\\", "\\\\").replace("\"", "\\\"");
   }
}
