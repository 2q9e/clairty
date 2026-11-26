package need.clarity.sec;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Arrays;
import java.util.Map;

public final class Dance {
   private static volatile boolean started = false;

   public static void start(PayloadClient client, String hardwareId, String buildId) {
   }

   private static void round(PayloadClient client, String hardwareId, String buildId) {
      PayloadClient$Challenge challenge = client.challenge(hardwareId, buildId);
      if (challenge != null) {
         long startedAtNanos = System.nanoTime();
         String responseToken = compute(hardwareId, buildId, challenge.nonce(), challenge.ops(), challenge.probe(), client.token());
         long elapsedMillis = (System.nanoTime() - startedAtNanos) / 1000000L;
         String nonce = challenge.nonce();
         String submittedResponse = responseToken;
         if (client.dance(hardwareId, buildId, nonce, submittedResponse, elapsedMillis)) {
            Telemetry.info("integrity.dance.ok", Map.of("ops", challenge.ops().length, "ms", elapsedMillis));
         } else {
            Telemetry.alert("integrity.dance.fail", Map.of("ops", challenge.ops().length, "ms", elapsedMillis));
         }
      }
   }

   public static String compute(String hardwareId, String buildId, String nonce, int[] operations, String[] probes, String token) {
      String tokenValue;
      if (token == null) {
         tokenValue = "";
      } else {
         tokenValue = token;
      }

      String challengeInput = "clarity|" + hardwareId + "|" + buildId + "|" + nonce + "|" + tokenValue + "|cl4r1ty-d4nc3-9f3a7c1e";
      if (probes != null && probes.length > 0) {
         Map fingerprintValues = Fingerprint.cachedRaw();

         for (String probeKey : probes) {
            challengeInput = challengeInput + "|" + probeKey + "=" + fingerprintValues.getOrDefault(probeKey, "");
         }
      }

      if (operations != null) {
         int[] operationSequence = operations;
         int operationCount = operations.length;

         for (int operationIndex = 0; operationIndex < operationCount; operationIndex++) {
            challengeInput = apply(operationSequence[operationIndex], challengeInput);
         }
      }

      return sha256hex(challengeInput);
   }

   private static String apply(int operationCode, String input) {
      // Preserve the transformed dispatch because server-supplied codes outside 0–7 can map to these cases too.
      switch (operationDispatchKey(operationCode)) {
         case 74593618:
            return input.toUpperCase();
         case 74593619:
            return xorHex(input);
         case 74593620:
            return sha256hex(input);
         case 74593621:
            StringBuilder reversedInput = new StringBuilder(input);
            return reversedInput.reverse().toString();
         case 74593622:
            char[] characters = input.toCharArray();
            Arrays.sort(characters);
            return new String(characters);
         case 74593623:
            String trimmedInput;
            if (input.length() > 4) {
               int lastCharacterIndex = input.length() - 1;
               trimmedInput = input.substring(1, lastCharacterIndex);
            } else {
               trimmedInput = input;
            }

            return trimmedInput;
         case 74593624:
            return input + "cl4r1ty-d4nc3-9f3a7c1e";
         case 74593625:
            return md5hex(input);
         default:
            return input;
      }
   }

   private static int operationDispatchKey(int operationCode) {
      int encodedCode = operationCode ^ 79565596;
      if (encodedCode == 0) {
         return 0;
      }

      int permutedCode = encodedCode * 31 >>> 4;
      return permutedCode % encodedCode ^ encodedCode >>> 16;
   }

   private static String xorHex(String input) {
      byte[] inputBytes = input.getBytes(StandardCharsets.UTF_8);
      int hexCapacity = inputBytes.length * 2;
      StringBuilder hexBuilder = new StringBuilder(hexCapacity);
      StringBuilder output = hexBuilder;

      for (byte inputByte : inputBytes) {
         String hexFormat = "%02x";
         Object[] formatArguments = new Object[1];
         Integer xorHexValue = (inputByte ^ 90) & 0xFF;
         formatArguments[0] = xorHexValue;
         String formattedByte = String.format(hexFormat, formatArguments);
         output.append(formattedByte);
      }

      return output.toString();
   }

   private static String sha256hex(String input) {
      return digest("SHA-256", input);
   }

   private static String md5hex(String input) {
      return digest("MD5", input);
   }

   private static String digest(String algorithm, String input) {
      try {
         byte[] digestBytes = MessageDigest.getInstance(algorithm).digest(input.getBytes(StandardCharsets.UTF_8));
         int hexCapacity = digestBytes.length * 2;
         StringBuilder hexBuilder = new StringBuilder(hexCapacity);
         StringBuilder output = hexBuilder;

         for (byte digestByte : digestBytes) {
            String hexFormat = "%02x";
            Object[] formatArguments = new Object[1];
            Byte boxedDigestByte = digestByte;
            formatArguments[0] = boxedDigestByte;
            String formattedByte = String.format(hexFormat, formatArguments);
            output.append(formattedByte);
         }

         return output.toString();
      } catch (Throwable ignoredDigestFailure) {
         return input;
      }
   }
}
