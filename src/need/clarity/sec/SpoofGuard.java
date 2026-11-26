package need.clarity.sec;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class SpoofGuard {
   public static void check(String hardwareId, Map<String, Object> fingerprintData) {
   }

   private static List<String[]> readHistory(Path historyFile) {
      ArrayList<String[]> historyRecords = new ArrayList<>();
      List<String[]> historyEntries = historyRecords;
      if (!Files.exists(historyFile)) {
         return historyRecords;
      } else {
         try {
            for (String historyLine : Files.readAllLines(historyFile)) {
               String hardwareId = extract(historyLine, "hwid");
               String fingerprint = extract(historyLine, "fp");
               if (hardwareId != null && fingerprint != null) {
                  String[] historyRecord = new String[]{hardwareId, fingerprint};
                  historyEntries.add(historyRecord);
               }
            }
         } catch (Throwable historyReadFailure) {
         }

         return historyEntries;
      }
   }

   private static String extract(String jsonLine, String key) {
      int keyIndex = jsonLine.indexOf("\"" + key + "\"");
      if (keyIndex < 0) {
         return null;
      } else {
         int keyEnd = keyIndex + key.length() + 2;
         int colonIndex = jsonLine.indexOf(58, keyEnd);
         if (colonIndex < 0) {
            return null;
         } else {
            int valueStart = colonIndex + 1;
            int openingQuoteIndex = jsonLine.indexOf(34, valueStart);
            if (openingQuoteIndex < 0) {
               return null;
            } else {
               int valueContentStart = openingQuoteIndex + 1;
               int closingQuoteIndex = jsonLine.indexOf(34, valueContentStart);
               return closingQuoteIndex < 0 ? null : jsonLine.substring(openingQuoteIndex + 1, closingQuoteIndex);
            }
         }
      }
   }
}
