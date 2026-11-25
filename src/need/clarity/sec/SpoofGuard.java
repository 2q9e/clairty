package need.clarity.sec;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class SpoofGuard {
   public static void check(String var0, Map<String, Object> var1) {
   }

   private static List<String[]> readHistory(Path var0) {
      ArrayList var1 = new ArrayList();
      ArrayList var4 = var1;
      if (!Files.exists(var0)) {
         return var1;
      } else {
         try {
            for (String var6 : Files.readAllLines(var0)) {
               String var7 = extract(var6, "hwid");
               String var8 = extract(var6, "fp");
               if (var7 != null && var8 != null) {
                  String[] var35 = new String[]{var7, var8};
                  var4.add(var35);
               }
            }
         } catch (Throwable var38) {
         }

         return var4;
      }
   }

   private static String extract(String var0, String var1) {
      int var6 = var0.indexOf("\"" + var1 + "\"");
      if (var6 < 0) {
         return null;
      } else {
         int var34 = var6 + var1.length() + 2;
         int var7 = var0.indexOf(58, var34);
         if (var7 < 0) {
            return null;
         } else {
            int var36 = var7 + 1;
            int var8 = var0.indexOf(34, var36);
            if (var8 < 0) {
               return null;
            } else {
               int var38 = var8 + 1;
               int var9 = var0.indexOf(34, var38);
               return var9 < 0 ? null : var0.substring(var8 + 1, var9);
            }
         }
      }
   }
}
