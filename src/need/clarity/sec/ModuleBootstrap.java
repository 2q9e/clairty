package need.clarity.sec;

import java.io.IOException;
import java.lang.reflect.Modifier;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.security.CodeSource;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.stream.Stream;
import need.clarity.modules.ModuleBase;

/** Discovers module classes from this mod's own code source only. */
public final class ModuleBootstrap {
   private static final String MODULE_PREFIX = "need.clarity.modules.";
   private static final System.Logger LOGGER = System.getLogger(ModuleBootstrap.class.getName());

   private ModuleBootstrap() {
   }

   /**
    * Instantiate concrete top-level modules bundled with this mod. No module
    * manifest, network loader, or external class source is consulted.
    *
    * @return the number of modules successfully constructed
    */
   public static int loadLocalModules() {
      List<String> classNames = discoverOwnClasses();
      classNames.removeIf(name -> !isModuleCandidate(name));
      classNames.sort((left, right) -> {
         int priorityOrder = Integer.compare(priority(left), priority(right));
         return priorityOrder != 0 ? priorityOrder : left.compareTo(right);
      });

      int loaded = 0;
      ClassLoader classLoader = ModuleBootstrap.class.getClassLoader();
      for (String className : classNames) {
         try {
            Class<?> moduleClass = Class.forName(className, false, classLoader);
            if (!belongsToOwnCodeSource(moduleClass)
               || !ModuleBase.class.isAssignableFrom(moduleClass)
               || Modifier.isAbstract(moduleClass.getModifiers())) {
               continue;
            }

            moduleClass.getDeclaredConstructor().newInstance();
            loaded++;
         } catch (Throwable failure) {
            LOGGER.log(System.Logger.Level.WARNING, "Skipping local module " + className + ": " + failure);
         }
      }

      return loaded;
   }

   private static List<String> discoverOwnClasses() {
      CodeSource codeSource = ModuleBootstrap.class.getProtectionDomain().getCodeSource();
      if (codeSource == null || codeSource.getLocation() == null) {
         return new ArrayList<>();
      }

      try {
         Path location = Path.of(codeSource.getLocation().toURI());
         if (Files.isDirectory(location)) {
            try (Stream<Path> paths = Files.walk(location)) {
               return new ArrayList<>(paths
                  .filter(path -> Files.isRegularFile(path, LinkOption.NOFOLLOW_LINKS))
                  .map(location::relativize)
                  .map(Path::toString)
                  .filter(path -> path.endsWith(".class"))
                  .map(ModuleBootstrap::toClassName)
                  .toList());
            }
         }

         if (Files.isRegularFile(location) && location.getFileName().toString().endsWith(".jar")) {
            return readJarClasses(location);
         }
      } catch (IOException | URISyntaxException | SecurityException failure) {
         LOGGER.log(System.Logger.Level.WARNING, "Could not scan this mod's local code source: " + failure);
      }

      return new ArrayList<>();
   }

   private static List<String> readJarClasses(Path jarPath) throws IOException {
      List<String> classNames = new ArrayList<>();
      try (ZipFile jar = new ZipFile(jarPath.toFile())) {
         Enumeration<? extends ZipEntry> entries = jar.entries();
         while (entries.hasMoreElements()) {
            String entryName = entries.nextElement().getName();
            if (entryName.endsWith(".class")) {
               classNames.add(toClassName(entryName));
            }
         }
      }
      return classNames;
   }

   private static String toClassName(Path path) {
      return toClassName(path.toString());
   }

   private static String toClassName(String path) {
      return path.substring(0, path.length() - ".class".length())
         .replace('\\', '.')
         .replace('/', '.')
         .replace(java.io.File.separatorChar, '.');
   }

   private static boolean isModuleCandidate(String className) {
      return className.startsWith(MODULE_PREFIX)
         && !className.equals("need.clarity.modules.ModuleBase")
         && !className.equals("need.clarity.modules.ModuleRegistry")
         && !className.contains("$")
         && !className.contains(".cosmetics.");
   }

   private static int priority(String className) {
      return className.equals("need.clarity.modules.utility.Overtick") ? 0 : 1;
   }

   private static boolean belongsToOwnCodeSource(Class<?> candidate) {
      CodeSource ownCodeSource = ModuleBootstrap.class.getProtectionDomain().getCodeSource();
      CodeSource candidateCodeSource = candidate.getProtectionDomain().getCodeSource();
      return ownCodeSource != null
         && candidateCodeSource != null
         && ownCodeSource.getLocation().toExternalForm().equals(candidateCodeSource.getLocation().toExternalForm());
   }
}
