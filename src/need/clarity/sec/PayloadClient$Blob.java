package need.clarity.sec;

public record PayloadClient$Blob() {
   private final byte[] key;
   private final byte[] wrapped;
   private final byte[] data;

   public PayloadClient$Blob(byte[] var1, byte[] var2, byte[] var3) {
      this.key = var1;
      this.wrapped = var2;
      this.data = var3;
   }
}
