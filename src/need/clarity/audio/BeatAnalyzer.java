package need.clarity.audio;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Mixer;
import javax.sound.sampled.TargetDataLine;
import javax.sound.sampled.Mixer.Info;

public final class BeatAnalyzer {
   public static final int BANDS = 32;
   public static final String DESKTOP = "Desktop Audio";
   private static final int N = 1024;
   private static final int HOP = 512;
   private static final float RATE = 44100.0F;
   private static final String[] LOOPBACK_HINTS = new String[]{
      "monitor", "stereo mix", "loopback", "what u hear", "wave out", "cable output", "blackhole", "soundflower", "mix"
   };
   private static final float[] bands = new float[32];
   private static final float[] peaks = new float[32];
   private static volatile float bass = 0.0F;
   private static final long[] beatTimes = new long[4];
   private static int beatIdx = 0;
   private static volatile boolean running = false;
   private static volatile boolean hasAudio = false;
   private static volatile String deviceName = "";
   private static volatile float sensitivity = 1.0F;
   private static Thread thread;
   private static String wantedDevice = null;

   private BeatAnalyzer() {
   }

   public static synchronized void start(String var0) {
      String var1 = var0 == null ? "" : var0.trim();
      if (!running || !var1.equals(wantedDevice)) {
         stop();
         wantedDevice = var1;
         running = true;
         thread = new Thread(() -> loop(var1), "clarity-music-beats");
         thread.setDaemon(true);
         thread.start();
      }
   }

   public static synchronized void stop() {
      running = false;
      if (thread != null) {
         thread.interrupt();
         thread = null;
      }

      hasAudio = false;
   }

   public static void setSensitivity(float var0) {
      sensitivity = Math.max(0.1F, var0);
   }

   public static boolean hasAudio() {
      return hasAudio;
   }

   public static String device() {
      return deviceName;
   }

   public static float bass() {
      return bass;
   }

   public static void copyBands(float[] var0, float[] var1) {
      synchronized (bands) {
         System.arraycopy(bands, 0, var0, 0, 32);
         System.arraycopy(peaks, 0, var1, 0, 32);
      }
   }

   public static void beatAges(float[] var0, long var1) {
      synchronized (beatTimes) {
         for (int var4 = 0; var4 < 4; var4++) {
            long var5 = beatTimes[(beatIdx - 1 - var4 + 8) % 4];
            var0[var4] = var5 == 0L ? -1.0F : (float)((var1 - var5) / 1.0E9);
         }
      }
   }

   // $VF: Could not verify finally blocks. A semaphore variable has been added to preserve control flow.
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   private static void loop(String var0) {
      TargetDataLine var1 = null;
      PulseCapture var2 = null;
      boolean var41 = false /* VF: Semaphore variable */;

      label428: {
         label429: {
            try {
               var41 = true;
               boolean var3 = var0.isEmpty() || var0.equalsIgnoreCase("auto") || var0.equalsIgnoreCase("Desktop Audio");
               if (var3) {
                  var2 = PulseCapture.open("@DEFAULT_MONITOR@", 44100, 2, 2048);
                  if (var2 != null) {
                     deviceName = "Desktop Audio (what your speakers play)";
                  } else if (var0.equalsIgnoreCase("Desktop Audio")) {
                  }
               }

               if (var2 == null) {
                  var1 = open(var0.equalsIgnoreCase("Desktop Audio") ? "" : var0);
               }

               if (var2 == null && var1 == null) {
                  var41 = false;
                  break label428;
               }

               int var4 = var2 != null ? 2 : var1.getFormat().getChannels();
               byte[] var5 = new byte[1024 * var4];
               float[] var6 = new float[1024];
               float[] var7 = new float[1024];
               float[] var8 = new float[1024];
               float[] var9 = new float[1024];

               for (int var10 = 0; var10 < 1024; var10++) {
                  var9[var10] = (float)(0.5 - 0.5 * Math.cos((Math.PI * 2) * var10 / 1023.0));
               }

               float[] var50 = new float[32];
               Arrays.fill(var50, 0.001F);
               float var11 = 0.0F;
               float var12 = 0.001F;
               long var13 = 0L;
               int var15 = 0;
               hasAudio = true;

               while (running) {
                  if (Thread.currentThread().isInterrupted()) {
                     var41 = false;
                     break label429;
                  }

                  int var16;
                  if (var2 != null) {
                     var16 = var2.read(var5) ? var5.length : -1;
                  } else {
                     var16 = var1.read(var5, 0, var5.length);
                  }

                  if (var16 < 0) {
                     var41 = false;
                     break label429;
                  }

                  if (var16 > 0) {
                     int var17 = var16 / (2 * var4);
                     System.arraycopy(var6, var17, var6, 0, 1024 - var17);

                     for (int var18 = 0; var18 < var17; var18++) {
                        float var19 = 0.0F;

                        for (int var20 = 0; var20 < var4; var20++) {
                           int var21 = (var18 * var4 + var20) * 2;
                           var19 += (short)(var5[var21 + 1] << 8 | var5[var21] & 255) / 32768.0F;
                        }

                        var6[1024 - var17 + var18] = var19 / var4;
                     }

                     var15 = Math.min(1024, var15 + var17);
                     if (var15 >= 1024) {
                        for (int var51 = 0; var51 < 1024; var51++) {
                           var7[var51] = var6[var51] * var9[var51];
                           var8[var51] = 0.0F;
                        }

                        fft(var7, var8);
                        float[] var52 = new float[32];
                        float var53 = 0.0F;

                        for (int var54 = 0; var54 < 32; var54++) {
                           double var56 = 40.0 * Math.pow(400.0, var54 / 32.0);
                           double var23 = 40.0 * Math.pow(400.0, (var54 + 1) / 32.0);
                           int var25 = Math.max(1, (int)(var56 * 1024.0 / 44100.0));
                           int var26 = Math.max(var25 + 1, (int)(var23 * 1024.0 / 44100.0));
                           float var27 = 0.0F;

                           for (int var28 = var25; var28 < var26 && var28 < 512; var28++) {
                              var27 = Math.max(var27, var7[var28] * var7[var28] + var8[var28] * var8[var28]);
                           }

                           float var62 = (float)Math.sqrt(var27);
                           var50[var54] = Math.max(Math.max(var62, 0.05F), var50[var54] * 0.9985F);
                           float var29 = var62 / Math.max(var50[var54], 1.0E-4F);
                           var52[var54] = (float)Math.pow(Math.min(1.0F, var29), 0.8) * Math.min(1.0F, var50[var54] * 400.0F);
                           if (var23 < 160.0) {
                              var53 += var62;
                           }
                        }

                        float var55 = sensitivity;
                        synchronized (bands) {
                           for (int var22 = 0; var22 < 32; var22++) {
                              float var60 = Math.min(1.0F, var52[var22] * var55);
                              bands[var22] = var60 > bands[var22] ? bands[var22] + (var60 - bands[var22]) * 0.65F : bands[var22] * 0.82F;
                              peaks[var22] = Math.max(bands[var22], peaks[var22] - 0.012F);
                           }
                        }

                        var12 = Math.max(var53, var12 * 0.999F);
                        var11 = var11 * 0.94F + var53 * 0.06F;
                        float var58 = var53 / Math.max(var12, 1.0E-4F);
                        bass = bass * 0.7F + Math.min(1.0F, var58 * var55) * 0.3F;
                        long var59 = System.nanoTime();
                        if (var53 > 0.8F && var53 > var11 * (1.35F / Math.max(0.3F, var55)) && var58 > 0.3F && var59 - var13 > 180000000L) {
                           var13 = var59;
                           synchronized (beatTimes) {
                              beatTimes[beatIdx] = var59;
                              beatIdx = (beatIdx + 1) % 4;
                           }
                        }
                     }
                  }
               }

               var41 = false;
               break label429;
            } catch (Throwable var48) {
               var41 = false;
            } finally {
               if (var41) {
                  hasAudio = false;
                  if (var1 != null) {
                     try {
                        var1.stop();
                        var1.close();
                     } catch (Throwable var42) {
                     }
                  }

                  if (var2 != null) {
                     var2.close();
                  }
               }
            }

            hasAudio = false;
            if (var1 != null) {
               try {
                  var1.stop();
                  var1.close();
               } catch (Throwable var44) {
               }
            }

            if (var2 != null) {
               var2.close();
            }

            return;
         }

         hasAudio = false;
         if (var1 != null) {
            try {
               var1.stop();
               var1.close();
            } catch (Throwable var45) {
            }
         }

         if (var2 != null) {
            var2.close();
         }

         return;
      }

      hasAudio = false;
      if (var1 != null) {
         try {
            var1.stop();
            var1.close();
         } catch (Throwable var43) {
         }
      }

      if (var2 != null) {
         var2.close();
      }
   }

   private static TargetDataLine open(String var0) {
      AudioFormat[] var1 = new AudioFormat[]{new AudioFormat(44100.0F, 16, 2, true, false), new AudioFormat(44100.0F, 16, 1, true, false)};
      ArrayList<Info> var2 = new ArrayList<>();

      for (Info var6 : AudioSystem.getMixerInfo()) {
         Mixer var7 = AudioSystem.getMixer(var6);

         for (AudioFormat var11 : var1) {
            if (var7.isLineSupported(new javax.sound.sampled.DataLine.Info(TargetDataLine.class, var11))) {
               var2.add(var6);
               break;
            }
         }
      }

      Info var13 = null;
      String var14 = var0.toLowerCase(Locale.ROOT);
      if (!var14.isEmpty() && !var14.equals("auto")) {
         for (Info var19 : var2) {
            if (var19.getName().equalsIgnoreCase(var0)) {
               var13 = var19;
               break;
            }
         }

         if (var13 == null) {
            for (Info var20 : var2) {
               if (label(var20).toLowerCase(Locale.ROOT).contains(var14)) {
                  var13 = var20;
                  break;
               }
            }
         }

         if (var13 == null) {
         }
      }

      if (var13 == null) {
         label72:
         for (String var25 : LOOPBACK_HINTS) {
            for (Info var29 : var2) {
               if (label(var29).toLowerCase(Locale.ROOT).contains(var25)) {
                  var13 = var29;
                  break label72;
               }
            }
         }
      }

      for (AudioFormat var26 : var1) {
         try {
            javax.sound.sampled.DataLine.Info var28 = new javax.sound.sampled.DataLine.Info(TargetDataLine.class, var26);
            TargetDataLine var30 = var13 != null ? (TargetDataLine)AudioSystem.getMixer(var13).getLine(var28) : (TargetDataLine)AudioSystem.getLine(var28);
            var30.open(var26, 4096 * var26.getChannels());
            var30.start();
            deviceName = var13 != null ? label(var13) : "system default input";
            return var30;
         } catch (Throwable var12) {
         }
      }

      return null;
   }

   private static String label(Info var0) {
      return var0.getName() + " (" + var0.getDescription() + ")";
   }

   public static List<String> deviceNames() {
      ArrayList var0 = new ArrayList();
      if (PulseCapture.available()) {
         var0.add("Desktop Audio");
      }

      AudioFormat var1 = new AudioFormat(44100.0F, 16, 2, true, false);
      AudioFormat var2 = new AudioFormat(44100.0F, 16, 1, true, false);

      for (Info var6 : AudioSystem.getMixerInfo()) {
         try {
            Mixer var7 = AudioSystem.getMixer(var6);
            if ((
                  var7.isLineSupported(new javax.sound.sampled.DataLine.Info(TargetDataLine.class, var1))
                     || var7.isLineSupported(new javax.sound.sampled.DataLine.Info(TargetDataLine.class, var2))
               )
               && !var0.contains(var6.getName())) {
               var0.add(var6.getName());
            }
         } catch (Throwable var8) {
         }
      }

      return var0;
   }

   public static String listDevices() {
      ArrayList var0 = new ArrayList();
      AudioFormat var1 = new AudioFormat(44100.0F, 16, 2, true, false);

      for (Info var5 : AudioSystem.getMixerInfo()) {
         Mixer var6 = AudioSystem.getMixer(var5);
         if (var6.isLineSupported(new javax.sound.sampled.DataLine.Info(TargetDataLine.class, var1))
            || var6.isLineSupported(new javax.sound.sampled.DataLine.Info(TargetDataLine.class, new AudioFormat(44100.0F, 16, 1, true, false)))) {
            var0.add(var5.getName());
         }
      }

      return var0.toString();
   }

   private static void fft(float[] var0, float[] var1) {
      int var2 = var0.length;
      int var3 = 1;

      for (int var4 = 0; var3 < var2; var3++) {
         int var5;
         for (var5 = var2 >> 1; (var4 & var5) != 0; var5 >>= 1) {
            var4 ^= var5;
         }

         var4 ^= var5;
         if (var3 < var4) {
            float var6 = var0[var3];
            var0[var3] = var0[var4];
            var0[var4] = var6;
            var6 = var1[var3];
            var1[var3] = var1[var4];
            var1[var4] = var6;
         }
      }

      for (byte var16 = 2; var16 <= var2; var16 <<= 1) {
         double var17 = (-Math.PI * 2) / var16;
         float var19 = (float)Math.cos(var17);
         float var7 = (float)Math.sin(var17);

         for (byte var8 = 0; var8 < var2; var8 += var16) {
            float var9 = 1.0F;
            float var10 = 0.0F;

            for (int var11 = 0; var11 < var16 / 2; var11++) {
               int var12 = var8 + var11;
               int var13 = var12 + var16 / 2;
               float var14 = var0[var13] * var9 - var1[var13] * var10;
               float var15 = var0[var13] * var10 + var1[var13] * var9;
               var0[var13] = var0[var12] - var14;
               var1[var13] = var1[var12] - var15;
               var0[var12] += var14;
               var1[var12] += var15;
               float var10000 = var9 * var19 - var10 * var7;
               var10 = var9 * var7 + var10 * var19;
               var9 = var10000;
            }
         }
      }
   }
}
