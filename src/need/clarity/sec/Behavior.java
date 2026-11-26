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
         Runnable behaviorSampler = () -> {
            while (true) {
               try {
                  Thread.sleep(60000L);
                  Telemetry.info("behavior.beat", sample());
                  Map<String, Object> integrityResults = Integrity.scan();
                  Object taintCount = integrityResults.get("taint");
                  if (taintCount instanceof Number && ((Number)taintCount).intValue() > 0) {
                     Telemetry.alert("integrity.taint", integrityResults);
                  }
               } catch (InterruptedException samplerInterrupted) {
                  return;
               } catch (Throwable samplingFailure) {
               }
            }
         };
         String threadName = "clarity-behavior";
         Thread samplerThread = new Thread(behaviorSampler, threadName);
         samplerThread.setDaemon(true);
         samplerThread.start();
      }
   }

   public static Map<String, Object> sample() {
      LinkedHashMap<String, Object> sample = new LinkedHashMap<>();
      Map<String, Object> sampleData = sample;

      try {
         sampleData.put("hwid", HWIDUtil.getHWID());
         MemoryMXBean memoryBean = ManagementFactory.getMemoryMXBean();
         ThreadMXBean threadBean = ManagementFactory.getThreadMXBean();
         ClassLoadingMXBean classLoadingBean = ManagementFactory.getClassLoadingMXBean();
         long heapUsedBytes = memoryBean.getHeapMemoryUsage().getUsed();
         long loadedClassCount = classLoadingBean.getLoadedClassCount();
         long sampledAtNanos = System.nanoTime();
         sampleData.put("uptimeMs", (sampledAtNanos - START_NS) / 1000000L);
         sampleData.put("heapUsedMB", heapUsedBytes / 1048576L);
         sampleData.put("classes", loadedClassCount);
         sampleData.put("threads", threadBean.getThreadCount());
         sampleData.put("peakThreads", threadBean.getPeakThreadCount());
         sampleData.put("moduleToggles", MODULE_TOGGLES.get());
         sampleData.put("guiOpens", GUI_OPENS.get());
         if (lastSampleNs != 0L) {
            long elapsedSinceLastSampleMs = (sampledAtNanos - lastSampleNs) / 1000000L;
            String elapsedTimeKey = "sinceLastMs";
            Long elapsedTimeValue = elapsedSinceLastSampleMs;
            sampleData.put(elapsedTimeKey, elapsedTimeValue);
            sampleData.put("heapDeltaMB", (heapUsedBytes - lastHeapUsed) / 1048576L);
            sampleData.put("classDelta", loadedClassCount - lastClassCount);
         }

         lastHeapUsed = heapUsedBytes;
         lastClassCount = loadedClassCount;
         lastSampleNs = sampledAtNanos;
         boolean headless;
         if (isHeadless() && nz(System.getenv("DISPLAY")).isEmpty() && nz(System.getenv("WAYLAND_DISPLAY")).isEmpty()) {
            headless = true;
         } else {
            headless = false;
         }

         sampleData.put("display", nz(System.getenv("DISPLAY")));
         sampleData.put("wayland", nz(System.getenv("WAYLAND_DISPLAY")));
         sampleData.put("headless", headless);
         sampleData.put("graphics", nz(System.getenv("LIBGL_ALWAYS_SOFTWARE")));
         sampleData.put("ctime", ManagementFactory.getRuntimeMXBean().getStartTime());
         sampleData.put("clientFlags", "");
      } catch (Throwable samplingFailure) {
         sample.put("error", String.valueOf(samplingFailure));
      }

      return sample;
   }

   private static boolean isHeadless() {
      try {
         return GraphicsEnvironment.isHeadless();
      } catch (Throwable headlessCheckFailure) {
         return false;
      }
   }

   private static String nz(String environmentValue) {
      String normalizedValue;
      if (environmentValue == null) {
         normalizedValue = "";
      } else {
         normalizedValue = environmentValue;
      }

      return normalizedValue;
   }

   static {
      AtomicLong moduleToggleCounter = new AtomicLong();
      MODULE_TOGGLES = moduleToggleCounter;
      AtomicLong guiOpenCounter = new AtomicLong();
      GUI_OPENS = guiOpenCounter;
   }
}
