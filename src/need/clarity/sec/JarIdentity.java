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
      Path jarPath;
      try {
         jarPath = Path.of(JarIdentity.class.getProtectionDomain().getCodeSource().getLocation().toURI());
         if (!Files.isRegularFile(jarPath)) {
            return;
         }
      } catch (Throwable codeSourceFailure) {
         return;
      }

      label81: {
         Throwable archiveReadFailure;
         try {
            label83: {
               File jarFile = jarPath.toFile();
               ZipFile openedArchive = new ZipFile(jarFile);
               ZipFile archive = openedArchive;

               try {
                  ZipEntry manifestEntry = archive.getEntry("META-INF/CLARITY.MANIFEST");
                  if (manifestEntry != null) {
                     byte[] manifestBytes = archive.getInputStream(manifestEntry).readAllBytes();
                     Charset utf8 = StandardCharsets.UTF_8;
                     String manifestText = new String(manifestBytes, utf8);
                     manifest = manifestText;
                  }

                  ZipEntry signatureEntry = archive.getEntry("META-INF/CLARITY.SIG");
                  if (signatureEntry != null) {
                     byte[] signatureBytes = archive.getInputStream(signatureEntry).readAllBytes();
                     Charset utf8 = StandardCharsets.UTF_8;
                     String signatureText = new String(signatureBytes, utf8);
                     signature = signatureText.trim();
                  }
               } catch (Throwable archiveFailure) {
                  archiveReadFailure = archiveFailure;

                  try {
                     archive.close();
                  } catch (Throwable archiveCloseFailure) {
                     archiveFailure.addSuppressed(archiveCloseFailure);
                  }
                  break label83;
               }

               openedArchive.close();
               break label81;
            }
         } catch (Throwable archiveOpenFailure) {
            return;
         }

         try {
            throw archiveReadFailure;
         } catch (Throwable archiveFailure) {
            return;
         }
      }

      try {
         String manifestKind;
         if (field(manifest, "kind").isEmpty()) {
            manifestKind = "client";
         } else {
            manifestKind = field(manifest, "kind");
         }

         kind = manifestKind;
         user = field(manifest, "user");

         try {
            Path userOverridePath = FabricLoader.getInstance().getGameDir().resolve("clarity-user.txt");
            if (user != null && !user.isEmpty()) {
               Files.writeString(userOverridePath, user);
            } else if (Files.exists(userOverridePath)) {
               user = Files.readString(userOverridePath).trim();
            }
         } catch (Throwable userOverrideFailure) {
         }
      } catch (Throwable manifestProcessingFailure) {
      }
   }

   private static String field(String manifestText, String fieldName) {
      int fieldNameIndex = manifestText.indexOf("\"" + fieldName + "\"");
      if (fieldNameIndex < 0) {
         return "";
      } else {
         int valueSearchStart = fieldNameIndex + fieldName.length() + 2;
         int colonIndex = manifestText.indexOf(58, valueSearchStart);
         if (colonIndex < 0) {
            return "";
         } else {
            int quotedValueSearchStart = colonIndex + 1;
            int openingQuoteIndex = manifestText.indexOf(34, quotedValueSearchStart);
            if (openingQuoteIndex < 0) {
               return "";
            } else {
               int valueStart = openingQuoteIndex + 1;
               int closingQuoteIndex = manifestText.indexOf(34, valueStart);
               return closingQuoteIndex < 0 ? "" : manifestText.substring(openingQuoteIndex + 1, closingQuoteIndex);
            }
         }
      }
   }
}
