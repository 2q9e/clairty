package need.clarity.clickgui;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

public interface GuiStore {
   boolean isEnabled(String moduleName);

   void setEnabled(String moduleName, boolean enabled);

   Object value(String moduleName, String settingName);

   void setValue(String moduleName, String settingName, Object value);

   void resetModule(String moduleName);

   String bind(String moduleName);

   String bindMode(String moduleName);

   void setBind(String moduleName, String keyBinding, String bindMode);

   Object gui(String settingName);

   void setGui(String settingName, Object value);

   Map<String, String> theme();

   String themeName();

   void applyTheme(String themeName, List<String> themeColors);

   boolean themeColorsEnabled();

   void setThemeColorsEnabled(boolean enabled);

   List<String> profiles();

   String activeProfile();

   void loadProfile(String profileName);

   void saveProfile(String profileName);

   void deleteProfile(String profileName);

   List<String> bindSets();

   void loadBindSet(String bindSetName);

   void saveBindSet(String bindSetName);

   void deleteBindSet(String bindSetName);

   Map<String, String> serverProfiles();

   void mapServer(String serverAddress, String profileName);

   void unmapServer(String serverAddress);

   String currentServer();

   List<String> customSkins();

   List<String> customCapes();

   String exportProfile(String profileName);

   String importProfile(Path filePath, boolean loadAfterImport);

   List<Path> configFiles();

   void openConfigFolder(Consumer<Boolean> openedCallback);

   String configFolderPath();

   void setClipboard(String text);

   boolean pickConfigFile(Consumer<Path> fileConsumer);

   boolean webMode();

   void switchToWebGui();

   void openWebGui();

   String clipboard();
}
