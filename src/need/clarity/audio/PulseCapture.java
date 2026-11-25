package need.clarity.audio;

import com.sun.jna.Native;
import com.sun.jna.NativeLong;
import com.sun.jna.Pointer;
import com.sun.jna.ptr.IntByReference;

public final class PulseCapture {
   public static final String MONITOR = "@DEFAULT_MONITOR@";
   private static volatile Boolean available = null;
   private static PulseSimpleLib lib;
   private final Pointer handle;
   private final IntByReference err = new IntByReference();

   private PulseCapture(Pointer var1) {
      this.handle = var1;
   }

   public static synchronized boolean available() {
      if (available != null) {
         return available;
      } else {
         String var0 = System.getProperty("os.name", "").toLowerCase();
         if (!var0.contains("linux") && !var0.contains("bsd")) {
            available = false;
            return false;
         } else {
            for (String var4 : new String[]{"pulse-simple", "libpulse-simple.so.0"}) {
               try {
                  lib = (PulseSimpleLib)Native.load(var4, PulseSimpleLib.class);
                  available = true;
                  return true;
               } catch (Throwable var5) {
               }
            }

            available = false;
            return false;
         }
      }
   }

   public static PulseCapture open(String var0, int var1, int var2, int var3) {
      if (!available()) {
         return null;
      } else {
         PaSampleSpec var4 = new PaSampleSpec();
         var4.format = 3;
         var4.rate = var1;
         var4.channels = (byte)var2;
         PaBufferAttr var5 = new PaBufferAttr();
         var5.fragsize = var3;
         IntByReference var6 = new IntByReference();
         Pointer var7 = lib.pa_simple_new(null, "Minecraft (Clarity Music Beats)", 2, var0, "Music Beats", var4, null, var5, var6);
         return var7 == null ? null : new PulseCapture(var7);
      }
   }

   public boolean read(byte[] var1) {
      return lib.pa_simple_read(this.handle, var1, new NativeLong(var1.length), this.err) >= 0;
   }

   public void close() {
      try {
         lib.pa_simple_free(this.handle);
      } catch (Throwable var1) {
      }
   }
}
