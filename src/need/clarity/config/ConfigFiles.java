package need.clarity.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.awt.Desktop;
import java.awt.GraphicsEnvironment;
import java.io.IOException;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import java.util.stream.Stream;

import javax.swing.JFileChooser;
import javax.swing.SwingUtilities;
import javax.swing.filechooser.FileNameExtensionFilter;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;

/** Local file helpers for exporting and importing Clarity profiles. */
public final class ConfigFiles {
   private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
   private static final String WEB_GUI_URL = "http://localhost:7420/";
   public static final Path NO_DIALOG = Path.of("__clarity_no_dialog__");

   private ConfigFiles() {
   }

   public static Path dir() {
      Path dir = FabricLoader.getInstance().getGameDir().resolve("clarity").resolve("configs");
      try {
         Files.createDirectories(dir);
      } catch (IOException exception) {
         throw new IllegalStateException("Could not create the Clarity configs directory", exception);
      }
      return dir;
   }

   public static String fileName(String name) {
      String safeName = name == null ? "" : name.trim();
      safeName = safeName.replaceAll("[^A-Za-z0-9._ -]", "_").replaceAll("[. ]+$", "");
      if (safeName.isEmpty()) {
         safeName = "profile";
      }
      return safeName + ".json";
   }

   public static Path export(String name, JsonObject snapshot) {
      if (snapshot == null) {
         throw new IllegalArgumentException("Profile data is missing");
      }

      JsonObject file = new JsonObject();
      file.addProperty("name", name == null ? "profile" : name);
      file.add("data", snapshot.deepCopy());
      Path output = dir().resolve(fileName(name));
      try {
         Files.writeString(output, GSON.toJson(file), StandardCharsets.UTF_8);
      } catch (IOException exception) {
         throw new IllegalStateException("Could not export the profile", exception);
      }
      return output;
   }

   public static List<Path> list() {
      try (Stream<Path> files = Files.list(dir())) {
         return files
            .filter(Files::isRegularFile)
            .filter(path -> path.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".json"))
            .sorted(Comparator.comparing(ConfigFiles::modifiedTime).reversed())
            .toList();
      } catch (IOException exception) {
         return List.of();
      }
   }

   public static ConfigFiles.Imported read(Path path) {
      if (path == null) {
         throw new IllegalArgumentException("No config file was selected");
      }

      final JsonElement parsed;
      try {
         parsed = JsonParser.parseString(Files.readString(path, StandardCharsets.UTF_8));
      } catch (IOException | RuntimeException exception) {
         throw new IllegalArgumentException("Not a valid JSON file", exception);
      }
      if (parsed == null || !parsed.isJsonObject()) {
         throw new IllegalArgumentException("Not a Clarity config");
      }

      JsonObject root = parsed.getAsJsonObject();
      if (root.has("binds")) {
         throw new IllegalArgumentException("That's a bind set file, not a profile");
      }

      String name = stringValue(root.get("name"));
      if (name == null || name.isBlank()) {
         name = path.getFileName().toString();
         if (name.toLowerCase(Locale.ROOT).endsWith(".json")) {
            name = name.substring(0, name.length() - 5);
         }
      }

      JsonElement data = root.get("data");
      JsonObject snapshot;
      if (data != null) {
         if (!data.isJsonObject()) {
            throw new IllegalArgumentException("Not a Clarity config");
         }
         snapshot = data.getAsJsonObject().deepCopy();
      } else {
         snapshot = root.deepCopy();
      }

      boolean hasModuleSettings = snapshot.keySet().stream().anyMatch(key -> !key.startsWith("__"));
      if (!hasModuleSettings) {
         throw new IllegalArgumentException("No module settings in that file");
      }
      LegacyConfigMigration.migrateChinaHat(snapshot, false);
      ConfigSchema.normalizeSnapshot(snapshot);
      return new ConfigFiles.Imported(name, snapshot);
   }

   public static String uniqueName(Collection<String> existing, String name) {
      String base = name == null || name.isBlank() ? "profile" : name.trim();
      if (existing == null || !existing.contains(base)) {
         return base;
      }

      for (int suffix = 1; ; suffix++) {
         String candidate = base + " (" + suffix + ")";
         if (!existing.contains(candidate)) {
            return candidate;
         }
      }
   }

   public static void openFolder(Consumer<Boolean> callback) {
      Path folder;
      try {
         folder = dir().toAbsolutePath().normalize();
      } catch (Throwable exception) {
         dispatch(() -> callback.accept(false));
         return;
      }

      Thread thread = new Thread(() -> {
         boolean opened = openPath(folder);
         dispatch(() -> callback.accept(opened));
      }, "clarity-open-folder");
      thread.setDaemon(true);
      thread.start();
   }

   public static void openUrl(String url) {
      if (!isWebGuiUrl(url)) {
         return;
      }

      Thread thread = new Thread(() -> openUri(WEB_GUI_URL), "clarity-open-url");
      thread.setDaemon(true);
      thread.start();
   }

   private static boolean isWebGuiUrl(String value) {
      if (value == null || value.isBlank()) {
         return false;
      }

      try {
         URI uri = URI.create(value);
         return "http".equalsIgnoreCase(uri.getScheme())
            && "localhost".equalsIgnoreCase(uri.getHost())
            && uri.getPort() == 7420
            && "/".equals(uri.getPath())
            && uri.getRawUserInfo() == null
            && uri.getRawQuery() == null
            && uri.getRawFragment() == null;
      } catch (IllegalArgumentException exception) {
         return false;
      }
   }

   public static boolean pickFile(Consumer<Path> callback) {
      if (GraphicsEnvironment.isHeadless()) {
         return false;
      }

      try {
         SwingUtilities.invokeLater(() -> {
            Path selected = null;
            try {
               JFileChooser chooser = new JFileChooser(dir().toFile());
               chooser.setDialogTitle("Clarity config (*.json)");
               chooser.setFileFilter(new FileNameExtensionFilter("Clarity config (*.json)", "json"));
               if (chooser.showOpenDialog(null) == JFileChooser.APPROVE_OPTION) {
                  selected = chooser.getSelectedFile().toPath();
               }
            } catch (Throwable ignored) {
            }

            Path result = selected;
            dispatch(() -> callback.accept(result));
         });
         return true;
      } catch (Throwable ignored) {
         return false;
      }
   }

   private static FileTime modifiedTime(Path path) {
      try {
         return Files.getLastModifiedTime(path);
      } catch (IOException exception) {
         return FileTime.fromMillis(0L);
      }
   }

   private static String stringValue(JsonElement element) {
      return element != null && element.isJsonPrimitive() ? element.getAsString() : null;
   }

   private static boolean openPath(Path path) {
      try {
         if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.OPEN)) {
            Desktop.getDesktop().open(path.toFile());
            return true;
         }
      } catch (Throwable ignored) {
      }
      return runOpenCommand(path.toString(), false);
   }

   private static boolean openUri(String value) {
      if (value == null || value.isBlank()) {
         return false;
      }
      try {
         URI uri = URI.create(value);
         if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
            Desktop.getDesktop().browse(uri);
            return true;
         }
      } catch (Throwable ignored) {
      }
      return runOpenCommand(value, true);
   }

   private static boolean runOpenCommand(String target, boolean uri) {
      String os = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
      List<String> command = new ArrayList<>();
      if (os.contains("win")) {
         command.add(uri ? "rundll32" : "explorer.exe");
         if (uri) {
            command.add("url.dll,FileProtocolHandler");
         }
      } else if (os.contains("mac")) {
         command.add("open");
      } else {
         command.add("xdg-open");
      }
      command.add(target);
      try {
         new ProcessBuilder(command).redirectOutput(ProcessBuilder.Redirect.DISCARD)
            .redirectError(ProcessBuilder.Redirect.DISCARD).start();
         return true;
      } catch (IOException exception) {
         return false;
      }
   }

   private static void dispatch(Runnable task) {
      try {
         Minecraft.getInstance().execute(task);
      } catch (Throwable ignored) {
         task.run();
      }
   }

   public record Imported(String name, JsonObject snapshot) {
   }
}
