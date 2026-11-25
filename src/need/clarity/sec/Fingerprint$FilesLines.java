package need.clarity.sec;

import java.io.BufferedReader;
import java.io.FileReader;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

final class Fingerprint$FilesLines {
   static long count(String var0, String var1) {
      long var7 = 0L;
      Iterator var9 = read(var0).iterator();

      while (var9.hasNext()) {
         if (((String)var9.next()).contains(var1)) {
            var7++;
         }
      }

      return var7;
   }

   // $VF: Handled exception range with multiple entry points by splitting it
   // $VF: Duplicated exception handlers to handle obfuscated exceptions
   static List<String> read(String var0) {
      ArrayList var1 = new ArrayList();
      ArrayList var4 = var1;

      Throwable var24;
      try {
         label49: {
            FileReader var2 = new FileReader(var0);
            BufferedReader var8 = new BufferedReader(var2);
            BufferedReader var5 = var8;

            try {
               while (true) {
                  String var10 = var5.readLine();
                  if (var10 == null) {
                     break;
                  }

                  var4.add(var10);
               }
            } catch (Throwable var26) {
               var24 = var26;

               try {
                  var5.close();
               } catch (Throwable var27) {
                  var26.addSuppressed(var27);
               }
               break label49;
            }

            var5.close();
            return var4;
         }
      } catch (Throwable var28) {
         return var4;
      }

      try {
         throw var24;
      } catch (Throwable var25) {
         return var4;
      }
   }
}
