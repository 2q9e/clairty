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

   public CoreLoader(ClassLoader var1, PayloadClient var2, String var3, String var4, boolean var5) {
      super(var1);
      this.client = var2;
      this.hwid = var3;
      this.build = var4;
      this.hidden = var5;
   }

   @Override
   protected Class<?> findClass(String var1) {
      try {
         PayloadClient$Blob var9 = this.client.fetch(var1, this.hwid, this.build);
         byte[] var10 = null;
         if (NativeVault.available()) {
            try {
               if (var9.wrapped() != null) {
                  var10 = NativeVault.decryptWrapped(var1, var9.wrapped(), var9.data());
               } else if (var9.key() != null) {
                  var10 = NativeVault.decryptOnce(var1, var9.key(), var9.data());
               }
            } catch (Throwable var121) {
            }
         }

         if (var10 == null && var9.wrapped() != null && Kx25519.hasPin()) {
            try {
               var10 = Kx25519.get().unwrap(var9.wrapped(), var9.data());
            } catch (Throwable var120) {
            }
         }

         if (var10 == null && var9.key() != null) {
            byte[] var10000 = Arrays.copyOf(var9.data(), 12);
            byte[] var12 = Arrays.copyOfRange(var9.data(), 12, var9.data().length);
            Cipher var13 = Cipher.getInstance("AES/GCM/NoPadding");
            byte[] var106 = var9.key();
            String var7 = "AES";
            SecretKeySpec var89 = new SecretKeySpec(var106, var7);
            byte[] var8 = var10000;
            GCMParameterSpec var98 = new GCMParameterSpec(128, var8);
            var13.init(2, var89, var98);
            var10 = var13.doFinal(var12);
         }

         if (var10 == null) {
            ClassNotFoundException var60 = new ClassNotFoundException(var1);
            throw var60;
         } else {
            Class var118;
            try {
               if (this.hidden) {
                  Lookup var124 = MethodHandles.lookup();
                  ClassOption[] var100 = new ClassOption[1];
                  ClassOption var113 = ClassOption.NESTMATE;
                  var100[0] = var113;
                  var118 = var124.defineHiddenClass(var10, true, var100).lookupClass();
               } else {
                  var118 = this.defineClass(var1, var10, 0, var10.length);
               }
            } catch (Throwable var119) {
               Arrays.fill(var10, (byte)0);
               throw var119;
            }

            Arrays.fill(var10, (byte)0);
            return var118;
         }
      } catch (ClassNotFoundException var122) {
         throw var122;
      } catch (Throwable var123) {
         String var92 = var1 + " [" + var123.getClass().getSimpleName() + ": " + var123.getMessage() + "]";
         ClassNotFoundException var53 = new ClassNotFoundException(var92, var123);
         throw var53;
      }
   }
}
