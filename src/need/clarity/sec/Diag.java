package need.clarity.sec;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

/**
 * Compatibility facade for older diagnostic call sites.
 *
 * <p>Diagnostics are intentionally inert in the standalone client. In
 * particular, this class does not start threads, capture process output, or
 * contact a remote service.</p>
 */
public final class Diag {
   private Diag() {
   }

   public static synchronized void start() {
   }

   public static void setEnabled(boolean enabled) {
   }

   public static boolean enabled() {
      return false;
   }

   public static void phase(String phase) {
   }

   public static void log(String message) {
   }

   interface StringSupplier {
      String get();
   }

   static final class TeeStream extends OutputStream {
      private final OutputStream delegateOutputStream;
      private final String tag;
      private final ByteArrayOutputStream pendingLineBytes;

      TeeStream(OutputStream delegateOutputStream, String tag) {
         ByteArrayOutputStream buffer = new ByteArrayOutputStream();
         this.pendingLineBytes = buffer;
         this.delegateOutputStream = delegateOutputStream;
         this.tag = tag;
      }

      @Override
      public void write(int value) throws IOException {
         byte[] singleByte = new byte[1];
         byte byteValue = (byte)value;
         singleByte[0] = byteValue;
         this.write(singleByte, 0, 1);
      }

      @Override
      public void write(byte[] bytes, int offset, int length) throws IOException {
         this.delegateOutputStream.write(bytes, offset, length);
         String completeText = null;
         ByteArrayOutputStream lineBuffer = this.pendingLineBytes;
         synchronized (lineBuffer) {
            this.pendingLineBytes.write(bytes, offset, length);
            byte[] bufferedBytes = this.pendingLineBytes.toByteArray();
            int lastNewlineIndex = -1;

            for (int index = bufferedBytes.length - 1; index >= 0; index += -1) {
               if (bufferedBytes[index] == 10) {
                  lastNewlineIndex = index;
                  break;
               }
            }

            if (lastNewlineIndex >= 0) {
               int completeLineEnd = lastNewlineIndex + 1;
               Charset utf8 = StandardCharsets.UTF_8;
               String bufferedText = new String(bufferedBytes, 0, completeLineEnd, utf8);
               completeText = bufferedText;
               int remainingByteCount = bufferedBytes.length - (lastNewlineIndex + 1);
               this.pendingLineBytes.reset();
               if (remainingByteCount > 0) {
                  this.pendingLineBytes.write(bufferedBytes, lastNewlineIndex + 1, remainingByteCount);
               }
            }

            if (this.pendingLineBytes.size() > 8192) {
               this.pendingLineBytes.reset();
            }
         }

         if (completeText != null) {
            for (String line : completeText.split("\n")) {
               if (!line.isBlank()) {
                  Diag.log(this.tag + ": " + line);
               }
            }
         }
      }

      @Override
      public void flush() throws IOException {
         this.delegateOutputStream.flush();
      }
   }
}
