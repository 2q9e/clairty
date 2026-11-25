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
   private static final Object SERVER_LOCK;
   private static HttpServer server;
   private static ExecutorService executor;
   private static volatile boolean initialized = false;

   public static void initialize() {
      initialized = true;
      syncWithConfig();
   }

   public static void syncWithConfig() {
      if (initialized) {
         if (ClarityConfig.webGuiActive()) {
            start();
         } else {
            scheduleStopWhenDisabled();
         }
      }
   }

   public static boolean isRunning() {
      Object serverLock = SERVER_LOCK;
      synchronized (serverLock) {
         boolean isRunning;
         if (server != null) {
            isRunning = true;
         } else {
            isRunning = false;
         }

         return isRunning;
      }
   }

   public static void start() {
      Object serverLock = SERVER_LOCK;
      synchronized (serverLock) {
         if (server == null) {
            try {
               String bindAddress = "127.0.0.1";
               InetSocketAddress socketAddress = new InetSocketAddress(bindAddress, 7420);
               HttpServer server = HttpServer.create(socketAddress, 0);
               server.createContext("/", ClarityServer::handleRequest);
               executor = Executors.newCachedThreadPool(worker -> {
                  String workerThreadName = "clarity-web";
                  Thread workerThread = new Thread(worker, workerThreadName);
                  workerThread.setDaemon(true);
                  return workerThread;
               });
               server.setExecutor(executor);
               server.start();
               ClarityServer.server = server;
            } catch (IOException ignoredBindFailure) {
               scheduleRetry();
            }
         }
      }
   }

   private static void scheduleRetry() {
      Runnable retryTask = () -> {
         for (int retryAttempt = 0; retryAttempt < 10; retryAttempt++) {
            try {
               Thread.sleep(300L);
            } catch (InterruptedException ignoredRetryInterrupt) {
               return;
            }

            if (!ClarityConfig.webGuiActive() || isRunning()) {
               return;
            }

            Object serverLock = SERVER_LOCK;
            synchronized (serverLock) {
               if (server != null) {
                  return;
               }

               try {
                  String bindAddress = "127.0.0.1";
                  InetSocketAddress socketAddress = new InetSocketAddress(bindAddress, 7420);
                  HttpServer server = HttpServer.create(socketAddress, 0);
                  server.createContext("/", ClarityServer::handleRequest);
                  executor = Executors.newCachedThreadPool(worker -> {
                     String workerThreadName = "clarity-web";
                     Thread workerThread = new Thread(worker, workerThreadName);
                     workerThread.setDaemon(true);
                     return workerThread;
                  });
                  server.setExecutor(executor);
                  server.start();
                  ClarityServer.server = server;
               } catch (IOException ignoredRetryBindFailure) {
                  continue;
               }

               return;
            }
         }
      };
      String retryThreadName = "clarity-web-retry";
      Thread retryThread = new Thread(retryTask, retryThreadName);
      retryThread.setDaemon(true);
      retryThread.start();
   }

   private static void scheduleStopWhenDisabled() {
      if (isRunning()) {
         Runnable stopTask = () -> {
            try {
               Thread.sleep(250L);
            } catch (InterruptedException ignoredStopInterrupt) {
            }

            if (!ClarityConfig.webGuiActive()) {
               stop();
            }
         };
         String stopThreadName = "clarity-web-stop";
         Thread stopThread = new Thread(stopTask, stopThreadName);
         stopThread.setDaemon(true);
         stopThread.start();
      }
   }

   public static void stop() {
      Object serverLock = SERVER_LOCK;
      HttpServer server;
      ExecutorService executor;
      synchronized (serverLock) {
         server = ClarityServer.server;
         executor = ClarityServer.executor;
         ClarityServer.server = null;
         ClarityServer.executor = null;
      }

      if (server != null) {
         try {
            server.stop(0);
         } catch (Throwable ignoredServerStopFailure) {
         }
      }

      if (executor != null) {
         executor.shutdownNow();
      }
   }

   private static void handleRequest(HttpExchange exchange) throws IOException {
      if (!isAllowedRequest(exchange)) {
         try {
            exchange.getRequestBody().close();
         } catch (IOException ignoredRequestBodyCloseFailure) {
         }

         sendResponse(exchange, 403, "text/plain", "Forbidden");
         return;
      }

      if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
         long noContentLength = -1L;
         exchange.sendResponseHeaders(204, noContentLength);
         exchange.close();
      } else {
         String requestPath = exchange.getRequestURI().getPath();
         String requestMethod = exchange.getRequestMethod().toUpperCase();
         if (requestPath.equals("/status") && requestMethod.equals("GET")) {
            String guiName;
            if (ClarityConfig.webGuiActive()) {
               guiName = "Web";
            } else {
               guiName = "ClickGUI";
            }

            byte[] statusJsonBytes = ("{\"gui\":\"" + guiName + "\"}").getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().add("Content-Type", "application/json; charset=utf-8");
            exchange.getResponseHeaders().add("Cache-Control", "no-store");
            long statusJsonLength = statusJsonBytes.length;
            exchange.sendResponseHeaders(200, statusJsonLength);

            try (OutputStream statusResponseStream = exchange.getResponseBody()) {
               statusResponseStream.write(statusJsonBytes);
            }
         } else if ((requestPath.equals("/") || requestPath.equals("/index.html")) && requestMethod.equals("GET")) {
            exchange.getResponseHeaders().add("Cache-Control", "no-store, no-cache, must-revalidate");
            exchange.getResponseHeaders().add("Pragma", "no-cache");
            if (!ClarityConfig.webGuiActive()) {
               String disabledPageContentType = "text/html; charset=utf-8";
               String htmlContent = "<!doctype html><html><head><meta charset=\"utf-8\"><title>Clarity</title>\n<link rel=\"icon\" href=\"/icon.png\">\n<style>\n  html,body{height:100%;margin:0;background:#0b0e17;color:#ededf0;font:15px/1.6 system-ui,-apple-system,Segoe UI,sans-serif}\n  body{display:flex;align-items:center;justify-content:center}\n  .box{max-width:440px;padding:32px 36px;border:1px solid #2a3142;border-radius:16px;background:#161b26;text-align:center}\n  h1{font-size:19px;margin:0 0 10px}\n  p{color:#8b8b93;margin:0}\n  b{color:#ededf0}\n</style></head><body><div class=\"box\">\n  <h1>The web GUI is turned off</h1>\n  <p>Clarity is set to use the in-game <b>ClickGUI</b>, so only one menu edits your config at a time.<br><br>\n  To use this page, open the ClickGUI (Right Shift) &rarr; <b>GUI</b> &rarr; <b>Switch to the web GUI</b>.\n  This tab reloads by itself when you do.</p>\n</div><script>\n  setInterval(function(){fetch(\"/status\",{cache:\"no-store\"}).then(function(r){return r.json()})\n    .then(function(s){if(s&&s.gui===\"Web\")location.reload()}).catch(function(){})},1000);\n</script></body></html>\n";
               sendResponse(exchange, 200, disabledPageContentType, htmlContent);
            } else {
               sendResource(exchange, "assets/clarity/Clarity.html", "text/html; charset=utf-8");
            }
         } else if ((requestPath.equals("/favicon.ico") || requestPath.equals("/icon.png")) && requestMethod.equals("GET")) {
            sendResource(exchange, "assets/clarity/icon.png", "image/png");
         } else if (requestPath.startsWith("/fonts/") && requestMethod.equals("GET")) {
            String fontName = requestPath.substring("/fonts/".length());
            if (fontName.equals("Inter-Regular.ttf") || fontName.equals("Inter-Medium.ttf") || fontName.equals("Inter-SemiBold.ttf")) {
               sendResource(exchange, "assets/clarity/fonts/" + fontName, "font/ttf", "public, max-age=86400");
            } else {
               sendNotFound(exchange);
            }
         } else if (requestPath.startsWith("/capes/") && requestMethod.equals("GET")) {
            String capeName = requestPath.substring("/capes/".length());
            if (!capeName.contains("..") && !capeName.contains("/") && !capeName.contains("\\")) {
               sendResource(exchange, "assets/clarity/capes/" + capeName, "image/png");
            } else {
               String badRequestContentType = "text/plain";
               String badRequestMessage = "Bad request";
               sendResponse(exchange, 400, badRequestContentType, badRequestMessage);
            }
         } else if (requestPath.startsWith("/skins/") && requestMethod.equals("GET")) {
            String skinName = requestPath.substring("/skins/".length());
            if (!skinName.contains("..") && !skinName.contains("/") && !skinName.contains("\\")) {
               sendResource(exchange, "assets/clarity/skins/" + skinName, "image/png");
            } else {
               String badRequestContentType = "text/plain";
               String badRequestMessage = "Bad request";
               sendResponse(exchange, 400, badRequestContentType, badRequestMessage);
            }
         } else if (requestPath.startsWith("/backgrounds/") && requestMethod.equals("GET")) {
            String backgroundName = requestPath.substring("/backgrounds/".length());
            if (!backgroundName.contains("..") && !backgroundName.contains("/") && !backgroundName.contains("\\")) {
               String backgroundContentType;
               if (backgroundName.endsWith(".png")) {
                  backgroundContentType = "image/png";
               } else {
                  backgroundContentType = "image/jpeg";
               }

               String backgroundResourcePath = "assets/clarity/backgrounds/" + backgroundName;
               sendResource(exchange, backgroundResourcePath, backgroundContentType);
            } else {
               String badRequestContentType = "text/plain";
               String badRequestMessage = "Bad request";
               sendResponse(exchange, 400, badRequestContentType, badRequestMessage);
            }
         } else if (requestPath.equals("/currentserver") && requestMethod.equals("GET")) {
            String currentServerAddress = "";

            try {
               ServerData serverData = Minecraft.getInstance().getCurrentServer();
               if (serverData != null && serverData.ip != null && !serverData.ip.isEmpty()) {
                  currentServerAddress = serverData.ip;
               } else {
                  ClientPacketListener packetListener = Minecraft.getInstance().getConnection();
                  if (packetListener != null && packetListener.getConnection() != null && packetListener.getConnection().getRemoteAddress() instanceof InetSocketAddress remoteSocketAddress) {
                     currentServerAddress = remoteSocketAddress.getHostString() + ":" + remoteSocketAddress.getPort();
                  }
               }
            } catch (Throwable ignoredServerLookupFailure) {
            }

            byte[] currentServerJsonBytes = ("{\"ip\":\"" + escapeJsonString(currentServerAddress) + "\"}").getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().add("Content-Type", "application/json; charset=utf-8");
            exchange.getResponseHeaders().add("Cache-Control", "no-store");
            exchange.sendResponseHeaders(200, currentServerJsonBytes.length);

            try (OutputStream responseStream = exchange.getResponseBody()) {
               responseStream.write(currentServerJsonBytes);
            }
         } else if (requestPath.equals("/audiodevices") && requestMethod.equals("GET")) {
            String deviceJsonPrefix = "[";
            StringBuilder deviceBuilder = new StringBuilder(deviceJsonPrefix);
            StringBuilder deviceJsonBuilder = deviceBuilder;

            try {
               for (String deviceName : BeatAnalyzer.deviceNames()) {
                  if (deviceJsonBuilder.length() > 1) {
                     deviceJsonBuilder.append(',');
                  }

                  deviceJsonBuilder.append('"').append(escapeJsonString(deviceName)).append('"');
               }
            } catch (Throwable ignoredDeviceLookupFailure) {
            }

            deviceJsonBuilder.append(']');
            byte[] deviceJsonBytes = deviceJsonBuilder.toString().getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().add("Content-Type", "application/json; charset=utf-8");
            exchange.getResponseHeaders().add("Cache-Control", "no-store");
            exchange.sendResponseHeaders(200, deviceJsonBytes.length);

            try (OutputStream deviceResponseStream = exchange.getResponseBody()) {
               deviceResponseStream.write(deviceJsonBytes);
            }
         } else if (requestPath.equals("/servers") && requestMethod.equals("GET")) {
            String serverJsonPrefix = "[";
            StringBuilder serverBuilder = new StringBuilder(serverJsonPrefix);
            StringBuilder serverJsonBuilder = serverBuilder;

            try {
               Minecraft minecraftClient = Minecraft.getInstance();
               ServerList serverList = new ServerList(minecraftClient);
               ServerList savedServers = serverList;
               savedServers.load();

               for (byte serverIndex = 0; serverIndex < savedServers.size(); serverIndex += 1) {
                  ServerData savedServer = savedServers.get(serverIndex);
                  if (savedServer != null) {
                     if (serverJsonBuilder.length() > 1) {
                        serverJsonBuilder.append(',');
                     }

                     serverJsonBuilder.append("{\"name\":\"").append(escapeJsonString(savedServer.name)).append("\",\"ip\":\"").append(escapeJsonString(savedServer.ip)).append("\"}");
                  }
               }
            } catch (Throwable ignoredSavedServerLookupFailure) {
            }

            serverJsonBuilder.append(']');
            byte[] serverListJsonBytes = serverJsonBuilder.toString().getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().add("Content-Type", "application/json; charset=utf-8");
            exchange.getResponseHeaders().add("Cache-Control", "no-store");
            exchange.sendResponseHeaders(200, serverListJsonBytes.length);

            try (OutputStream serverResponseStream = exchange.getResponseBody()) {
               serverResponseStream.write(serverListJsonBytes);
            }
         } else if (requestPath.equals("/config") && requestMethod.equals("GET")) {
            byte[] configJsonBytes = ClarityConfig.getCurrentJson().getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().add("Content-Type", "application/json; charset=utf-8");
            exchange.getResponseHeaders().add("Cache-Control", "no-store");
            long configJsonLength = configJsonBytes.length;
            exchange.sendResponseHeaders(200, configJsonLength);

            try (OutputStream configResponseStream = exchange.getResponseBody()) {
               configResponseStream.write(configJsonBytes);
            }
         } else if (requestPath.equals("/config") && requestMethod.equals("POST")) {
            String contentLengthHeader = exchange.getRequestHeaders().getFirst("Content-Length");
            if (contentLengthHeader != null) {
               try {
                  if (Long.parseLong(contentLengthHeader) > MAX_CONFIG_BODY_BYTES) {
                     sendResponse(exchange, 413, "text/plain", "Request body too large");
                     return;
                  }
               } catch (NumberFormatException invalidLengthFailure) {
                  sendResponse(exchange, 400, "text/plain", "Bad request");
                  return;
               }
            }

            byte[] requestBody;
            try (InputStream requestBodyStream = exchange.getRequestBody()) {
               requestBody = requestBodyStream.readNBytes(MAX_CONFIG_BODY_BYTES + 1);
            }

            if (requestBody.length > MAX_CONFIG_BODY_BYTES) {
               sendResponse(exchange, 413, "text/plain", "Request body too large");
               return;
            }

            Charset requestCharset = StandardCharsets.UTF_8;
            String configJson = new String(requestBody, requestCharset);
            if (!ClarityConfig.webGuiActive()) {
               String lockedResponseContentType = "text/plain";
               String lockedResponseMessage = "Web GUI is locked: GUI is set to ClickGUI";
               sendResponse(exchange, 423, lockedResponseContentType, lockedResponseMessage);
            } else {
               ClarityConfig.update(configJson);
               String savedResponseContentType = "text/plain";
               String savedResponseMessage = "";
               sendResponse(exchange, 204, savedResponseContentType, savedResponseMessage);
            }
         } else {
            sendNotFound(exchange);
         }
      }
   }

   private static boolean isAllowedRequest(HttpExchange exchange) {
      java.util.List<String> hostHeaders = exchange.getRequestHeaders().get("Host");
      if (hostHeaders == null || hostHeaders.size() != 1 || !"localhost:7420".equalsIgnoreCase(hostHeaders.get(0))) {
         return false;
      }

      java.util.List<String> originHeaders = exchange.getRequestHeaders().get("Origin");
      if (originHeaders != null) {
         if (originHeaders.size() != 1 || !"http://localhost:7420".equals(originHeaders.get(0))) {
            return false;
         }

         exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "http://localhost:7420");
         exchange.getResponseHeaders().set("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
         exchange.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type");
         exchange.getResponseHeaders().set("Vary", "Origin");
      }

      return true;
   }

   private static String escapeJsonString(String value) {
      return value == null ? "" : value.replace("\\", "\\\\").replace("\"", "\\\"");
   }

   private static void sendResource(HttpExchange exchange, String resourcePath, String contentType) throws IOException {
      sendResource(exchange, resourcePath, contentType, "no-cache");
   }

   private static void sendResource(HttpExchange exchange, String resourcePath, String contentType, String cacheControl) throws IOException {
      try (InputStream resourceStream = ClarityServer.class.getClassLoader().getResourceAsStream(resourcePath)) {
         if (resourceStream == null) {
            sendNotFound(exchange);
            return;
         }

         byte[] resourceBytes = resourceStream.readAllBytes();
         exchange.getResponseHeaders().add("Content-Type", contentType);
         exchange.getResponseHeaders().add("Cache-Control", cacheControl);
         if (contentType.equals("font/ttf")) {
            exchange.getResponseHeaders().set("X-Content-Type-Options", "nosniff");
         }
         long contentLength = resourceBytes.length;
         exchange.sendResponseHeaders(200, contentLength);

         try (OutputStream responseStream = exchange.getResponseBody()) {
            responseStream.write(resourceBytes);
         }
      }
   }

   private static void sendResponse(HttpExchange exchange, int statusCode, String contentType, String body) throws IOException {
      byte[] bodyBytes = body.getBytes(StandardCharsets.UTF_8);
      exchange.getResponseHeaders().add("Content-Type", contentType);
      long responseLength;
      if (bodyBytes.length > 0) {
         responseLength = bodyBytes.length;
      } else {
         responseLength = -1L;
      }

      exchange.sendResponseHeaders(statusCode, responseLength);
      if (bodyBytes.length > 0) {
         try (OutputStream responseStream = exchange.getResponseBody()) {
            responseStream.write(bodyBytes);
         }
      } else {
         exchange.close();
      }
   }

   private static void sendNotFound(HttpExchange exchange) throws IOException {
      String contentType = "text/plain";
      String message = "Not found";
      sendResponse(exchange, 404, contentType, message);
   }

   static {
      Object serverLock = new Object();
      SERVER_LOCK = serverLock;
   }
}
