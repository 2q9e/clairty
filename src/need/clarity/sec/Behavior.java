package need.clarity.sec;

import java.awt.GraphicsEnvironment;
import java.lang.management.ClassLoadingMXBean;
import java.lang.management.ManagementFactory;
import java.lang.management.MemoryMXBean;
import java.lang.management.ThreadMXBean;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;
import need.clarity.util.HWIDUtil;

public final class Behavior {
   private static final AtomicLong MODULE_TOGGLES;
   private static final AtomicLong GUI_OPENS;
   private static final long START_NS = System.nanoTime();
   private static volatile long lastHeapUsed = 0L;
   private static volatile long lastClassCount = 0L;
   private static volatile long lastSampleNs = 0L;
   private static volatile boolean started = false;

   public static void recordModuleToggle() {
      MODULE_TOGGLES.incrementAndGet();
   }

   public static synchronized void start() {
      if (!started) {
         started = true;
         Runnable var1 = () -> {
            while (true) {
               try {
                  Thread.sleep(60000L);
                  Telemetry.info("behavior.beat", sample());
                  Map var3 = Integrity.scan();
                  Object var4 = var3.get("taint");
                  if (var4 instanceof Number && ((Number)var4).intValue() > 0) {
                     Telemetry.alert("integrity.taint", var3);
                  }
               } catch (InterruptedException var5x) {
                  return;
               } catch (Throwable var6) {
               }
            }
         };
         String var2 = "clarity-behavior";
         Thread var5 = new Thread(var1, var2);
         var5.setDaemon(true);
         var5.start();
      }
   }

   public static Map<String, Object> sample() {
      LinkedHashMap var0 = new LinkedHashMap();
      LinkedHashMap var4 = var0;

      try {
         var4.put("hwid", HWIDUtil.getHWID());
         MemoryMXBean var10000 = ManagementFactory.getMemoryMXBean();
         ThreadMXBean var6 = ManagementFactory.getThreadMXBean();
         ClassLoadingMXBean var7 = ManagementFactory.getClassLoadingMXBean();
         long var8 = var10000.getHeapMemoryUsage().getUsed();
         long var10 = var7.getLoadedClassCount();
         long var12 = System.nanoTime();
         var4.put("uptimeMs", (var12 - START_NS) / 1000000L);
         var4.put("heapUsedMB", var8 / 1048576L);
         var4.put("classes", var10);
         var4.put("threads", var6.getThreadCount());
         var4.put("peakThreads", var6.getPeakThreadCount());
         var4.put("moduleToggles", MODULE_TOGGLES.get());
         var4.put("guiOpens", GUI_OPENS.get());
         if (lastSampleNs != 0L) {
            long var191 = (var12 - lastSampleNs) / 1000000L;
            String var100 = "sinceLastMs";
            Long var147 = var191;
            var4.put(var100, var147);
            var4.put("heapDeltaMB", (var8 - lastHeapUsed) / 1048576L);
            var4.put("classDelta", var10 - lastClassCount);
         }

         lastHeapUsed = var8;
         lastClassCount = var10;
         lastSampleNs = var12;
         boolean var91;
         if (isHeadless() && nz(System.getenv("DISPLAY")).isEmpty() && nz(System.getenv("WAYLAND_DISPLAY")).isEmpty()) {
            var91 = true;
         } else {
            var91 = false;
         }

         var4.put("display", nz(System.getenv("DISPLAY")));
         var4.put("wayland", nz(System.getenv("WAYLAND_DISPLAY")));
         var4.put("headless", var91);
         var4.put("graphics", nz(System.getenv("LIBGL_ALWAYS_SOFTWARE")));
         var4.put("ctime", ManagementFactory.getRuntimeMXBean().getStartTime());
         var4.put("clientFlags", "");
      } catch (Throwable var190) {
         var0.put("error", String.valueOf(var190));
      }

      return var0;
   }

   private static boolean isHeadless() {
      try {
         return GraphicsEnvironment.isHeadless();
      } catch (Throwable var1) {
         return false;
      }
   }

   private static String nz(String var0) {
      String var2;
      if (var0 == null) {
         var2 = "";
      } else {
         var2 = var0;
      }

      return var2;
   }

   static {
      AtomicLong var0 = new AtomicLong();
      MODULE_TOGGLES = var0;
      AtomicLong var1 = new AtomicLong();
      GUI_OPENS = var1;
   }
}
