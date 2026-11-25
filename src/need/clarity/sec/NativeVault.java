package need.clarity.sec;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Locale;

public final class NativeVault {
   private static boolean available = false;
   private static boolean tried = false;

   private NativeVault() {
   }

   public static synchronized boolean available() {
      if (!tried) {
         tried = true;
         available = load();
      }

      return available;
   }

   private static boolean load() {
      try {
         String libraryPath = System.getProperty("clarity.nativ");
         if (libraryPath == null) {
            libraryPath = System.getenv("CLARITY_NATIV");
         }

         if (libraryPath != null && !libraryPath.isBlank()) {
            System.load(libraryPath);
         } else {
            String resourcePath = "/nativ/" + libraryName();
            try (InputStream libraryResource = NativeVault.class.getResourceAsStream(resourcePath)) {
               if (libraryResource == null) {
                  return false;
               }

               Path extractedLibrary = Files.createTempFile("clarity", librarySuffix());
               Files.copy(libraryResource, extractedLibrary, StandardCopyOption.REPLACE_EXISTING);
               extractedLibrary.toFile().deleteOnExit();
               System.load(extractedLibrary.toAbsolutePath().toString());
            }
         }
      } catch (Throwable libraryLoadFailure) {
         return false;
      }

      try {
         harden();
      } catch (Throwable hardeningFailure) {
      }

      return true;
   }

   private static boolean isWindows() {
      return System.getProperty("os.name", "").toLowerCase(Locale.ROOT).contains("win");
   }

   private static boolean isMacOS() {
      String operatingSystemName = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
      boolean isMacOS;
      if (!operatingSystemName.contains("mac") && !operatingSystemName.contains("darwin")) {
         isMacOS = false;
      } else {
         isMacOS = true;
      }

      return isMacOS;
   }

   private static String libraryName() {
      String libraryName;
      if (isWindows()) {
         libraryName = "libclarity.dll";
      } else if (isMacOS()) {
         libraryName = "libclarity.dylib";
      } else {
         libraryName = "libclarity.so";
      }

      return libraryName;
   }

   private static String librarySuffix() {
      String librarySuffix;
      if (isWindows()) {
         librarySuffix = ".dll";
      } else if (isMacOS()) {
         librarySuffix = ".dylib";
      } else {
         librarySuffix = ".so";
      }

      return librarySuffix;
   }

   public static native void putKey(String keyId, byte[] keyBytes);

   public static native byte[] decrypt(String keyId, byte[] encryptedData);

   public static native void wipe(String keyId);

   public static native void harden();

   public static native int selfCheck();

   public static native byte[] kxInit();

   public static native boolean kxFinish(byte[] serverSalt, byte[] additionalKeyMaterial);

   public static native byte[] decryptWrapped(String keyId, byte[] wrappedKey, byte[] encryptedPayload);

   public static native boolean hasPin();

   public static byte[] decryptOnce(String keyId, byte[] keyBytes, byte[] encryptedData) {
      if (available() && keyBytes != null) {
         byte[] decryptedData;
         try {
            putKey(keyId, keyBytes);
            decryptedData = decrypt(keyId, encryptedData);
         } catch (Throwable decryptionFailure) {
            try {
               wipe(keyId);
            } catch (Throwable cleanupFailure) {
            }

            throw decryptionFailure;
         }

         try {
            wipe(keyId);
         } catch (Throwable cleanupFailure) {
         }

         return decryptedData;
      } else {
         return null;
      }
   }

}
