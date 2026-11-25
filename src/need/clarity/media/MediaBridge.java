package need.clarity.media;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.lang.ProcessBuilder.Redirect;
import java.net.URI;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.channels.FileChannel;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import need.clarity.util.OpaqueControlFlow;

public final class MediaBridge {
   private static final MediaBridge$Snapshot EMPTY;
   private static volatile MediaBridge$Snapshot current;
   private static volatile boolean wanted;
   private static Thread worker;
   private static Process proc;
   private static Path cmdFile;
   private static long nextRestartAtMs;
   private static final String WIN_SCRIPT;
   private static final int MAX_ART_BYTES = 4 * 1024 * 1024;
   private static final int MAX_PROCESS_OUTPUT_BYTES = 8 * 1024 * 1024;

   private MediaBridge() {
   }

   public static MediaBridge$Snapshot get() {
      return current;
   }

   public static synchronized void ensureStarted() {
      wanted = true;
      if (worker == null || !worker.isAlive()) {
         if (System.currentTimeMillis() >= nextRestartAtMs) {
            nextRestartAtMs = System.currentTimeMillis() + 5000L;
            String var5 = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
            Runnable var6;
            if (var5.contains("win")) {
               var6 = MediaBridge::runWindows;
            } else if (var5.contains("mac")) {
               var6 = MediaBridge::runMac;
            } else {
               var6 = MediaBridge::runLinux;
            }

            String var4 = "Clarity-MediaBridge";
            Thread var25 = new Thread(var6, var4);
            worker = var25;
            worker.setDaemon(true);
            worker.start();
         }
      }
   }

   public static synchronized void stop() {
      wanted = false;
      Process var1 = proc;
      if (var1 != null) {
         var1.destroyForcibly();
      }

      proc = null;
      Thread var2 = worker;
      if (var2 != null) {
         var2.interrupt();
      }

      worker = null;
      current = EMPTY;
   }

   public static void next() {
      command("next");
   }

   public static void previous() {
      command("prev");
   }

   public static void playPause() {
      command("toggle");
   }

   private static void command(String var0) {
      Runnable var14 = () -> {
         String osName = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
         int var83 = 2143097720;
         var83 = 1656911709;

         label834: {
            label774: {
               label773: {
                  label772: {
                     label771: {
                        label770: {
                           label769: {
                              label768: {
                                 label767: {
                                    label766: {
                                       label765: {
                                          label764: {
                                             label763: {
                                                label762: {
                                                   label761: {
                                                      label760: {
                                                         label759: {
                                                            label758: {
                                                               label757: {
                                                                  label756: {
                                                                     label755: {
                                                                        label754: {
                                                                           label753: {
                                                                              label752: {
                                                                                 label751: {
                                                                                    label750: {
                                                                                       label749: {
                                                                                          label782: {
                                                                                             label747: {
                                                                                                try {
                                                                                                   if (!osName.contains("win")) {
                                                                                                      break label747;
                                                                                                   }

                                                                                                   var83 = 791911879;
                                                                                                   Path var78 = cmdFile;
                                                                                                   if (var78 != null) {
                                                                                                      var83 = 1450553949;
                                                                                                      Files.writeString(var78, var0, StandardCharsets.UTF_8);
                                                                                                      var83 = 1062990979;
                                                                                                      break label749;
                                                                                                   }
                                                                                                } catch (Throwable var102) {
                                                                                                   switch (OpaqueControlFlow.transformStateKey(var83)) {
                                                                                                      case -1957457288:
                                                                                                         break label768;
                                                                                                      case -1715388192:
                                                                                                         break label767;
                                                                                                      case -1695275222:
                                                                                                         break label753;
                                                                                                      case -1627792015:
                                                                                                         break label769;
                                                                                                      case -1308586334:
                                                                                                         break label751;
                                                                                                      case -1305182008:
                                                                                                         break label758;
                                                                                                      case -1280470294:
                                                                                                         break label756;
                                                                                                      case -1203384248:
                                                                                                         break label782;
                                                                                                      case -1159986040:
                                                                                                         break label763;
                                                                                                      case -923287221:
                                                                                                         break label770;
                                                                                                      case -599475600:
                                                                                                         break label755;
                                                                                                      case -141857541:
                                                                                                         break label766;
                                                                                                      case -128317205:
                                                                                                         break label762;
                                                                                                      case -86006759:
                                                                                                         break label760;
                                                                                                      case 101927096:
                                                                                                         break label754;
                                                                                                      case 126450185:
                                                                                                         break label772;
                                                                                                      case 370391787:
                                                                                                         break label765;
                                                                                                      case 390015001:
                                                                                                         break label752;
                                                                                                      case 876536930:
                                                                                                         break label771;
                                                                                                      case 932502241:
                                                                                                         break label750;
                                                                                                      case 1860941745:
                                                                                                         break label757;
                                                                                                      case 1865083337:
                                                                                                         break label764;
                                                                                                      case 2016876771:
                                                                                                         break label773;
                                                                                                      case 2040327737:
                                                                                                         break label759;
                                                                                                      case 2111385106:
                                                                                                         break label761;
                                                                                                      default:
                                                                                                         throw new IllegalStateException("Error in hash");
                                                                                                   }
                                                                                                }

                                                                                                var83 = 1062990979;
                                                                                                break label749;
                                                                                             }

                                                                                             var83 = 1447039444;

                                                                                             byte var9x;
                                                                                             label784: {
                                                                                                label734: {
                                                                                                   label785: {
                                                                                                      String var8;
                                                                                                      label786: {
                                                                                                         try {
                                                                                                            if (!osName.contains("mac")) {
                                                                                                               break label734;
                                                                                                            }

                                                                                                            var83 = 1183308940;
                                                                                                            var8 = var0;
                                                                                                            var9x = -1;
                                                                                                            int var85 = var0.hashCode() ^ 1183308940;
                                                                                                            switch (OpaqueControlFlow.transformSwitchKey(var85)) {
                                                                                                               case 150700833:
                                                                                                                  break;
                                                                                                               case 150806818:
                                                                                                                  break label786;
                                                                                                               default:
                                                                                                                  break label785;
                                                                                                            }
                                                                                                         } catch (Throwable var101) {
                                                                                                            switch (OpaqueControlFlow.transformStateKey(var83)) {
                                                                                                               case -1957457288:
                                                                                                                  break label768;
                                                                                                               case -1715388192:
                                                                                                                  break label767;
                                                                                                               case -1695275222:
                                                                                                                  break label753;
                                                                                                               case -1627792015:
                                                                                                                  break label769;
                                                                                                               case -1308586334:
                                                                                                                  break label751;
                                                                                                               case -1305182008:
                                                                                                                  break label758;
                                                                                                               case -1280470294:
                                                                                                                  break label756;
                                                                                                               case -1203384248:
                                                                                                                  break label782;
                                                                                                               case -1159986040:
                                                                                                                  break label763;
                                                                                                               case -923287221:
                                                                                                                  break label770;
                                                                                                               case -599475600:
                                                                                                                  break label755;
                                                                                                               case -141857541:
                                                                                                                  break label766;
                                                                                                               case -128317205:
                                                                                                                  break label762;
                                                                                                               case -86006759:
                                                                                                                  break label760;
                                                                                                               case 101927096:
                                                                                                                  break label754;
                                                                                                               case 126450185:
                                                                                                                  break label772;
                                                                                                               case 370391787:
                                                                                                                  break label765;
                                                                                                               case 390015001:
                                                                                                                  break label752;
                                                                                                               case 876536930:
                                                                                                                  break label771;
                                                                                                               case 932502241:
                                                                                                                  break label750;
                                                                                                               case 1860941745:
                                                                                                                  break label757;
                                                                                                               case 1865083337:
                                                                                                                  break label764;
                                                                                                               case 2016876771:
                                                                                                                  break label773;
                                                                                                               case 2040327737:
                                                                                                                  break label759;
                                                                                                               case 2111385106:
                                                                                                                  break label761;
                                                                                                               default:
                                                                                                                  throw new IllegalStateException(
                                                                                                                     "Error in hash"
                                                                                                                  );
                                                                                                            }
                                                                                                         }

                                                                                                         var83 = 461936462;

                                                                                                         try {
                                                                                                            if (var8.equals("prev")) {
                                                                                                               var83 = 373723161;
                                                                                                               var9x = 1;
                                                                                                               var83 = 653433692;
                                                                                                               break label784;
                                                                                                            }
                                                                                                         } catch (Throwable var100) {
                                                                                                            switch (OpaqueControlFlow.transformStateKey(var83)) {
                                                                                                               case -1957457288:
                                                                                                                  break label768;
                                                                                                               case -1715388192:
                                                                                                                  break label767;
                                                                                                               case -1695275222:
                                                                                                                  break label753;
                                                                                                               case -1627792015:
                                                                                                                  break label769;
                                                                                                               case -1308586334:
                                                                                                                  break label751;
                                                                                                               case -1305182008:
                                                                                                                  break label758;
                                                                                                               case -1280470294:
                                                                                                                  break label756;
                                                                                                               case -1203384248:
                                                                                                                  break label782;
                                                                                                               case -1159986040:
                                                                                                                  break label763;
                                                                                                               case -923287221:
                                                                                                                  break label770;
                                                                                                               case -599475600:
                                                                                                                  break label755;
                                                                                                               case -141857541:
                                                                                                                  break label766;
                                                                                                               case -128317205:
                                                                                                                  break label762;
                                                                                                               case -86006759:
                                                                                                                  break label760;
                                                                                                               case 101927096:
                                                                                                                  break label754;
                                                                                                               case 126450185:
                                                                                                                  break label772;
                                                                                                               case 370391787:
                                                                                                                  break label765;
                                                                                                               case 390015001:
                                                                                                                  break label752;
                                                                                                               case 876536930:
                                                                                                                  break label771;
                                                                                                               case 932502241:
                                                                                                                  break label750;
                                                                                                               case 1860941745:
                                                                                                                  break label757;
                                                                                                               case 1865083337:
                                                                                                                  break label764;
                                                                                                               case 2016876771:
                                                                                                                  break label773;
                                                                                                               case 2040327737:
                                                                                                                  break label759;
                                                                                                               case 2111385106:
                                                                                                                  break label761;
                                                                                                               default:
                                                                                                                  throw new IllegalStateException(
                                                                                                                     "Error in hash"
                                                                                                                  );
                                                                                                            }
                                                                                                         }

                                                                                                         var83 = 653433692;
                                                                                                         break label784;
                                                                                                      }

                                                                                                      var83 = 391872657;

                                                                                                      label710: {
                                                                                                         try {
                                                                                                            if (!var8.equals("next")) {
                                                                                                               break label710;
                                                                                                            }

                                                                                                            var83 = 552677185;
                                                                                                            var9x = 0;
                                                                                                         } catch (Throwable var99) {
                                                                                                            switch (OpaqueControlFlow.transformStateKey(var83)) {
                                                                                                               case -1957457288:
                                                                                                                  break label768;
                                                                                                               case -1715388192:
                                                                                                                  break label767;
                                                                                                               case -1695275222:
                                                                                                                  break label753;
                                                                                                               case -1627792015:
                                                                                                                  break label769;
                                                                                                               case -1308586334:
                                                                                                                  break label751;
                                                                                                               case -1305182008:
                                                                                                                  break label758;
                                                                                                               case -1280470294:
                                                                                                                  break label756;
                                                                                                               case -1203384248:
                                                                                                                  break label782;
                                                                                                               case -1159986040:
                                                                                                                  break label763;
                                                                                                               case -923287221:
                                                                                                                  break label770;
                                                                                                               case -599475600:
                                                                                                                  break label755;
                                                                                                               case -141857541:
                                                                                                                  break label766;
                                                                                                               case -128317205:
                                                                                                                  break label762;
                                                                                                               case -86006759:
                                                                                                                  break label760;
                                                                                                               case 101927096:
                                                                                                                  break label754;
                                                                                                               case 126450185:
                                                                                                                  break label772;
                                                                                                               case 370391787:
                                                                                                                  break label765;
                                                                                                               case 390015001:
                                                                                                                  break label752;
                                                                                                               case 876536930:
                                                                                                                  break label771;
                                                                                                               case 932502241:
                                                                                                                  break label750;
                                                                                                               case 1860941745:
                                                                                                                  break label757;
                                                                                                               case 1865083337:
                                                                                                                  break label764;
                                                                                                               case 2016876771:
                                                                                                                  break label773;
                                                                                                               case 2040327737:
                                                                                                                  break label759;
                                                                                                               case 2111385106:
                                                                                                                  break label761;
                                                                                                               default:
                                                                                                                  throw new IllegalStateException(
                                                                                                                     "Error in hash"
                                                                                                                  );
                                                                                                            }
                                                                                                         }

                                                                                                         var83 = 1713746456;
                                                                                                         var83 = 444676558;
                                                                                                         var83 = 653433692;
                                                                                                         break label784;
                                                                                                      }

                                                                                                      var83 = 653433692;
                                                                                                      break label784;
                                                                                                   }

                                                                                                   var83 = 653433692;
                                                                                                   break label784;
                                                                                                }

                                                                                                var83 = 1398703333;

                                                                                                byte var80;
                                                                                                label701: {
                                                                                                   label787: {
                                                                                                      String var79;
                                                                                                      label788: {
                                                                                                         try {
                                                                                                            var79 = var0;
                                                                                                            var80 = -1;
                                                                                                            int var129 = var0.hashCode() ^ 1398703333;
                                                                                                            switch (OpaqueControlFlow.transformSwitchKey(var129)) {
                                                                                                               case 27129940:
                                                                                                                  break;
                                                                                                               case 27465767:
                                                                                                                  break label788;
                                                                                                               default:
                                                                                                                  break label787;
                                                                                                            }
                                                                                                         } catch (Throwable var98) {
                                                                                                            switch (OpaqueControlFlow.transformStateKey(var83)) {
                                                                                                               case -1957457288:
                                                                                                                  break label768;
                                                                                                               case -1715388192:
                                                                                                                  break label767;
                                                                                                               case -1695275222:
                                                                                                                  break label753;
                                                                                                               case -1627792015:
                                                                                                                  break label769;
                                                                                                               case -1308586334:
                                                                                                                  break label751;
                                                                                                               case -1305182008:
                                                                                                                  break label758;
                                                                                                               case -1280470294:
                                                                                                                  break label756;
                                                                                                               case -1203384248:
                                                                                                                  break label782;
                                                                                                               case -1159986040:
                                                                                                                  break label763;
                                                                                                               case -923287221:
                                                                                                                  break label770;
                                                                                                               case -599475600:
                                                                                                                  break label755;
                                                                                                               case -141857541:
                                                                                                                  break label766;
                                                                                                               case -128317205:
                                                                                                                  break label762;
                                                                                                               case -86006759:
                                                                                                                  break label760;
                                                                                                               case 101927096:
                                                                                                                  break label754;
                                                                                                               case 126450185:
                                                                                                                  break label772;
                                                                                                               case 370391787:
                                                                                                                  break label765;
                                                                                                               case 390015001:
                                                                                                                  break label752;
                                                                                                               case 876536930:
                                                                                                                  break label771;
                                                                                                               case 932502241:
                                                                                                                  break label750;
                                                                                                               case 1860941745:
                                                                                                                  break label757;
                                                                                                               case 1865083337:
                                                                                                                  break label764;
                                                                                                               case 2016876771:
                                                                                                                  break label773;
                                                                                                               case 2040327737:
                                                                                                                  break label759;
                                                                                                               case 2111385106:
                                                                                                                  break label761;
                                                                                                               default:
                                                                                                                  throw new IllegalStateException(
                                                                                                                     "Error in hash"
                                                                                                                  );
                                                                                                            }
                                                                                                         }

                                                                                                         var83 = 1337664962;

                                                                                                         try {
                                                                                                            if (var79.equals("prev")) {
                                                                                                               var83 = 2032072745;
                                                                                                               var80 = 1;
                                                                                                               var83 = 1862722332;
                                                                                                               break label701;
                                                                                                            }
                                                                                                         } catch (Throwable var97) {
                                                                                                            switch (OpaqueControlFlow.transformStateKey(var83)) {
                                                                                                               case -1957457288:
                                                                                                                  break label768;
                                                                                                               case -1715388192:
                                                                                                                  break label767;
                                                                                                               case -1695275222:
                                                                                                                  break label753;
                                                                                                               case -1627792015:
                                                                                                                  break label769;
                                                                                                               case -1308586334:
                                                                                                                  break label751;
                                                                                                               case -1305182008:
                                                                                                                  break label758;
                                                                                                               case -1280470294:
                                                                                                                  break label756;
                                                                                                               case -1203384248:
                                                                                                                  break label782;
                                                                                                               case -1159986040:
                                                                                                                  break label763;
                                                                                                               case -923287221:
                                                                                                                  break label770;
                                                                                                               case -599475600:
                                                                                                                  break label755;
                                                                                                               case -141857541:
                                                                                                                  break label766;
                                                                                                               case -128317205:
                                                                                                                  break label762;
                                                                                                               case -86006759:
                                                                                                                  break label760;
                                                                                                               case 101927096:
                                                                                                                  break label754;
                                                                                                               case 126450185:
                                                                                                                  break label772;
                                                                                                               case 370391787:
                                                                                                                  break label765;
                                                                                                               case 390015001:
                                                                                                                  break label752;
                                                                                                               case 876536930:
                                                                                                                  break label771;
                                                                                                               case 932502241:
                                                                                                                  break label750;
                                                                                                               case 1860941745:
                                                                                                                  break label757;
                                                                                                               case 1865083337:
                                                                                                                  break label764;
                                                                                                               case 2016876771:
                                                                                                                  break label773;
                                                                                                               case 2040327737:
                                                                                                                  break label759;
                                                                                                               case 2111385106:
                                                                                                                  break label761;
                                                                                                               default:
                                                                                                                  throw new IllegalStateException(
                                                                                                                     "Error in hash"
                                                                                                                  );
                                                                                                            }
                                                                                                         }

                                                                                                         var83 = 1862722332;
                                                                                                         break label701;
                                                                                                      }

                                                                                                      var83 = 292188751;

                                                                                                      label680: {
                                                                                                         try {
                                                                                                            if (!var79.equals("next")) {
                                                                                                               break label680;
                                                                                                            }

                                                                                                            var83 = 585622787;
                                                                                                            var80 = 0;
                                                                                                         } catch (Throwable var96) {
                                                                                                            switch (OpaqueControlFlow.transformStateKey(var83)) {
                                                                                                               case -1957457288:
                                                                                                                  break label768;
                                                                                                               case -1715388192:
                                                                                                                  break label767;
                                                                                                               case -1695275222:
                                                                                                                  break label753;
                                                                                                               case -1627792015:
                                                                                                                  break label769;
                                                                                                               case -1308586334:
                                                                                                                  break label751;
                                                                                                               case -1305182008:
                                                                                                                  break label758;
                                                                                                               case -1280470294:
                                                                                                                  break label756;
                                                                                                               case -1203384248:
                                                                                                                  break label782;
                                                                                                               case -1159986040:
                                                                                                                  break label763;
                                                                                                               case -923287221:
                                                                                                                  break label770;
                                                                                                               case -599475600:
                                                                                                                  break label755;
                                                                                                               case -141857541:
                                                                                                                  break label766;
                                                                                                               case -128317205:
                                                                                                                  break label762;
                                                                                                               case -86006759:
                                                                                                                  break label760;
                                                                                                               case 101927096:
                                                                                                                  break label754;
                                                                                                               case 126450185:
                                                                                                                  break label772;
                                                                                                               case 370391787:
                                                                                                                  break label765;
                                                                                                               case 390015001:
                                                                                                                  break label752;
                                                                                                               case 876536930:
                                                                                                                  break label771;
                                                                                                               case 932502241:
                                                                                                                  break label750;
                                                                                                               case 1860941745:
                                                                                                                  break label757;
                                                                                                               case 1865083337:
                                                                                                                  break label764;
                                                                                                               case 2016876771:
                                                                                                                  break label773;
                                                                                                               case 2040327737:
                                                                                                                  break label759;
                                                                                                               case 2111385106:
                                                                                                                  break label761;
                                                                                                               default:
                                                                                                                  throw new IllegalStateException(
                                                                                                                     "Error in hash"
                                                                                                                  );
                                                                                                            }
                                                                                                         }

                                                                                                         var83 = 735855442;
                                                                                                         var83 = 1507508088;
                                                                                                         var83 = 1862722332;
                                                                                                         break label701;
                                                                                                      }

                                                                                                      var83 = 1862722332;
                                                                                                      break label701;
                                                                                                   }

                                                                                                   var83 = 1862722332;
                                                                                                }

                                                                                                String var49;
                                                                                                label789: {
                                                                                                   label790: {
                                                                                                      label791: {
                                                                                                         try {
                                                                                                            int var130 = var80 ^ 1862722332;
                                                                                                            switch (OpaqueControlFlow.transformSwitchKey(var130)) {
                                                                                                               case 119355136:
                                                                                                                  break label791;
                                                                                                               case 119355150:
                                                                                                                  break label790;
                                                                                                            }
                                                                                                         } catch (Throwable var95) {
                                                                                                            switch (OpaqueControlFlow.transformStateKey(var83)) {
                                                                                                               case -1957457288:
                                                                                                                  break label768;
                                                                                                               case -1715388192:
                                                                                                                  break label767;
                                                                                                               case -1695275222:
                                                                                                                  break label753;
                                                                                                               case -1627792015:
                                                                                                                  break label769;
                                                                                                               case -1308586334:
                                                                                                                  break label751;
                                                                                                               case -1305182008:
                                                                                                                  break label758;
                                                                                                               case -1280470294:
                                                                                                                  break label756;
                                                                                                               case -1203384248:
                                                                                                                  break label782;
                                                                                                               case -1159986040:
                                                                                                                  break label763;
                                                                                                               case -923287221:
                                                                                                                  break label770;
                                                                                                               case -599475600:
                                                                                                                  break label755;
                                                                                                               case -141857541:
                                                                                                                  break label766;
                                                                                                               case -128317205:
                                                                                                                  break label762;
                                                                                                               case -86006759:
                                                                                                                  break label760;
                                                                                                               case 101927096:
                                                                                                                  break label754;
                                                                                                               case 126450185:
                                                                                                                  break label772;
                                                                                                               case 370391787:
                                                                                                                  break label765;
                                                                                                               case 390015001:
                                                                                                                  break label752;
                                                                                                               case 876536930:
                                                                                                                  break label771;
                                                                                                               case 932502241:
                                                                                                                  break label750;
                                                                                                               case 1860941745:
                                                                                                                  break label757;
                                                                                                               case 1865083337:
                                                                                                                  break label764;
                                                                                                               case 2016876771:
                                                                                                                  break label773;
                                                                                                               case 2040327737:
                                                                                                                  break label759;
                                                                                                               case 2111385106:
                                                                                                                  break label761;
                                                                                                               default:
                                                                                                                  throw new IllegalStateException(
                                                                                                                     "Error in hash"
                                                                                                                  );
                                                                                                            }
                                                                                                         }

                                                                                                         var83 = 322447388;

                                                                                                         try {
                                                                                                            var49 = "play-pause";
                                                                                                            var83 = 386447881;
                                                                                                            break label789;
                                                                                                         } catch (Throwable var94) {
                                                                                                            switch (OpaqueControlFlow.transformStateKey(var83)) {
                                                                                                               case -1957457288:
                                                                                                                  break label768;
                                                                                                               case -1715388192:
                                                                                                                  break label767;
                                                                                                               case -1695275222:
                                                                                                                  break label753;
                                                                                                               case -1627792015:
                                                                                                                  break label769;
                                                                                                               case -1308586334:
                                                                                                                  break label751;
                                                                                                               case -1305182008:
                                                                                                                  break label758;
                                                                                                               case -1280470294:
                                                                                                                  break label756;
                                                                                                               case -1203384248:
                                                                                                                  break label782;
                                                                                                               case -1159986040:
                                                                                                                  break label763;
                                                                                                               case -923287221:
                                                                                                                  break label770;
                                                                                                               case -599475600:
                                                                                                                  break label755;
                                                                                                               case -141857541:
                                                                                                                  break label766;
                                                                                                               case -128317205:
                                                                                                                  break label762;
                                                                                                               case -86006759:
                                                                                                                  break label760;
                                                                                                               case 101927096:
                                                                                                                  break label754;
                                                                                                               case 126450185:
                                                                                                                  break label772;
                                                                                                               case 370391787:
                                                                                                                  break label765;
                                                                                                               case 390015001:
                                                                                                                  break label752;
                                                                                                               case 876536930:
                                                                                                                  break label771;
                                                                                                               case 932502241:
                                                                                                                  break label750;
                                                                                                               case 1860941745:
                                                                                                                  break label757;
                                                                                                               case 1865083337:
                                                                                                                  break label764;
                                                                                                               case 2016876771:
                                                                                                                  break label773;
                                                                                                               case 2040327737:
                                                                                                                  break label759;
                                                                                                               case 2111385106:
                                                                                                                  break label761;
                                                                                                               default:
                                                                                                                  throw new IllegalStateException(
                                                                                                                     "Error in hash"
                                                                                                                  );
                                                                                                            }
                                                                                                         }
                                                                                                      }

                                                                                                      var83 = 870267822;

                                                                                                      try {
                                                                                                         var49 = "next";
                                                                                                      } catch (Throwable var93) {
                                                                                                         switch (OpaqueControlFlow.transformStateKey(var83)) {
                                                                                                            case -1957457288:
                                                                                                               break label768;
                                                                                                            case -1715388192:
                                                                                                               break label767;
                                                                                                            case -1695275222:
                                                                                                               break label753;
                                                                                                            case -1627792015:
                                                                                                               break label769;
                                                                                                            case -1308586334:
                                                                                                               break label751;
                                                                                                            case -1305182008:
                                                                                                               break label758;
                                                                                                            case -1280470294:
                                                                                                               break label756;
                                                                                                            case -1203384248:
                                                                                                               break label782;
                                                                                                            case -1159986040:
                                                                                                               break label763;
                                                                                                            case -923287221:
                                                                                                               break label770;
                                                                                                            case -599475600:
                                                                                                               break label755;
                                                                                                            case -141857541:
                                                                                                               break label766;
                                                                                                            case -128317205:
                                                                                                               break label762;
                                                                                                            case -86006759:
                                                                                                               break label760;
                                                                                                            case 101927096:
                                                                                                               break label754;
                                                                                                            case 126450185:
                                                                                                               break label772;
                                                                                                            case 370391787:
                                                                                                               break label765;
                                                                                                            case 390015001:
                                                                                                               break label752;
                                                                                                            case 876536930:
                                                                                                               break label771;
                                                                                                            case 932502241:
                                                                                                               break label750;
                                                                                                            case 1860941745:
                                                                                                               break label757;
                                                                                                            case 1865083337:
                                                                                                               break label764;
                                                                                                            case 2016876771:
                                                                                                               break label773;
                                                                                                            case 2040327737:
                                                                                                               break label759;
                                                                                                            case 2111385106:
                                                                                                               break label761;
                                                                                                            default:
                                                                                                               throw new IllegalStateException("Error in hash");
                                                                                                         }
                                                                                                      }

                                                                                                      var83 = 2073792122;
                                                                                                      var83 = 1953344142;
                                                                                                      var83 = 386447881;
                                                                                                      break label789;
                                                                                                   }

                                                                                                   var83 = 770006329;

                                                                                                   try {
                                                                                                      var49 = "previous";
                                                                                                   } catch (Throwable var92) {
                                                                                                      switch (OpaqueControlFlow.transformStateKey(var83)) {
                                                                                                         case -1957457288:
                                                                                                            break label768;
                                                                                                         case -1715388192:
                                                                                                            break label767;
                                                                                                         case -1695275222:
                                                                                                            break label753;
                                                                                                         case -1627792015:
                                                                                                            break label769;
                                                                                                         case -1308586334:
                                                                                                            break label751;
                                                                                                         case -1305182008:
                                                                                                            break label758;
                                                                                                         case -1280470294:
                                                                                                            break label756;
                                                                                                         case -1203384248:
                                                                                                            break label782;
                                                                                                         case -1159986040:
                                                                                                            break label763;
                                                                                                         case -923287221:
                                                                                                            break label770;
                                                                                                         case -599475600:
                                                                                                            break label755;
                                                                                                         case -141857541:
                                                                                                            break label766;
                                                                                                         case -128317205:
                                                                                                            break label762;
                                                                                                         case -86006759:
                                                                                                            break label760;
                                                                                                         case 101927096:
                                                                                                            break label754;
                                                                                                         case 126450185:
                                                                                                            break label772;
                                                                                                         case 370391787:
                                                                                                            break label765;
                                                                                                         case 390015001:
                                                                                                            break label752;
                                                                                                         case 876536930:
                                                                                                            break label771;
                                                                                                         case 932502241:
                                                                                                            break label750;
                                                                                                         case 1860941745:
                                                                                                            break label757;
                                                                                                         case 1865083337:
                                                                                                            break label764;
                                                                                                         case 2016876771:
                                                                                                            break label773;
                                                                                                         case 2040327737:
                                                                                                            break label759;
                                                                                                         case 2111385106:
                                                                                                            break label761;
                                                                                                         default:
                                                                                                            throw new IllegalStateException("Error in hash");
                                                                                                      }
                                                                                                   }

                                                                                                   var83 = 1543668370;
                                                                                                   var83 = 999323901;
                                                                                                   var83 = 386447881;
                                                                                                }

                                                                                                try {
                                                                                                   String[] var64 = new String[2];
                                                                                                   String var74 = "playerctl";
                                                                                                   var64[0] = var74;
                                                                                                   var64[1] = var49;
                                                                                                   runControlCommand(var64);
                                                                                                   var83 = 75977111;
                                                                                                   break label834;
                                                                                                } catch (Throwable var91) {
                                                                                                   switch (OpaqueControlFlow.transformStateKey(var83)) {
                                                                                                      case -1957457288:
                                                                                                         break label768;
                                                                                                      case -1715388192:
                                                                                                         break label767;
                                                                                                      case -1695275222:
                                                                                                         break label753;
                                                                                                      case -1627792015:
                                                                                                         break label769;
                                                                                                      case -1308586334:
                                                                                                         break label751;
                                                                                                      case -1305182008:
                                                                                                         break label758;
                                                                                                      case -1280470294:
                                                                                                         break label756;
                                                                                                      case -1203384248:
                                                                                                         break label782;
                                                                                                      case -1159986040:
                                                                                                         break label763;
                                                                                                      case -923287221:
                                                                                                         break label770;
                                                                                                      case -599475600:
                                                                                                         break label755;
                                                                                                      case -141857541:
                                                                                                         break label766;
                                                                                                      case -128317205:
                                                                                                         break label762;
                                                                                                      case -86006759:
                                                                                                         break label760;
                                                                                                      case 101927096:
                                                                                                         break label754;
                                                                                                      case 126450185:
                                                                                                         break label772;
                                                                                                      case 370391787:
                                                                                                         break label765;
                                                                                                      case 390015001:
                                                                                                         break label752;
                                                                                                      case 876536930:
                                                                                                         break label771;
                                                                                                      case 932502241:
                                                                                                         break label750;
                                                                                                      case 1860941745:
                                                                                                         break label757;
                                                                                                      case 1865083337:
                                                                                                         break label764;
                                                                                                      case 2016876771:
                                                                                                         break label773;
                                                                                                      case 2040327737:
                                                                                                         break label759;
                                                                                                      case 2111385106:
                                                                                                         break label761;
                                                                                                      default:
                                                                                                         throw new IllegalStateException("Error in hash");
                                                                                                   }
                                                                                                }
                                                                                             }

                                                                                             String var26;
                                                                                             label792: {
                                                                                                label793: {
                                                                                                   label794: {
                                                                                                      try {
                                                                                                         int var128 = var9x ^ 653433692;
                                                                                                         switch (OpaqueControlFlow.transformSwitchKey(var128)) {
                                                                                                            case 192293872:
                                                                                                               break label793;
                                                                                                            case 192293878:
                                                                                                               break label794;
                                                                                                         }
                                                                                                      } catch (Throwable var90) {
                                                                                                         switch (OpaqueControlFlow.transformStateKey(var83)) {
                                                                                                            case -1957457288:
                                                                                                               break label768;
                                                                                                            case -1715388192:
                                                                                                               break label767;
                                                                                                            case -1695275222:
                                                                                                               break label753;
                                                                                                            case -1627792015:
                                                                                                               break label769;
                                                                                                            case -1308586334:
                                                                                                               break label751;
                                                                                                            case -1305182008:
                                                                                                               break label758;
                                                                                                            case -1280470294:
                                                                                                               break label756;
                                                                                                            case -1203384248:
                                                                                                               break label782;
                                                                                                            case -1159986040:
                                                                                                               break label763;
                                                                                                            case -923287221:
                                                                                                               break label770;
                                                                                                            case -599475600:
                                                                                                               break label755;
                                                                                                            case -141857541:
                                                                                                               break label766;
                                                                                                            case -128317205:
                                                                                                               break label762;
                                                                                                            case -86006759:
                                                                                                               break label760;
                                                                                                            case 101927096:
                                                                                                               break label754;
                                                                                                            case 126450185:
                                                                                                               break label772;
                                                                                                            case 370391787:
                                                                                                               break label765;
                                                                                                            case 390015001:
                                                                                                               break label752;
                                                                                                            case 876536930:
                                                                                                               break label771;
                                                                                                            case 932502241:
                                                                                                               break label750;
                                                                                                            case 1860941745:
                                                                                                               break label757;
                                                                                                            case 1865083337:
                                                                                                               break label764;
                                                                                                            case 2016876771:
                                                                                                               break label773;
                                                                                                            case 2040327737:
                                                                                                               break label759;
                                                                                                            case 2111385106:
                                                                                                               break label761;
                                                                                                            default:
                                                                                                               throw new IllegalStateException("Error in hash");
                                                                                                         }
                                                                                                      }

                                                                                                      var83 = 2129751455;

                                                                                                      try {
                                                                                                         var26 = "togglePlayPause";
                                                                                                         var83 = 2131443997;
                                                                                                         break label792;
                                                                                                      } catch (Throwable var89) {
                                                                                                         switch (OpaqueControlFlow.transformStateKey(var83)) {
                                                                                                            case -1957457288:
                                                                                                               break label768;
                                                                                                            case -1715388192:
                                                                                                               break label767;
                                                                                                            case -1695275222:
                                                                                                               break label753;
                                                                                                            case -1627792015:
                                                                                                               break label769;
                                                                                                            case -1308586334:
                                                                                                               break label751;
                                                                                                            case -1305182008:
                                                                                                               break label758;
                                                                                                            case -1280470294:
                                                                                                               break label756;
                                                                                                            case -1203384248:
                                                                                                               break label782;
                                                                                                            case -1159986040:
                                                                                                               break label763;
                                                                                                            case -923287221:
                                                                                                               break label770;
                                                                                                            case -599475600:
                                                                                                               break label755;
                                                                                                            case -141857541:
                                                                                                               break label766;
                                                                                                            case -128317205:
                                                                                                               break label762;
                                                                                                            case -86006759:
                                                                                                               break label760;
                                                                                                            case 101927096:
                                                                                                               break label754;
                                                                                                            case 126450185:
                                                                                                               break label772;
                                                                                                            case 370391787:
                                                                                                               break label765;
                                                                                                            case 390015001:
                                                                                                               break label752;
                                                                                                            case 876536930:
                                                                                                               break label771;
                                                                                                            case 932502241:
                                                                                                               break label750;
                                                                                                            case 1860941745:
                                                                                                               break label757;
                                                                                                            case 1865083337:
                                                                                                               break label764;
                                                                                                            case 2016876771:
                                                                                                               break label773;
                                                                                                            case 2040327737:
                                                                                                               break label759;
                                                                                                            case 2111385106:
                                                                                                               break label761;
                                                                                                            default:
                                                                                                               throw new IllegalStateException("Error in hash");
                                                                                                         }
                                                                                                      }
                                                                                                   }

                                                                                                   var83 = 769488630;

                                                                                                   try {
                                                                                                      var26 = "previous";
                                                                                                   } catch (Throwable var88) {
                                                                                                      switch (OpaqueControlFlow.transformStateKey(var83)) {
                                                                                                         case -1957457288:
                                                                                                            break label768;
                                                                                                         case -1715388192:
                                                                                                            break label767;
                                                                                                         case -1695275222:
                                                                                                            break label753;
                                                                                                         case -1627792015:
                                                                                                            break label769;
                                                                                                         case -1308586334:
                                                                                                            break label751;
                                                                                                         case -1305182008:
                                                                                                            break label758;
                                                                                                         case -1280470294:
                                                                                                            break label756;
                                                                                                         case -1203384248:
                                                                                                            break label782;
                                                                                                         case -1159986040:
                                                                                                            break label763;
                                                                                                         case -923287221:
                                                                                                            break label770;
                                                                                                         case -599475600:
                                                                                                            break label755;
                                                                                                         case -141857541:
                                                                                                            break label766;
                                                                                                         case -128317205:
                                                                                                            break label762;
                                                                                                         case -86006759:
                                                                                                            break label760;
                                                                                                         case 101927096:
                                                                                                            break label754;
                                                                                                         case 126450185:
                                                                                                            break label772;
                                                                                                         case 370391787:
                                                                                                            break label765;
                                                                                                         case 390015001:
                                                                                                            break label752;
                                                                                                         case 876536930:
                                                                                                            break label771;
                                                                                                         case 932502241:
                                                                                                            break label750;
                                                                                                         case 1860941745:
                                                                                                            break label757;
                                                                                                         case 1865083337:
                                                                                                            break label764;
                                                                                                         case 2016876771:
                                                                                                            break label773;
                                                                                                         case 2040327737:
                                                                                                            break label759;
                                                                                                         case 2111385106:
                                                                                                            break label761;
                                                                                                         default:
                                                                                                            throw new IllegalStateException("Error in hash");
                                                                                                      }
                                                                                                   }

                                                                                                   var83 = 364950840;
                                                                                                   var83 = 1725308101;
                                                                                                   var83 = 2131443997;
                                                                                                   break label792;
                                                                                                }

                                                                                                var83 = 12740887;

                                                                                                try {
                                                                                                   var26 = "next";
                                                                                                } catch (Throwable var87) {
                                                                                                   switch (OpaqueControlFlow.transformStateKey(var83)) {
                                                                                                      case -1957457288:
                                                                                                         break label768;
                                                                                                      case -1715388192:
                                                                                                         break label767;
                                                                                                      case -1695275222:
                                                                                                         break label753;
                                                                                                      case -1627792015:
                                                                                                         break label769;
                                                                                                      case -1308586334:
                                                                                                         break label751;
                                                                                                      case -1305182008:
                                                                                                         break label758;
                                                                                                      case -1280470294:
                                                                                                         break label756;
                                                                                                      case -1203384248:
                                                                                                         break label782;
                                                                                                      case -1159986040:
                                                                                                         break label763;
                                                                                                      case -923287221:
                                                                                                         break label770;
                                                                                                      case -599475600:
                                                                                                         break label755;
                                                                                                      case -141857541:
                                                                                                         break label766;
                                                                                                      case -128317205:
                                                                                                         break label762;
                                                                                                      case -86006759:
                                                                                                         break label760;
                                                                                                      case 101927096:
                                                                                                         break label754;
                                                                                                      case 126450185:
                                                                                                         break label772;
                                                                                                      case 370391787:
                                                                                                         break label765;
                                                                                                      case 390015001:
                                                                                                         break label752;
                                                                                                      case 876536930:
                                                                                                         break label771;
                                                                                                      case 932502241:
                                                                                                         break label750;
                                                                                                      case 1860941745:
                                                                                                         break label757;
                                                                                                      case 1865083337:
                                                                                                         break label764;
                                                                                                      case 2016876771:
                                                                                                         break label773;
                                                                                                      case 2040327737:
                                                                                                         break label759;
                                                                                                      case 2111385106:
                                                                                                         break label761;
                                                                                                      default:
                                                                                                         throw new IllegalStateException("Error in hash");
                                                                                                   }
                                                                                                }

                                                                                                var83 = 905104295;
                                                                                                var83 = 833487458;
                                                                                                var83 = 2131443997;
                                                                                             }

                                                                                             try {
                                                                                                String[] var62 = new String[2];
                                                                                                String var6 = "nowplaying-cli";
                                                                                                var62[0] = var6;
                                                                                                var62[1] = var26;
                                                                                                runControlCommand(var62);
                                                                                             } catch (Throwable var86) {
                                                                                                switch (OpaqueControlFlow.transformStateKey(var83)) {
                                                                                                   case -1957457288:
                                                                                                      break label768;
                                                                                                   case -1715388192:
                                                                                                      break label767;
                                                                                                   case -1695275222:
                                                                                                      break label753;
                                                                                                   case -1627792015:
                                                                                                      break label769;
                                                                                                   case -1308586334:
                                                                                                      break label751;
                                                                                                   case -1305182008:
                                                                                                      break label758;
                                                                                                   case -1280470294:
                                                                                                      break label756;
                                                                                                   case -1203384248:
                                                                                                      break label782;
                                                                                                   case -1159986040:
                                                                                                      break label763;
                                                                                                   case -923287221:
                                                                                                      break label770;
                                                                                                   case -599475600:
                                                                                                      break label755;
                                                                                                   case -141857541:
                                                                                                      break label766;
                                                                                                   case -128317205:
                                                                                                      break label762;
                                                                                                   case -86006759:
                                                                                                      break label760;
                                                                                                   case 101927096:
                                                                                                      break label754;
                                                                                                   case 126450185:
                                                                                                      break label772;
                                                                                                   case 370391787:
                                                                                                      break label765;
                                                                                                   case 390015001:
                                                                                                      break label752;
                                                                                                   case 876536930:
                                                                                                      break label771;
                                                                                                   case 932502241:
                                                                                                      break label750;
                                                                                                   case 1860941745:
                                                                                                      break label757;
                                                                                                   case 1865083337:
                                                                                                      break label764;
                                                                                                   case 2016876771:
                                                                                                      break label773;
                                                                                                   case 2040327737:
                                                                                                      break label759;
                                                                                                   case 2111385106:
                                                                                                      break label761;
                                                                                                   default:
                                                                                                      throw new IllegalStateException("Error in hash");
                                                                                                }
                                                                                             }

                                                                                             var83 = 1905151845;
                                                                                             var83 = 1669143785;
                                                                                             var83 = 75977111;
                                                                                             break label834;
                                                                                          }

                                                                                          var83 = kbclnkzkmvzhuqet(var83, 498863197);
                                                                                          break label774;
                                                                                       }

                                                                                       var83 = 298738789;
                                                                                       var83 = 77327578;
                                                                                       var83 = 75977111;
                                                                                       break label834;
                                                                                    }

                                                                                    var83 = 742796552 ^ var83;
                                                                                    break label774;
                                                                                 }

                                                                                 var83 = kbclnkzkmvzhuqet(var83, 1559537536);
                                                                                 break label774;
                                                                              }

                                                                              var83 = kbclnkzkmvzhuqet(var83, 676549463);
                                                                              break label774;
                                                                           }

                                                                           var83 = 1508520625 ^ var83;
                                                                           break label774;
                                                                        }

                                                                        var83 = 175562563 ^ var83;
                                                                        break label774;
                                                                     }

                                                                     var83 = 289153306 ^ var83;
                                                                     break label774;
                                                                  }

                                                                  var83 = 1556153353 ^ var83;
                                                                  break label774;
                                                               }

                                                               var83 = 661242018 ^ var83;
                                                               break label774;
                                                            }

                                                            var83 = 485631565 ^ var83;
                                                            break label774;
                                                         }

                                                         var83 = 629615507 ^ var83;
                                                         break label774;
                                                      }

                                                      var83 = 904872663 ^ var83;
                                                      break label774;
                                                   }

                                                   var83 = 1158648726 ^ var83;
                                                   break label774;
                                                }

                                                var83 = kbclnkzkmvzhuqet(var83, 1975514953);
                                                break label774;
                                             }

                                             var83 = 502216389 ^ var83;
                                             break label774;
                                          }

                                          var83 = 659680109 ^ var83;
                                          break label774;
                                       }

                                       var83 = kbclnkzkmvzhuqet(var83, 1752613129);
                                       break label774;
                                    }

                                    var83 = kbclnkzkmvzhuqet(var83, 1950735307);
                                    break label774;
                                 }

                                 var83 = 428645960 ^ var83;
                                 break label774;
                              }

                              var83 = kbclnkzkmvzhuqet(var83, 467584027);
                              break label774;
                           }

                           var83 = kbclnkzkmvzhuqet(var83, 963350010);
                           break label774;
                        }

                        var83 = 1940541053 ^ var83;
                        break label774;
                     }

                     var83 = 1278438104 ^ var83;
                     break label774;
                  }

                  var83 = 709204245 ^ var83;
                  break label774;
               }

               var83 = 1706186056 ^ var83;
            }

            if (OpaqueControlFlow.transformStateKey(var83) != 1436922528) {
               do {
                  while (OpaqueControlFlow.transformStateKey(var83) != (1468228521 ^ var83)) {
                  }
               } while (
                  OpaqueControlFlow.transformStateKey(var83) != (639830035 ^ var83)
                     || OpaqueControlFlow.transformStateKey(var83) != -1627792015
                     || OpaqueControlFlow.transformStateKey(var83) != (1266584586 ^ var83)
                     || OpaqueControlFlow.transformStateKey(var83) != (609998629 ^ var83)
                     || OpaqueControlFlow.transformStateKey(var83) != (187209851 ^ var83)
                     || OpaqueControlFlow.transformStateKey(var83) != (659940757 ^ var83)
                     || OpaqueControlFlow.transformStateKey(var83) != (1343713869 ^ var83)
                     || OpaqueControlFlow.transformStateKey(var83) != -1159986040
                     || OpaqueControlFlow.transformStateKey(var83) != (20084760 ^ var83)
               );

               throw new IllegalStateException("double");
            }

            var83 = 1923435069 ^ var83;
            return;
         }

         var83 = 2009559030;
         var83 = 1460987039;
         var83 = 2014444649;
      };
      String var15 = "Clarity-MediaCmd";
      Thread var9 = new Thread(var14, var15);
      var9.setDaemon(true);
      var9.start();
   }

   private static void apply(
      boolean var0, boolean var1, String var2, String var3, String var4, String var5, double var6, double var8, byte[] var10, boolean var11
   ) {
      MediaBridge$Snapshot var28 = current;
      if (!var0) {
         int var103;
         if (var28.art != null) {
            var103 = 1001;
         } else {
            var103 = var28.artVersion;
         }

         String var15 = "";
         String var16 = "";
         String var17 = "";
         String var18 = "";
         double var19 = 0.0;
         double var21 = 0.0;
         long var23 = 0L;
         Object var25 = null;
         Object var27 = null;
         MediaBridge$Snapshot var42 = new MediaBridge$Snapshot(
            false, false, var15, var16, var17, var18, var19, var21, var23, (byte[])var25, var103, (String)var27
         );
         current = var42;
      } else {
         boolean var102;
         if (var28.active && !var11 && eq(var28.title, var2) && eq(var28.artist, var3)) {
            var102 = true;
         } else {
            var102 = false;
         }

         byte[] var101;
         if (var102) {
            var101 = var28.art;
         } else {
            var101 = null;
         }

         byte[] var30 = var101;
         int var31 = var28.artVersion;
         if (var10 != null) {
            var30 = var10;
            var31 = 1001;
         } else if (!var102 && var28.art != null) {
            var31 = 1001;
         }

         double var32 = var6;
         long var34 = System.nanoTime();
         if (var102 && var28.playing == var1 && Math.abs(var28.durSec - var8) < 0.5 && Math.abs(var28.position() - var6) < 1.25) {
            var32 = var28.posSec;
            var34 = var28.stampNanos;
         }

         Object var135 = null;
         MediaBridge$Snapshot var95 = new MediaBridge$Snapshot(true, var1, var2, var3, var4, var5, var32, var8, var34, var30, var31, (String)var135);
         current = var95;
      }
   }

   private static boolean eq(String var0, String var1) {
      boolean var6;
      if (var0 == null) {
         if (var1 == null) {
            var6 = true;
         } else {
            var6 = false;
         }
      } else {
         var6 = var0.equals(var1);
      }

      return var6;
   }

   private static void fail(String var0) {
      String var4 = "";
      String var5 = "";
      String var6 = "";
      String var7 = "";
      double var8 = 0.0;
      double var10 = 0.0;
      long var12 = 0L;
      Object var14 = null;
      int var17 = current.artVersion;
      MediaBridge$Snapshot var1 = new MediaBridge$Snapshot(false, false, var4, var5, var6, var7, var8, var10, var12, (byte[])var14, var17, var0);
      current = var1;
   }

   private static void runWindows() {
      Path tempDirectory = null;
      Path scriptPath = null;
      Path commandPath = null;
      Process windowsProcess = null;

      try {
         Path tempRoot = Path.of(System.getProperty("java.io.tmpdir"));
         tempDirectory = Files.createTempDirectory(tempRoot, "clarity_media-");
         scriptPath = tempDirectory.resolve("media.ps1");
         byte[] scriptBytes = WIN_SCRIPT.getBytes(StandardCharsets.UTF_8);
         byte[] bom = new byte[]{-17, -69, -65};
         byte[] scriptFileBytes = new byte[bom.length + scriptBytes.length];
         System.arraycopy(bom, 0, scriptFileBytes, 0, bom.length);
         System.arraycopy(scriptBytes, 0, scriptFileBytes, bom.length, scriptBytes.length);
         Files.write(scriptPath, scriptFileBytes);

         commandPath = tempDirectory.resolve("cmd.txt");
         cmdFile = commandPath;
         String[] command = new String[]{
            "powershell.exe",
            "-NoProfile",
            "-NonInteractive",
            "-WindowStyle",
            "Hidden",
            "-File",
            scriptPath.toString(),
            commandPath.toString()
         };
         ProcessBuilder builder = new ProcessBuilder(command);
         builder.redirectErrorStream(false).redirectError(Redirect.DISCARD);
         windowsProcess = builder.start();
         proc = windowsProcess;

         int previousId = -1;
         try (BufferedReader reader = new BufferedReader(new InputStreamReader(windowsProcess.getInputStream(), StandardCharsets.UTF_8))) {
            while (wanted) {
               String line = reader.readLine();
               if (line == null) {
                  break;
               }

               if (!line.isEmpty() && line.charAt(0) == '\ufeff') {
                  line = line.substring(1);
               }

               if (!line.isEmpty() && line.charAt(0) == '{') {
                  try {
                     JsonObject json = JsonParser.parseString(line).getAsJsonObject();
                     if (json.has("error")) {
                        fail(json.get("error").getAsString());
                        break;
                     }

                     if (json.has("active") && json.get("active").getAsBoolean()) {
                        int id = json.get("id").getAsInt();
                        byte[] art = json.has("thumb")
                           ? decodeArt(json.get("thumb").getAsString())
                           : null;
                        boolean playing = json.get("playing").getAsBoolean();
                        String title = str(json, "title");
                        String artist = str(json, "artist");
                        String album = str(json, "album");
                        String app = friendlyApp(str(json, "app"));
                        double position = json.get("pos").getAsDouble();
                        double duration = json.get("dur").getAsDouble();
                        boolean trackChanged = id != previousId;
                        apply(true, playing, title, artist, album, app, position, duration, art, trackChanged);
                        previousId = id;
                     } else {
                        apply(false, false, "", "", "", "", 0.0, 0.0, null, false);
                     }
                  } catch (Throwable ignored) {
                  }
               }
            }
         }
      } catch (Throwable ignored) {
         fail("PowerShell unavailable");
      } finally {
         if (windowsProcess != null) {
            try {
               windowsProcess.destroyForcibly();
               windowsProcess.waitFor(2L, TimeUnit.SECONDS);
            } catch (InterruptedException interrupted) {
               Thread.currentThread().interrupt();
            } catch (SecurityException ignored) {
            }
         }
         if (windowsProcess != null && proc == windowsProcess) {
            proc = null;
         }
         if (commandPath != null && commandPath.equals(cmdFile)) {
            cmdFile = null;
         }
         scheduleDeleteOnExit(tempDirectory);
         deleteTempPath(commandPath);
         deleteTempPath(scriptPath);
         deleteTempPath(tempDirectory);
      }
   }

   private static void scheduleDeleteOnExit(Path path) {
      if (path != null) {
         try {
            path.toFile().deleteOnExit();
         } catch (SecurityException ignored) {
         }
      }
   }

   private static void deleteTempPath(Path path) {
      if (path != null) {
         try {
            Files.deleteIfExists(path);
         } catch (IOException | SecurityException ignored) {
            scheduleDeleteOnExit(path);
         }
      }
   }

   private static byte[] decodeArt(String encoded) {
      if (encoded == null || encoded.length() > 4L * ((MAX_ART_BYTES + 2L) / 3L)) {
         return null;
      }

      try {
         byte[] art = Base64.getDecoder().decode(encoded.trim());
         return art.length <= MAX_ART_BYTES ? art : null;
      } catch (IllegalArgumentException ignored) {
         return null;
      }
   }

   private static String str(JsonObject var0, String var1) {
      String var10;
      if (var0.has(var1) && !var0.get(var1).isJsonNull()) {
         var10 = var0.get(var1).getAsString();
      } else {
         var10 = "";
      }

      return var10;
   }

   private static String friendlyApp(String var0) {
      String var34;
      if (var0 == null) {
         var34 = "";
      } else {
         var34 = var0.toLowerCase(Locale.ROOT);
      }

      if (var34.contains("spotify")) {
         return "Spotify";
      } else if (var34.contains("chrome")) {
         return "Chrome";
      } else if (var34.contains("msedge") || var34.contains("edge")) {
         return "Edge";
      } else if (var34.contains("firefox")) {
         return "Firefox";
      } else if (var34.contains("brave")) {
         return "Brave";
      } else if (var34.contains("opera")) {
         return "Opera";
      } else if (var34.contains("vlc")) {
         return "VLC";
      } else {
         return !var34.contains("music") && !var34.contains("itunes") ? "" : "Music";
      }
   }

   private static void runControlCommand(String[] command) throws IOException, InterruptedException {
      Process process = new ProcessBuilder(command)
         .redirectErrorStream(true)
         .redirectOutput(Redirect.DISCARD)
         .start();

      try {
         if (!process.waitFor(3L, TimeUnit.SECONDS)) {
            process.destroyForcibly();
            process.waitFor(1L, TimeUnit.SECONDS);
         }
      } finally {
         if (process.isAlive()) {
            process.destroyForcibly();
            try {
               process.waitFor(1L, TimeUnit.SECONDS);
            } catch (InterruptedException interrupted) {
               Thread.currentThread().interrupt();
            }
         }
      }
   }

   private static List<String> finishOutputProcess(Process process) throws IOException, InterruptedException {
      FutureTask<byte[]> outputTask = new FutureTask<>(
         () -> process.getInputStream().readNBytes(MAX_PROCESS_OUTPUT_BYTES + 1)
      );
      Thread outputReader = new Thread(outputTask, "Clarity-MediaProcessOutput");
      outputReader.setDaemon(true);
      outputReader.start();

      try {
         if (!process.waitFor(3L, TimeUnit.SECONDS)) {
            return List.of();
         }

         byte[] output;
         try {
            output = outputTask.get(1L, TimeUnit.SECONDS);
         } catch (ExecutionException | TimeoutException ignored) {
            return List.of();
         }

         if (output.length > MAX_PROCESS_OUTPUT_BYTES) {
            return List.of();
         }

         String text = new String(output, StandardCharsets.UTF_8);
         if (text.isEmpty()) {
            return List.of();
         }

         return new ArrayList<>(Arrays.asList(text.split("\\R", -1)));
      } finally {
         if (process.isAlive()) {
            process.destroyForcibly();
         }
         try {
            process.getInputStream().close();
         } catch (IOException ignored) {
         }
         outputTask.cancel(true);
         if (process.isAlive()) {
            try {
               process.waitFor(1L, TimeUnit.SECONDS);
            } catch (InterruptedException interrupted) {
               Thread.currentThread().interrupt();
            }
         }
      }
   }

   private static void runLinux() {
      String var10 = null;
      String var11 = "";
      int var12 = 0;
      boolean var13 = false;

      while (wanted && !Thread.currentThread().isInterrupted()) {
         try {
            String var14 = "\u001f";
            String[] var116 = new String[4];
            String var3 = "playerctl";
            var116[0] = var3;
            String var141 = "metadata";
            var116[1] = var141;
            String var142 = "--format";
            var116[2] = var142;
            String var144 = "{{status}}"
               + var14
               + "{{title}}"
               + var14
               + "{{artist}}"
               + var14
               + "{{album}}"
               + var14
               + "{{mpris:length}}"
               + var14
               + "{{position}}"
               + var14
               + "{{mpris:artUrl}}"
               + var14
               + "{{playerName}}";
            var116[3] = var144;
            ProcessBuilder var33 = new ProcessBuilder(var116);
            Process var15 = var33.redirectErrorStream(false).redirectError(Redirect.DISCARD).start();
            List<String> processOutput = finishOutputProcess(var15);
            String var16 = processOutput.isEmpty() ? null : processOutput.get(0);
            if (var16 != null && !var15.isAlive() && var15.exitValue() == 0) {
               String[] var168 = var16.split(var14, -1);
               if (var168.length >= 8) {
                  boolean var169 = "Playing".equalsIgnoreCase(var168[0]);
                  double var170 = parseMicros(var168[4]);
                  double var20 = parseMicros(var168[5]);
                  String var22 = var168[1] + "|" + var168[2] + "|" + var168[3];
                  boolean var95;
                  if (!var22.equals(var11)) {
                     var95 = true;
                  } else {
                     var95 = false;
                  }

                  if (var95) {
                     var11 = var22;
                     var12++;
                     var10 = null;
                  }

                  byte[] var24 = null;
                  String var25 = var168[6];
                  if (var25 != null && !var25.isBlank() && !var25.equals(var10)) {
                     var24 = fetchArt(var25);
                     if (var24 != null) {
                        var10 = var25;
                     }
                  }

                  apply(true, var169, var168[1], var168[2], var168[3], cap(var168[7]), var20, var170, var24, var95);
               }
            } else {
               apply(false, false, "", "", "", "", 0.0, 0.0, null, false);
            }
         } catch (IOException var175) {
            if (!var13) {
               fail("playerctl not found");
               var13 = true;
            }
         } catch (InterruptedException var176) {
            return;
         } catch (Throwable var177) {
         }

         try {
            Thread.sleep(1000L);
         } catch (InterruptedException var172) {
            return;
         }
      }
   }

   private static double parseMicros(String var0) {
      try {
         return Double.parseDouble(var0.trim()) / 1000000.0;
      } catch (Throwable var10) {
         return 0.0;
      }
   }

   private static String cap(String var0) {
      if (var0 != null && !var0.isEmpty()) {
         String var4 = var0.toLowerCase(Locale.ROOT);
         if (var4.startsWith("spotify")) {
            return "Spotify";
         } else if (var4.startsWith("chrom")) {
            return "Chrome";
         } else {
            return var4.startsWith("firefox") ? "Firefox" : Character.toUpperCase(var4.charAt(0)) + var4.substring(1);
         }
      } else {
         return "";
      }
   }

   private static byte[] fetchArt(String var0) {
      try {
         URI uri = URI.create(var0.trim());
         String authority = uri.getRawAuthority();
         if (!"file".equalsIgnoreCase(uri.getScheme())
            || uri.isOpaque()
            || uri.getRawQuery() != null
            || uri.getRawFragment() != null
            || (authority != null && !authority.isEmpty())) {
            return null;
         }

         Path path = Path.of(uri);
         if (!Files.isRegularFile(path, LinkOption.NOFOLLOW_LINKS)) {
            return null;
         }

         try (FileChannel channel = FileChannel.open(path, StandardOpenOption.READ, LinkOption.NOFOLLOW_LINKS)) {
            long size = channel.size();
            if (size <= 64L || size > MAX_ART_BYTES) {
               return null;
            }

            ByteBuffer data = ByteBuffer.allocate((int)size);
            while (data.hasRemaining()) {
               int bytesRead = channel.read(data);
               if (bytesRead <= 0) {
                  break;
               }
            }

            if (data.position() <= 64) {
               return null;
            }

            byte[] art = new byte[data.position()];
            data.flip();
            data.get(art);
            return art;
         }
      } catch (Throwable var41) {
      }

      return null;
   }

   private static void runMac() {
      String var10 = "";
      int var11 = 0;
      String var12 = "";
      boolean var13 = false;

      while (wanted && !Thread.currentThread().isInterrupted()) {
         try {
            String[] var156 = new String[9];
            String var3 = "nowplaying-cli";
            var156[0] = var3;
            String var181 = "get";
            var156[1] = var181;
            String var182 = "title";
            var156[2] = var182;
            String var183 = "artist";
            var156[3] = var183;
            String var184 = "album";
            var156[4] = var184;
            String var185 = "duration";
            var156[5] = var185;
            String var186 = "elapsedTime";
            var156[6] = var186;
            String var187 = "playbackRate";
            var156[7] = var187;
            String var188 = "artworkData";
            var156[8] = var188;
            ProcessBuilder var36 = new ProcessBuilder(var156);
            Process var14 = var36.redirectErrorStream(false).redirectError(Redirect.DISCARD).start();
            List<String> var15 = finishOutputProcess(var14);
            if (var15.size() >= 6 && !"(null)".equals(var15.get(0))) {
               String var202 = nn((String)var15.get(0));
               String var204 = nn((String)var15.get(1));
               String var205 = nn((String)var15.get(2));
               double var19 = num((String)var15.get(3));
               double var21 = num((String)var15.get(4));
               double var23 = num((String)var15.get(5));
               String var25 = var202 + "|" + var204 + "|" + var205;
               boolean var123;
               if (!var25.equals(var10)) {
                  var123 = true;
               } else {
                  var123 = false;
               }

               if (var123) {
                  var10 = var25;
                  var11++;
                  var12 = "";
               }

               byte[] var27 = null;
               if (var15.size() >= 7 && !"(null)".equals(var15.get(6)) && !((String)var15.get(6)).isBlank()) {
                  String var28 = Integer.toString(((String)var15.get(6)).hashCode());
                  if (!var28.equals(var12)) {
                     try {
                        var27 = decodeArt(((String)var15.get(6)).trim());
                        var12 = var28;
                     } catch (Throwable var208) {
                     }
                  }
               }

               boolean var155;
               if (var23 > 0.0) {
                  var155 = true;
               } else {
                  var155 = false;
               }

               String var190 = "";
               apply(true, var155, var202, var204, var205, var190, var21, var19, var27, var123);
            } else {
               apply(false, false, "", "", "", "", 0.0, 0.0, null, false);
            }
         } catch (IOException var210) {
            if (!var13) {
               fail("nowplaying-cli not found");
               var13 = true;
            }
         } catch (InterruptedException var211) {
            return;
         } catch (Throwable var212) {
         }

         try {
            Thread.sleep(1000L);
         } catch (InterruptedException var206) {
            return;
         }
      }
   }

   private static String nn(String var0) {
      String var5;
      if (var0 != null && !"(null)".equals(var0)) {
         var5 = var0;
      } else {
         var5 = "";
      }

      return var5;
   }

   private static double num(String var0) {
      try {
         return Double.parseDouble(var0.trim());
      } catch (Throwable var6) {
         return 0.0;
      }
   }

   static {
      String var3 = "";
      String var4 = "";
      String var5 = "";
      String var6 = "";
      double var7 = 0.0;
      double var9 = 0.0;
      long var11 = 0L;
      Object var13 = null;
      Object var15 = null;
      MediaBridge$Snapshot var0 = new MediaBridge$Snapshot(false, false, var3, var4, var5, var6, var7, var9, var11, (byte[])var13, 0, (String)var15);
      EMPTY = var0;
      current = EMPTY;
      CharSequence[] var24 = new CharSequence[69];
      String var99 = "param([string]$CmdFile)";
      var24[0] = var99;
      String var100 = "$ErrorActionPreference = 'SilentlyContinue'";
      var24[1] = var100;
      String var101 = "[Console]::OutputEncoding = New-Object System.Text.UTF8Encoding($false)";
      var24[2] = var101;
      String var102 = "Add-Type -AssemblyName System.Runtime.WindowsRuntime";
      var24[3] = var102;
      String var103 = "$asTaskGeneric = ([System.WindowsRuntimeSystemExtensions].GetMethods() | Where-Object { $_.Name -eq 'AsTask' -and $_.GetParameters().Count -eq 1 -and $_.GetParameters()[0].ParameterType.Name -eq 'IAsyncOperation`1' })[0]";
      var24[4] = var103;
      String var104 = "function Await($op, $type) {";
      var24[5] = var104;
      String var105 = "  $t = $asTaskGeneric.MakeGenericMethod($type).Invoke($null, @($op))";
      var24[6] = var105;
      String var106 = "  $t.Wait(-1) | Out-Null";
      var24[7] = var106;
      String var107 = "  $t.Result";
      var24[8] = var107;
      String var108 = "}";
      var24[9] = var108;
      String var109 = "$mgrType   = [Windows.Media.Control.GlobalSystemMediaTransportControlsSessionManager, Windows.Media.Control, ContentType=WindowsRuntime]";
      var24[10] = var109;
      String var110 = "$propsType = [Windows.Media.Control.GlobalSystemMediaTransportControlsSessionMediaProperties, Windows.Media.Control, ContentType=WindowsRuntime]";
      var24[11] = var110;
      String var111 = "$streamType = [Windows.Storage.Streams.IRandomAccessStreamWithContentType, Windows.Storage.Streams, ContentType=WindowsRuntime]";
      var24[12] = var111;
      String var112 = "$mgr = Await ($mgrType::RequestAsync()) $mgrType";
      var24[13] = var112;
      String var113 = "if ($mgr -eq $null) { [Console]::Out.WriteLine('{\"error\":\"no media session manager\"}'); exit 1 }";
      var24[14] = var113;
      String var114 = "function Get-Thumb($props) {";
      var24[15] = var114;
      String var115 = "  try {";
      var24[16] = var115;
      String var116 = "    $ref = $props.Thumbnail";
      var24[17] = var116;
      String var117 = "    if ($ref -eq $null) { return $null }";
      var24[18] = var117;
      String var118 = "    $stream = Await ($ref.OpenReadAsync()) $streamType";
      var24[19] = var118;
      String var119 = "    if ($stream -eq $null) { return $null }";
      var24[20] = var119;
      String var120 = "    $net = [System.IO.WindowsRuntimeStreamExtensions]::AsStreamForRead($stream)";
      var24[21] = var120;
      String var121 = "    $ms = New-Object System.IO.MemoryStream";
      var24[22] = var121;
      String var122 = "    $net.CopyTo($ms)";
      var24[23] = var122;
      String var123 = "    $net.Dispose()";
      var24[24] = var123;
      String var124 = "    if ($ms.Length -lt 64) { return $null }";
      var24[25] = var124;
      String var125 = "    return [Convert]::ToBase64String($ms.ToArray())";
      var24[26] = var125;
      String var126 = "  } catch { return $null }";
      var24[27] = var126;
      String var127 = "}";
      var24[28] = var127;
      String var128 = "$lastKey = ''; $id = 0; $thumbSent = $false; $thumbTries = 0; $thumb = $null; $tick = 0";
      var24[29] = var128;
      String var129 = "while ($true) {";
      var24[30] = var129;
      String var130 = "  try {";
      var24[31] = var130;
      String var131 = "    if (Test-Path $CmdFile) {";
      var24[32] = var131;
      String var132 = "      $c = ([System.IO.File]::ReadAllText($CmdFile)).Trim()";
      var24[33] = var132;
      String var133 = "      Remove-Item $CmdFile -Force";
      var24[34] = var133;
      String var134 = "      $cs = $mgr.GetCurrentSession()";
      var24[35] = var134;
      String var135 = "      if ($cs -ne $null) {";
      var24[36] = var135;
      String var136 = "        if ($c -eq 'next')   { $null = $cs.TrySkipNextAsync() }";
      var24[37] = var136;
      String var137 = "        if ($c -eq 'prev')   { $null = $cs.TrySkipPreviousAsync() }";
      var24[38] = var137;
      String var138 = "        if ($c -eq 'toggle') { $null = $cs.TryTogglePlayPauseAsync() }";
      var24[39] = var138;
      String var139 = "      }";
      var24[40] = var139;
      String var140 = "    }";
      var24[41] = var140;
      String var141 = "    if ($tick % 2 -eq 0) {";
      var24[42] = var141;
      String var142 = "      $s = $mgr.GetCurrentSession()";
      var24[43] = var142;
      String var143 = "      if ($s -eq $null) {";
      var24[44] = var143;
      String var144 = "        [Console]::Out.WriteLine('{\"active\":false}')";
      var24[45] = var144;
      String var145 = "      } else {";
      var24[46] = var145;
      String var146 = "        $props = Await ($s.TryGetMediaPropertiesAsync()) $propsType";
      var24[47] = var146;
      String var147 = "        $tl = $s.GetTimelineProperties()";
      var24[48] = var147;
      String var148 = "        $status = $s.GetPlaybackInfo().PlaybackStatus.ToString()";
      var24[49] = var148;
      String var149 = "        $playing = ($status -eq 'Playing')";
      var24[50] = var149;
      String var150 = "        $start = $tl.StartTime.TotalSeconds; $end = $tl.EndTime.TotalSeconds";
      var24[51] = var150;
      String var151 = "        $dur = $end - $start; if ($dur -lt 0) { $dur = 0 }";
      var24[52] = var151;
      String var152 = "        $pos = $tl.Position.TotalSeconds - $start";
      var24[53] = var152;
      String var153 = "        if ($playing -and $tl.LastUpdatedTime.Year -gt 2000) { $pos += ([DateTimeOffset]::UtcNow - $tl.LastUpdatedTime).TotalSeconds }";
      var24[54] = var153;
      String var154 = "        if ($pos -lt 0) { $pos = 0 }; if ($dur -gt 0 -and $pos -gt $dur) { $pos = $dur }";
      var24[55] = var154;
      String var155 = "        $key = '' + $props.Title + '|' + $props.Artist + '|' + $props.AlbumTitle";
      var24[56] = var155;
      String var156 = "        if ($key -ne $lastKey) { $lastKey = $key; $id++; $thumb = $null; $thumbSent = $false; $thumbTries = 0 }";
      var24[57] = var156;
      String var157 = "        if (-not $thumbSent -and $thumb -eq $null -and $thumbTries -lt 8) { $thumb = Get-Thumb $props; $thumbTries++ }";
      var24[58] = var157;
      String var158 = "        $o = [ordered]@{ active = $true; id = $id; playing = $playing; title = [string]$props.Title; artist = [string]$props.Artist; album = [string]$props.AlbumTitle; app = [string]$s.SourceAppUserModelId; pos = [math]::Round($pos, 2); dur = [math]::Round($dur, 2) }";
      var24[59] = var158;
      String var159 = "        if (-not $thumbSent -and $thumb -ne $null) { $o['thumb'] = $thumb; $thumbSent = $true }";
      var24[60] = var159;
      String var160 = "        [Console]::Out.WriteLine(($o | ConvertTo-Json -Compress))";
      var24[61] = var160;
      String var161 = "      }";
      var24[62] = var161;
      String var162 = "      [Console]::Out.Flush()";
      var24[63] = var162;
      String var163 = "    }";
      var24[64] = var163;
      String var164 = "  } catch { }";
      var24[65] = var164;
      String var165 = "  $tick++";
      var24[66] = var165;
      String var166 = "  Start-Sleep -Milliseconds 250";
      var24[67] = var166;
      String var167 = "}";
      var24[68] = var167;
      WIN_SCRIPT = String.join("\n", var24);
      Runtime var10000 = Runtime.getRuntime();
      Runnable var98 = () -> {
         Process var1 = proc;
         if (var1 != null) {
            var1.destroyForcibly();
         }
      };
      String var168 = "Clarity-MediaBridge-Shutdown";
      Thread var28 = new Thread(var98, var168);
      var10000.addShutdownHook(var28);
   }

   private static int kbclnkzkmvzhuqet(int var0, int var1) {
      return var1 ^ var0;
   }
}
