package need.clarity.sec;

import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodHandles.Lookup;
import java.lang.invoke.MethodHandles.Lookup.ClassOption;
import java.util.Arrays;
import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;

public class CoreLoader extends ClassLoader {
   private final PayloadClient client;
   private final String hwid;
   private final String build;
   private final boolean hidden;

   public CoreLoader(ClassLoader parentClassLoader, PayloadClient client, String hardwareId, String buildId, boolean hidden) {
      super(parentClassLoader);
      this.client = client;
      this.hwid = hardwareId;
      this.build = buildId;
      this.hidden = hidden;
   }

   @Override
   protected Class<?> findClass(String className) throws ClassNotFoundException {
      try {
         PayloadClient.Blob payloadBlob = this.client.fetch(className, this.hwid, this.build);
         byte[] classBytes = null;
         if (NativeVault.available()) {
            try {
               if (payloadBlob.wrapped() != null) {
                  classBytes = NativeVault.decryptWrapped(className, payloadBlob.wrapped(), payloadBlob.data());
               } else if (payloadBlob.key() != null) {
                  classBytes = NativeVault.decryptOnce(className, payloadBlob.key(), payloadBlob.data());
               }
            } catch (Throwable nativeDecryptionFailure) {
            }
         }

         if (classBytes == null && payloadBlob.wrapped() != null && X25519KeyExchange.hasPin()) {
            try {
               classBytes = X25519KeyExchange.get().unwrap(payloadBlob.wrapped(), payloadBlob.data());
            } catch (Throwable wrappedDecryptionFailure) {
            }
         }

         if (classBytes == null && payloadBlob.key() != null) {
            byte[] gcmNonce = Arrays.copyOf(payloadBlob.data(), 12);
            byte[] encryptedClassBytes = Arrays.copyOfRange(payloadBlob.data(), 12, payloadBlob.data().length);
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            byte[] keyBytes = payloadBlob.key();
            String keyAlgorithm = "AES";
            SecretKeySpec secretKey = new SecretKeySpec(keyBytes, keyAlgorithm);
            byte[] initializationVector = gcmNonce;
            GCMParameterSpec gcmParameters = new GCMParameterSpec(128, initializationVector);
            cipher.init(2, secretKey, gcmParameters);
            classBytes = cipher.doFinal(encryptedClassBytes);
         }

         if (classBytes == null) {
            ClassNotFoundException classNotFound = new ClassNotFoundException(className);
            throw classNotFound;
         } else {
            Class<?> loadedClass;
            try {
               if (this.hidden) {
                  Lookup lookup = MethodHandles.lookup();
                  ClassOption[] classOptions = new ClassOption[1];
                  ClassOption nestmateOption = ClassOption.NESTMATE;
                  classOptions[0] = nestmateOption;
                  loadedClass = lookup.defineHiddenClass(classBytes, true, classOptions).lookupClass();
               } else {
                  loadedClass = this.defineClass(className, classBytes, 0, classBytes.length);
               }
            } catch (Throwable classDefinitionFailure) {
               Arrays.fill(classBytes, (byte)0);
               throw classDefinitionFailure;
            }

            Arrays.fill(classBytes, (byte)0);
            return loadedClass;
         }
      } catch (ClassNotFoundException classNotFoundException) {
         throw classNotFoundException;
      } catch (Throwable classLoadingFailure) {
         String failureDescription = className + " [" + classLoadingFailure.getClass().getSimpleName() + ": " + classLoadingFailure.getMessage() + "]";
         ClassNotFoundException classNotFound = new ClassNotFoundException(failureDescription, classLoadingFailure);
         throw classNotFound;
      }
   }
}
