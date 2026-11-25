package need.clarity.sec;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

final class Diag$TeeStream extends OutputStream {
   private final OutputStream base;
   private final String tag;
   private final ByteArrayOutputStream buf;

   Diag$TeeStream(OutputStream base, String tag) {
      ByteArrayOutputStream buffer = new ByteArrayOutputStream();
      this.buf = buffer;
      this.base = base;
      this.tag = tag;
   }

   @Override
   public void write(int value) {
      byte[] singleByte = new byte[1];
      byte byteValue = (byte)value;
      singleByte[0] = byteValue;
      this.write(singleByte, 0, 1);
   }

   @Override
   public void write(byte[] bytes, int offset, int length) {
      this.base.write(bytes, offset, length);
      String completeText = null;
      ByteArrayOutputStream lineBuffer = this.buf;
      synchronized (lineBuffer) {
         this.buf.write(bytes, offset, length);
         byte[] bufferedBytes = this.buf.toByteArray();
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
            this.buf.reset();
            if (remainingByteCount > 0) {
               this.buf.write(bufferedBytes, lastNewlineIndex + 1, remainingByteCount);
            }
         }

         if (this.buf.size() > 8192) {
            this.buf.reset();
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
   public void flush() {
      this.base.flush();
   }
}
