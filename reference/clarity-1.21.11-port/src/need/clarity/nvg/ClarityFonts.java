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

   public static void loadAll(long nanovgContext) {
      if (!loaded) {
         tryLoad(nanovgContext, "inter", "Inter-Regular");
         tryLoad(nanovgContext, "inter-med", "Inter-Medium");
         tryLoad(nanovgContext, "inter-sb", "Inter-SemiBold");
         loaded = true;
      }
   }

   public static void loadInto(long nanovgContext) {
      tryLoad(nanovgContext, "inter", "Inter-Regular");
      tryLoad(nanovgContext, "inter-med", "Inter-Medium");
      tryLoad(nanovgContext, "inter-sb", "Inter-SemiBold");
   }

   public static boolean isLoaded() {
      return loaded;
   }

   public static void free() {
      Iterator<ByteBuffer> retainedFonts = RETAINED.iterator();

      while (retainedFonts.hasNext()) {
         MemoryUtil.memFree(retainedFonts.next());
      }

      RETAINED.clear();
      loaded = false;
   }

   private static void tryLoad(long nanovgContext, String fontName, String resourceName) {
      ByteBuffer fontData = readQuietly("/fonts/" + resourceName + ".ttf");
      if (fontData == null) {
         fontData = readQuietly("/assets/clarity/fonts/" + resourceName + ".ttf");
      }

      if (fontData != null) {
         RETAINED.add(fontData);
         NanoVG.nvgCreateFontMem(nanovgContext, fontName, fontData, false);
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
      RETAINED = new ArrayList<>();
   }
}
