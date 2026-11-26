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
         Map<String, Object> rawFingerprintSignals = Fingerprint.cachedRaw();
         String requestPrefix = "{\"user\":\"";
         StringBuilder requestBody = new StringBuilder(requestPrefix);
         String escapedUser = esc(JarIdentity.user);
         StringBuilder bodyBuilder = requestBody.append(escapedUser)
            .append("\",\"sig\":\"")
            .append(esc(JarIdentity.signature))
            .append("\",\"manifestB64\":\"")
            .append(esc(Base64.getEncoder().encodeToString(JarIdentity.manifest.getBytes(StandardCharsets.UTF_8))))
            .append("\",\"build\":\"")
            .append(esc(CoreConfig.build()))
            .append("\",\"hwid\":\"")
            .append(esc(HWIDUtil.getHWID()))
            .append("\",\"os\":\"")
            .append(esc(String.valueOf(rawFingerprintSignals.get("os"))))
            .append("\",\"signals\":{");
         boolean firstSignal = true;

         for (Entry<String, Object> signalEntry : rawFingerprintSignals.entrySet()) {
            if (!firstSignal) {
               bodyBuilder.append(',');
            }

            firstSignal = false;
            bodyBuilder.append('"').append(esc((String)signalEntry.getKey())).append("\":\"").append(esc(String.valueOf(signalEntry.getValue()))).append('"');
         }

         bodyBuilder.append("}}");
         HttpResponse<String> response = HttpClient.newHttpClient()
            .send(
               HttpRequest.newBuilder(URI.create(CoreConfig.coreUrl().replaceAll("/+$", "") + "/setup"))
                  .header("Content-Type", "application/json")
                  .timeout(Duration.ofSeconds(15L))
                  .POST(BodyPublishers.ofString(bodyBuilder.toString(), StandardCharsets.UTF_8))
                  .build(),
               BodyHandlers.ofString()
            );
         PrintStream output = System.out;
         String setupStatus;
         if (response.statusCode() == 200) {
            setupStatus = "complete";
         } else {
            setupStatus = "failed (" + response.statusCode() + ")";
         }

         String setupMessage = "[Clarity] Setup " + setupStatus + ". You can close the game and press Download Client in Discord.";
         output.println(setupMessage);
      } catch (Throwable setupFailure) {
         System.out.println("[Clarity] Setup could not reach the server: " + setupFailure);
      }
   }

   private static String esc(String value) {
      return value == null ? "" : value.replace("\\", "\\\\").replace("\"", "\\\"");
   }
}
