package need.clarity.sec;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

final class Diag$TeeStream extends OutputStream {
   private final OutputStream base;
   private final String tag;
   private final ByteArrayOutputStream buf;

   Diag$TeeStream(OutputStream var1, String var2) {
      ByteArrayOutputStream var4 = new ByteArrayOutputStream();
      this.buf = var4;
      this.base = var1;
      this.tag = var2;
   }

   @Override
   public void write(int var1) {
      byte[] var6 = new byte[1];
      byte var9 = (byte)var1;
      var6[0] = var9;
      this.write(var6, 0, 1);
   }

   @Override
   public void write(byte[] var1, int var2, int var3) {
      this.base.write(var1, var2, var3);
      String var10 = null;
      ByteArrayOutputStream var19 = this.buf;
      synchronized (var19) {
         this.buf.write(var1, var2, var3);
         byte[] var12 = this.buf.toByteArray();
         int var13 = -1;

         for (int var14 = var12.length - 1; var14 >= 0; var14 += -1) {
            if (var12[var14] == 10) {
               var13 = var14;
               break;
            }
         }

         if (var13 >= 0) {
            int var87 = var13 + 1;
            Charset var88 = StandardCharsets.UTF_8;
            String var37 = new String(var12, 0, var87, var88);
            var10 = var37;
            int var92 = var12.length - (var13 + 1);
            this.buf.reset();
            if (var92 > 0) {
               this.buf.write(var12, var13 + 1, var92);
            }
         }

         if (this.buf.size() > 8192) {
            this.buf.reset();
         }
      }

      if (var10 != null) {
         for (String var93 : var10.split("\n")) {
            if (!var93.isBlank()) {
               Diag.log(this.tag + ": " + var93);
            }
         }
      }
   }

   @Override
   public void flush() {
      this.base.flush();
   }
}
