package need.clarity.server;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import need.clarity.audio.BeatAnalyzer;
import need.clarity.config.ClarityConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.ServerList;

public class ClarityServer {
   private static final int MAX_CONFIG_BODY_BYTES = 1_048_576;
   private static final Object a;
   private static HttpServer b;
   private static ExecutorService c;
   private static volatile boolean d = false;

   public static void a() {
      d = true;
      b();
   }

   public static void b() {
      if (d) {
         if (ClarityConfig.webGuiActive()) {
            start();
         } else {
            e();
         }
      }
   }

   public static boolean c() {
      Object var0 = a;
      synchronized (var0) {
         boolean var7;
         if (b != null) {
            var7 = true;
         } else {
            var7 = false;
         }

         return var7;
      }
   }

   public static void start() {
      Object var0 = a;
      synchronized (var0) {
         if (b == null) {
            try {
               String var1 = "127.0.0.1";
               InetSocketAddress var11 = new InetSocketAddress(var1, 7420);
               HttpServer var4 = HttpServer.create(var11, 0);
               var4.createContext("/", ClarityServer::a);
               c = Executors.newCachedThreadPool(var0x -> {
                  String var3 = "clarity-web";
                  Thread var1x = new Thread(var0x, var3);
                  var1x.setDaemon(true);
                  return var1x;
               });
               var4.setExecutor(c);
               var4.start();
               b = var4;
            } catch (IOException var12) {
               d();
            }
         }
      }
   }

   private static void d() {
      Runnable var1 = () -> {
         for (int var4 = 0; var4 < 10; var4++) {
            try {
               Thread.sleep(300L);
            } catch (InterruptedException var37) {
               return;
            }

            if (!ClarityConfig.webGuiActive() || c()) {
               return;
            }

            Object var14 = a;
            synchronized (var14) {
               if (b != null) {
                  return;
               }

               try {
                  String var2x = "127.0.0.1";
                  InetSocketAddress var20 = new InetSocketAddress(var2x, 7420);
                  HttpServer var6 = HttpServer.create(var20, 0);
                  var6.createContext("/", ClarityServer::a);
                  c = Executors.newCachedThreadPool(var0x -> {
                     String var3 = "clarity-web";
                     Thread var1x = new Thread(var0x, var3);
                     var1x.setDaemon(true);
                     return var1x;
                  });
                  var6.setExecutor(c);
                  var6.start();
                  b = var6;
               } catch (IOException var38) {
                  continue;
               }

               return;
            }
         }
      };
      String var2 = "clarity-web-retry";
      Thread var0 = new Thread(var1, var2);
      var0.setDaemon(true);
      var0.start();
   }

   private static void e() {
      if (c()) {
         Runnable var1 = () -> {
            try {
               Thread.sleep(250L);
            } catch (InterruptedException var0) {
            }

            if (!ClarityConfig.webGuiActive()) {
               stop();
            }
         };
         String var2 = "clarity-web-stop";
         Thread var4 = new Thread(var1, var2);
         var4.setDaemon(true);
         var4.start();
      }
   }

   public static void stop() {
      Object var0 = a;
      HttpServer var1;
      ExecutorService var2;
      synchronized (var0) {
         var1 = b;
         var2 = c;
         b = null;
         c = null;
      }

      if (var1 != null) {
         try {
            var1.stop(0);
         } catch (Throwable var5) {
         }
      }

      if (var2 != null) {
         var2.shutdownNow();
      }
   }

   private static void a(HttpExchange var0) throws IOException {
      if (!isAllowedRequest(var0)) {
         try {
            var0.getRequestBody().close();
         } catch (IOException var1) {
         }

         a(var0, 403, "text/plain", "Forbidden");
         return;
      }

      if ("OPTIONS".equalsIgnoreCase(var0.getRequestMethod())) {
         long var403 = -1L;
         var0.sendResponseHeaders(204, var403);
         var0.close();
      } else {
         String var5 = var0.getRequestURI().getPath();
         String var6 = var0.getRequestMethod().toUpperCase();
         if (var5.equals("/status") && var6.equals("GET")) {
            String var266;
            if (ClarityConfig.webGuiActive()) {
               var266 = "Web";
            } else {
               var266 = "ClickGUI";
            }

            byte[] var478 = ("{\"gui\":\"" + var266 + "\"}").getBytes(StandardCharsets.UTF_8);
            var0.getResponseHeaders().add("Content-Type", "application/json; charset=utf-8");
            var0.getResponseHeaders().add("Cache-Control", "no-store");
            long var452 = var478.length;
            var0.sendResponseHeaders(200, var452);

            try (OutputStream var485 = var0.getResponseBody()) {
               var485.write(var478);
            }
         } else if ((var5.equals("/") || var5.equals("/index.html")) && var6.equals("GET")) {
            var0.getResponseHeaders().add("Cache-Control", "no-store, no-cache, must-revalidate");
            var0.getResponseHeaders().add("Pragma", "no-cache");
            if (!ClarityConfig.webGuiActive()) {
               String var407 = "text/html; charset=utf-8";
               String var4 = "<!doctype html><html><head><meta charset=\"utf-8\"><title>Clarity</title>\n<link rel=\"icon\" href=\"/icon.png\">\n<style>\n  html,body{height:100%;margin:0;background:#0b0e17;color:#ededf0;font:15px/1.6 system-ui,-apple-system,Segoe UI,sans-serif}\n  body{display:flex;align-items:center;justify-content:center}\n  .box{max-width:440px;padding:32px 36px;border:1px solid #2a3142;border-radius:16px;background:#161b26;text-align:center}\n  h1{font-size:19px;margin:0 0 10px}\n  p{color:#8b8b93;margin:0}\n  b{color:#ededf0}\n</style></head><body><div class=\"box\">\n  <h1>The web GUI is turned off</h1>\n  <p>Clarity is set to use the in-game <b>ClickGUI</b>, so only one menu edits your config at a time.<br><br>\n  To use this page, open the ClickGUI (Right Shift) &rarr; <b>GUI</b> &rarr; <b>Switch to the web GUI</b>.\n  This tab reloads by itself when you do.</p>\n</div><script>\n  setInterval(function(){fetch(\"/status\",{cache:\"no-store\"}).then(function(r){return r.json()})\n    .then(function(s){if(s&&s.gui===\"Web\")location.reload()}).catch(function(){})},1000);\n</script></body></html>\n";
               a(var0, 200, var407, var4);
            } else {
               a(var0, "assets/clarity/Clarity.html", "text/html; charset=utf-8");
            }
         } else if ((var5.equals("/favicon.ico") || var5.equals("/icon.png")) && var6.equals("GET")) {
            a(var0, "assets/clarity/icon.png", "image/png");
         } else if (var5.startsWith("/fonts/") && var6.equals("GET")) {
            String fontName = var5.substring("/fonts/".length());
            if (fontName.equals("Inter-Regular.ttf") || fontName.equals("Inter-Medium.ttf") || fontName.equals("Inter-SemiBold.ttf")) {
               a(var0, "assets/clarity/fonts/" + fontName, "font/ttf", "public, max-age=86400");
            } else {
               b(var0);
            }
         } else if (var5.startsWith("/capes/") && var6.equals("GET")) {
            String var7 = var5.substring("/capes/".length());
            if (!var7.contains("..") && !var7.contains("/") && !var7.contains("\\")) {
               a(var0, "assets/clarity/capes/" + var7, "image/png");
            } else {
               String var411 = "text/plain";
               String var454 = "Bad request";
               a(var0, 400, var411, var454);
            }
         } else if (var5.startsWith("/skins/") && var6.equals("GET")) {
            String var466 = var5.substring("/skins/".length());
            if (!var466.contains("..") && !var466.contains("/") && !var466.contains("\\")) {
               a(var0, "assets/clarity/skins/" + var466, "image/png");
            } else {
               String var447 = "text/plain";
               String var459 = "Bad request";
               a(var0, 400, var447, var459);
            }
         } else if (var5.startsWith("/backgrounds/") && var6.equals("GET")) {
            String var460 = var5.substring("/backgrounds/".length());
            if (!var460.contains("..") && !var460.contains("/") && !var460.contains("\\")) {
               String var83;
               if (var460.endsWith(".png")) {
                  var83 = "image/png";
               } else {
                  var83 = "image/jpeg";
               }

               String var325 = "assets/clarity/backgrounds/" + var460;
               a(var0, var325, var83);
            } else {
               String var413 = "text/plain";
               String var455 = "Bad request";
               a(var0, 400, var413, var455);
            }
         } else if (var5.equals("/currentserver") && var6.equals("GET")) {
            String var461 = "";

            try {
               ServerData var468 = Minecraft.getInstance().getCurrentServer();
               if (var468 != null && var468.ip != null && !var468.ip.isEmpty()) {
                  var461 = var468.ip;
               } else {
                  ClientPacketListener var479 = Minecraft.getInstance().getConnection();
                  if (var479 != null && var479.getConnection() != null && var479.getConnection().getRemoteAddress() instanceof InetSocketAddress var486) {
                     var461 = var486.getHostString() + ":" + var486.getPort();
                  }
               }
            } catch (Throwable var506) {
            }

            byte[] var469 = ("{\"ip\":\"" + a(var461) + "\"}").getBytes(StandardCharsets.UTF_8);
            var0.getResponseHeaders().add("Content-Type", "application/json; charset=utf-8");
            var0.getResponseHeaders().add("Cache-Control", "no-store");
            var0.sendResponseHeaders(200, var469.length);

            try (OutputStream var9 = var0.getResponseBody()) {
               var9.write(var469);
            }
         } else if (var5.equals("/audiodevices") && var6.equals("GET")) {
            String var420 = "[";
            StringBuilder var141 = new StringBuilder(var420);
            StringBuilder var462 = var141;

            try {
               for (String var481 : BeatAnalyzer.deviceNames()) {
                  if (var462.length() > 1) {
                     var462.append(',');
                  }

                  var462.append('"').append(a(var481)).append('"');
               }
            } catch (Throwable var507) {
            }

            var462.append(']');
            byte[] var472 = var462.toString().getBytes(StandardCharsets.UTF_8);
            var0.getResponseHeaders().add("Content-Type", "application/json; charset=utf-8");
            var0.getResponseHeaders().add("Cache-Control", "no-store");
            var0.sendResponseHeaders(200, var472.length);

            try (OutputStream var480 = var0.getResponseBody()) {
               var480.write(var472);
            }
         } else if (var5.equals("/servers") && var6.equals("GET")) {
            String var438 = "[";
            StringBuilder var215 = new StringBuilder(var438);
            StringBuilder var465 = var215;

            try {
               Minecraft var439 = Minecraft.getInstance();
               ServerList var216 = new ServerList(var439);
               ServerList var475 = var216;
               var216.load();

               for (byte var483 = 0; var483 < var475.size(); var483 += 1) {
                  ServerData var489 = var475.get(var483);
                  if (var489 != null) {
                     if (var465.length() > 1) {
                        var465.append(',');
                     }

                     var465.append("{\"name\":\"").append(a(var489.name)).append("\",\"ip\":\"").append(a(var489.ip)).append("\"}");
                  }
               }
            } catch (Throwable var508) {
            }

            var465.append(']');
            byte[] var477 = var465.toString().getBytes(StandardCharsets.UTF_8);
            var0.getResponseHeaders().add("Content-Type", "application/json; charset=utf-8");
            var0.getResponseHeaders().add("Cache-Control", "no-store");
            var0.sendResponseHeaders(200, var477.length);

            try (OutputStream var484 = var0.getResponseBody()) {
               var484.write(var477);
            }
         } else if (var5.equals("/config") && var6.equals("GET")) {
            byte[] var463 = ClarityConfig.getCurrentJson().getBytes(StandardCharsets.UTF_8);
            var0.getResponseHeaders().add("Content-Type", "application/json; charset=utf-8");
            var0.getResponseHeaders().add("Cache-Control", "no-store");
            long var431 = var463.length;
            var0.sendResponseHeaders(200, var431);

            try (OutputStream var474 = var0.getResponseBody()) {
               var474.write(var463);
            }
         } else if (var5.equals("/config") && var6.equals("POST")) {
            String contentLengthHeader = var0.getRequestHeaders().getFirst("Content-Length");
            if (contentLengthHeader != null) {
               try {
                  if (Long.parseLong(contentLengthHeader) > MAX_CONFIG_BODY_BYTES) {
                     a(var0, 413, "text/plain", "Request body too large");
                     return;
                  }
               } catch (NumberFormatException var509) {
                  a(var0, 400, "text/plain", "Bad request");
                  return;
               }
            }

            byte[] var435;
            try (InputStream var510 = var0.getRequestBody()) {
               var435 = var510.readNBytes(MAX_CONFIG_BODY_BYTES + 1);
            }

            if (var435.length > MAX_CONFIG_BODY_BYTES) {
               a(var0, 413, "text/plain", "Request body too large");
               return;
            }

            Charset var456 = StandardCharsets.UTF_8;
            String var209 = new String(var435, var456);
            if (!ClarityConfig.webGuiActive()) {
               String var436 = "text/plain";
               String var457 = "Web GUI is locked: GUI is set to ClickGUI";
               a(var0, 423, var436, var457);
            } else {
               ClarityConfig.update(var209);
               String var437 = "text/plain";
               String var458 = "";
               a(var0, 204, var437, var458);
            }
         } else {
            b(var0);
         }
      }
   }

   private static boolean isAllowedRequest(HttpExchange var0) {
      java.util.List<String> var1 = var0.getRequestHeaders().get("Host");
      if (var1 == null || var1.size() != 1 || !"localhost:7420".equalsIgnoreCase(var1.get(0))) {
         return false;
      }

      java.util.List<String> var2 = var0.getRequestHeaders().get("Origin");
      if (var2 != null) {
         if (var2.size() != 1 || !"http://localhost:7420".equals(var2.get(0))) {
            return false;
         }

         var0.getResponseHeaders().set("Access-Control-Allow-Origin", "http://localhost:7420");
         var0.getResponseHeaders().set("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
         var0.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type");
         var0.getResponseHeaders().set("Vary", "Origin");
      }

      return true;
   }

   private static String a(String var0) {
      return var0 == null ? "" : var0.replace("\\", "\\\\").replace("\"", "\\\"");
   }

   private static void a(HttpExchange var0, String var1, String var2) throws IOException {
      a(var0, var1, var2, "no-cache");
   }

   private static void a(HttpExchange var0, String var1, String var2, String cacheControl) throws IOException {
      try (InputStream var6 = ClarityServer.class.getClassLoader().getResourceAsStream(var1)) {
         if (var6 == null) {
            b(var0);
            return;
         }

         byte[] var7 = var6.readAllBytes();
         var0.getResponseHeaders().add("Content-Type", var2);
         var0.getResponseHeaders().add("Cache-Control", cacheControl);
         if (var2.equals("font/ttf")) {
            var0.getResponseHeaders().set("X-Content-Type-Options", "nosniff");
         }
         long var52 = var7.length;
         var0.sendResponseHeaders(200, var52);

         try (OutputStream var8 = var0.getResponseBody()) {
            var8.write(var7);
         }
      }
   }

   private static void a(HttpExchange var0, int var1, String var2, String var3) throws IOException {
      byte[] var7 = var3.getBytes(StandardCharsets.UTF_8);
      var0.getResponseHeaders().add("Content-Type", var2);
      long var37;
      if (var7.length > 0) {
         var37 = var7.length;
      } else {
         var37 = -1L;
      }

      var0.sendResponseHeaders(var1, var37);
      if (var7.length > 0) {
         try (OutputStream var8 = var0.getResponseBody()) {
            var8.write(var7);
         }
      } else {
         var0.close();
      }
   }

   private static void b(HttpExchange var0) throws IOException {
      String var3 = "text/plain";
      String var4 = "Not found";
      a(var0, 404, var3, var4);
   }

   static {
      Object var0 = new Object();
      a = var0;
   }
}
