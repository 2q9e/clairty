package need.clarity.nvg;

import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import org.lwjgl.nanovg.NanoVG;
import org.lwjgl.system.MemoryUtil;

public final class ClarityFonts {
   public static final String INTER = "inter";
   public static final String INTER_MEDIUM = "inter-med";
   public static final String INTER_SEMIBOLD = "inter-sb";
   private static final List<ByteBuffer> RETAINED;
   private static boolean loaded = false;

   private ClarityFonts() {
   }

   public static void loadAll(long var0) {
      if (!loaded) {
         tryLoad(var0, "inter", "Inter-Regular");
         tryLoad(var0, "inter-med", "Inter-Medium");
         tryLoad(var0, "inter-sb", "Inter-SemiBold");
         loaded = true;
      }
   }

   public static void loadInto(long var0) {
      tryLoad(var0, "inter", "Inter-Regular");
      tryLoad(var0, "inter-med", "Inter-Medium");
      tryLoad(var0, "inter-sb", "Inter-SemiBold");
   }

   public static boolean isLoaded() {
      return loaded;
   }

   public static void free() {
      Iterator var1 = RETAINED.iterator();

      while (var1.hasNext()) {
         MemoryUtil.memFree((ByteBuffer)var1.next());
      }

      RETAINED.clear();
      loaded = false;
   }

   private static void tryLoad(long var0, String var2, String var3) {
      ByteBuffer var9 = readQuietly("/fonts/" + var3 + ".ttf");
      if (var9 == null) {
         var9 = readQuietly("/assets/clarity/fonts/" + var3 + ".ttf");
      }

      if (var9 != null) {
         RETAINED.add(var9);
         NanoVG.nvgCreateFontMem(var0, var2, var9, false);
      }
   }

   private static ByteBuffer readQuietly(String resourcePath) {
      InputStream resource = ClarityFonts.class.getResourceAsStream(resourcePath);
      if (resource == null) {
         return null;
      }

      try (InputStream input = resource) {
         byte[] data = input.readAllBytes();
         ByteBuffer buffer = MemoryUtil.memAlloc(data.length);
         buffer.put(data).flip();
         return buffer;
      } catch (IOException exception) {
         return null;
      }
   }

   static {
      ArrayList var0 = new ArrayList();
      RETAINED = var0;
   }
}
