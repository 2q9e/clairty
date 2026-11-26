package need.clarity.audio;

import com.sun.jna.Native;
import com.sun.jna.NativeLong;
import com.sun.jna.Pointer;
import com.sun.jna.ptr.IntByReference;

public final class PulseCapture {
   public static final String MONITOR = "@DEFAULT_MONITOR@";
   private static volatile Boolean available = null;
   private static PulseSimpleLib pulseSimpleLibrary;
   private final Pointer handle;
   private final IntByReference errorCode = new IntByReference();

   private PulseCapture(Pointer handle) {
      this.handle = handle;
   }

   public static synchronized boolean available() {
      if (available != null) {
         return available;
      } else {
         String operatingSystem = System.getProperty("os.name", "").toLowerCase();
         if (!operatingSystem.contains("linux") && !operatingSystem.contains("bsd")) {
            available = false;
            return false;
         } else {
            for (String libraryName : new String[]{"pulse-simple", "libpulse-simple.so.0"}) {
               try {
                  pulseSimpleLibrary = (PulseSimpleLib)Native.load(libraryName, PulseSimpleLib.class);
                  available = true;
                  return true;
               } catch (Throwable ignored) {
               }
            }

            available = false;
            return false;
         }
      }
   }

   public static PulseCapture open(String deviceName, int sampleRate, int channelCount, int fragmentSize) {
      if (!available()) {
         return null;
      } else {
         PaSampleSpec sampleSpec = new PaSampleSpec();
         sampleSpec.format = 3;
         sampleSpec.rate = sampleRate;
         sampleSpec.channels = (byte)channelCount;
         PaBufferAttr bufferAttributes = new PaBufferAttr();
         bufferAttributes.fragsize = fragmentSize;
         IntByReference errorCode = new IntByReference();
         Pointer handle = pulseSimpleLibrary.pa_simple_new(
            null, "Minecraft (Clarity Music Beats)", 2, deviceName, "Music Beats", sampleSpec, null, bufferAttributes, errorCode
         );
         return handle == null ? null : new PulseCapture(handle);
      }
   }

   public boolean read(byte[] buffer) {
      return pulseSimpleLibrary.pa_simple_read(this.handle, buffer, new NativeLong(buffer.length), this.errorCode) >= 0;
   }

   public void close() {
      try {
         pulseSimpleLibrary.pa_simple_free(this.handle);
      } catch (Throwable ignored) {
      }
   }
}
