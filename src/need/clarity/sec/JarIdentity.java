package need.clarity.sec;

import java.io.File;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import net.fabricmc.loader.api.FabricLoader;

public final class JarIdentity {
   public static volatile String kind = "client";
   public static volatile String user = "";
   public static volatile String manifest = "";
   public static volatile String signature = "";

   private JarIdentity() {
   }

   // $VF: Handled exception range with multiple entry points by splitting it
   // $VF: Duplicated exception handlers to handle obfuscated exceptions
   public static void load() {
      Path var5;
      try {
         var5 = Path.of(JarIdentity.class.getProtectionDomain().getCodeSource().getLocation().toURI());
         if (!Files.isRegularFile(var5)) {
            return;
         }
      } catch (Throwable var89) {
         return;
      }

      label81: {
         Throwable var81;
         try {
            label83: {
               File var66 = var5.toFile();
               ZipFile var17 = new ZipFile(var66);
               ZipFile var6 = var17;

               try {
                  ZipEntry var7 = var6.getEntry("META-INF/CLARITY.MANIFEST");
                  if (var7 != null) {
                     byte[] var69 = var6.getInputStream(var7).readAllBytes();
                     Charset var75 = StandardCharsets.UTF_8;
                     String var21 = new String(var69, var75);
                     manifest = var21;
                  }

                  ZipEntry var8 = var6.getEntry("META-INF/CLARITY.SIG");
                  if (var8 != null) {
                     byte[] var72 = var6.getInputStream(var8).readAllBytes();
                     Charset var77 = StandardCharsets.UTF_8;
                     String var25 = new String(var72, var77);
                     signature = var25.trim();
                  }
               } catch (Throwable var86) {
                  var81 = var86;

                  try {
                     var6.close();
                  } catch (Throwable var87) {
                     var86.addSuppressed(var87);
                  }
                  break label83;
               }

               var17.close();
               break label81;
            }
         } catch (Throwable var88) {
            return;
         }

         try {
            throw var81;
         } catch (Throwable var85) {
            return;
         }
      }

      try {
         String var54;
         if (field(manifest, "kind").isEmpty()) {
            var54 = "client";
         } else {
            var54 = field(manifest, "kind");
         }

         kind = var54;
         user = field(manifest, "user");

         try {
            Path var79 = FabricLoader.getInstance().getGameDir().resolve("clarity-user.txt");
            if (user != null && !user.isEmpty()) {
               Files.writeString(var79, user);
            } else if (Files.exists(var79)) {
               user = Files.readString(var79).trim();
            }
         } catch (Throwable var83) {
         }
      } catch (Throwable var84) {
      }
   }

   private static String field(String var0, String var1) {
      int var6 = var0.indexOf("\"" + var1 + "\"");
      if (var6 < 0) {
         return "";
      } else {
         int var34 = var6 + var1.length() + 2;
         int var7 = var0.indexOf(58, var34);
         if (var7 < 0) {
            return "";
         } else {
            int var36 = var7 + 1;
            int var8 = var0.indexOf(34, var36);
            if (var8 < 0) {
               return "";
            } else {
               int var38 = var8 + 1;
               int var9 = var0.indexOf(34, var38);
               return var9 < 0 ? "" : var0.substring(var8 + 1, var9);
            }
         }
      }
   }
}
