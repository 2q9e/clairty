package need.clarity.modules.visual;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import need.clarity.config.ClarityConfig;
import need.clarity.modules.ModuleBase;
import need.clarity.modules.ModuleRegistry;
import need.clarity.util.ThemeColors;

public class KeybindList extends ModuleBase {
   public static KeybindList instance;

   public KeybindList() {
      super("Keybind List", "Visual");
      instance = this;
   }

   public String getAnchor() {
      return this.getSetting("Anchor", "Top Left");
   }

   public int getXOffset() {
      return this.getSetting("X Offset", 12);
   }

   public int getYOffset() {
      return this.getSetting("Y Offset", 48);
   }

   public float getScale() {
      return Math.max(0.5F, Math.min(2.0F, this.getSetting("Scale", 1.0F)));
   }

   public float getOpacity() {
      return Math.max(0.1F, Math.min(1.0F, this.getSetting("Opacity", 1.0F)));
   }

   public float getTextSize() {
      return Math.max(8.0F, Math.min(18.0F, this.getSetting("Text Size", 12.0F)));
   }

   public float getRowHeight() {
      return Math.max(12.0F, this.getSetting("Row Height", 20.0F));
   }

   public float getRowGap() {
      return Math.max(0.0F, this.getSetting("Row Gap", 0.0F));
   }

   public float getPadding() {
      return Math.max(2.0F, this.getSetting("Padding", 10.0F));
   }

   public float getMinWidth() {
      return Math.max(0.0F, this.getSetting("Min Width", 0.0F));
   }

   public float getCornerRadius() {
      return Math.max(0.0F, this.getSetting("Corner Radius", 8.0F));
   }

   public String getSortMode() {
      return this.getSetting("Sort", "Name");
   }

   public boolean isOnlyEnabled() {
      return this.getSetting("Only Enabled", false);
   }

   public int getMaxRows() {
      int configuredMaximum = this.getSetting("Max Rows", 20);
      return Math.max(1, configuredMaximum);
   }

   public boolean isTitleVisible() {
      return this.getSetting("Show Title", true);
   }

   public String getTitleText() {
      return this.getSetting("Title Text", "Keybinds");
   }

   public boolean isTitleDividerVisible() {
      return this.getSetting("Title Divider", true);
   }

   public String getKeyStyle() {
      return this.getSetting("Key Style", "Pill");
   }

   public boolean isUppercaseKeys() {
      return this.getSetting("Uppercase Keys", true);
   }

   public String getKeyAlignment() {
      return this.getSetting("Key Align", "Right");
   }

   public boolean isModeVisible() {
      return this.getSetting("Show Mode", false);
   }

   public boolean isStateDotVisible() {
      return this.getSetting("State Dot", true);
   }

   public boolean isRowHighlightEnabled() {
      return this.getSetting("Row Highlight", false);
   }

   public boolean isDisabledEntriesDimmed() {
      return this.getSetting("Dim Disabled", true);
   }

   public boolean isBackgroundEnabled() {
      return this.getSetting("Background", true);
   }

   public float getBackgroundOpacity() {
      return Math.max(0.0F, Math.min(1.0F, this.getSetting("Background Opacity", 0.92F)));
   }

   public boolean isBorderEnabled() {
      return this.getSetting("Border", true);
   }

   public boolean isHighlightEnabled() {
      return this.getSetting("Highlight", true);
   }

   public boolean isBlurEnabled() {
      return this.getSetting("Blur", false);
   }

   public int getBlurStrength() {
      int configuredStrength = this.getSetting("Blur Strength", 2);
      int cappedStrength = Math.min(4, configuredStrength);
      return Math.max(1, cappedStrength);
   }

   public float getBlurTint() {
      return Math.max(0.0F, Math.min(1.0F, this.getSetting("Blur Tint", 0.45F)));
   }

   public boolean isThemeColorsEnabled() {
      return this.getSetting("Theme Colors", true);
   }

   public int getNameColor() {
      return ThemeColors.resolveRgb(this.getSetting("Name Color", ""), -1184272, false) & 16777215;
   }

   public int getKeyColor() {
      return ThemeColors.resolveRgb(this.getSetting("Key Color", ""), -8740105, false) & 16777215;
   }

   public int getBackgroundColor() {
      return ThemeColors.resolveRgb(this.getSetting("Background Color", ""), -15328474, false) & 16777215;
   }

   public int getEnabledColor() {
      return ThemeColors.resolveRgb(this.getSetting("Enabled Color", ""), -12845218, false) & 16777215;
   }

   public int getDisabledColor() {
      return ThemeColors.resolveRgb(this.getSetting("Disabled Color", ""), -50373, false) & 16777215;
   }

   public List<KeybindEntry> getPreviewEntries() {
      ArrayList<KeybindEntry> previewEntries = new ArrayList<>();
      previewEntries.add(new KeybindEntry("Kill Aura", "R", "toggle", true));
      previewEntries.add(new KeybindEntry("Sprint", "G", "toggle", true));
      previewEntries.add(new KeybindEntry("Zoom", "C", "hold", false));
      return previewEntries;
   }

   public List<KeybindEntry> getEntries() {
      Map<String, String> configuredKeybinds = ClarityConfig.getKeybinds();
      boolean onlyEnabled = this.isOnlyEnabled();
      ArrayList<KeybindEntry> entries = new ArrayList<>();

      for (Entry<String, String> configuredKeybind : configuredKeybinds.entrySet()) {
         String moduleName = configuredKeybind.getKey();
         ModuleBase module = ModuleRegistry.get(moduleName);
         boolean enabled;
         if (module != null) {
            enabled = module.isEnabled();
         } else {
            enabled = ClarityConfig.isEnabled(moduleName);
         }

         if (!onlyEnabled || enabled) {
            entries.add(new KeybindEntry(moduleName, configuredKeybind.getValue(), readBindMode(moduleName), enabled));
         }
      }

      Comparator<KeybindEntry> byName = (first, second) -> first.moduleName.compareToIgnoreCase(second.moduleName);
      switch (this.getSortMode()) {
         case "Key" -> entries.sort(
            Comparator.comparing((KeybindEntry entry) -> entry.key, String.CASE_INSENSITIVE_ORDER)
               .thenComparing(entry -> entry.moduleName, String.CASE_INSENSITIVE_ORDER)
         );
         case "Length" -> entries.sort(
            Comparator.comparingInt((KeybindEntry entry) -> entry.moduleName.length())
               .reversed()
               .thenComparing(entry -> entry.moduleName, String.CASE_INSENSITIVE_ORDER)
         );
         case "Enabled First" -> entries.sort(
            Comparator.comparing((KeybindEntry entry) -> entry.enabled)
               .reversed()
               .thenComparing(entry -> entry.moduleName, String.CASE_INSENSITIVE_ORDER)
         );
         default -> entries.sort(byName);
      }

      int maxRows = this.getMaxRows();
      if (entries.size() > maxRows) {
         return new ArrayList<>(entries.subList(0, maxRows));
      }

      return entries;
   }

   private static String readBindMode(String moduleName) {
      try {
         JsonObject moduleConfig = ClarityConfig.getCurrent().getAsJsonObject(moduleName);
         if (moduleConfig == null) {
            return "toggle";
         }

         JsonElement bindMode = moduleConfig.get("bindMode");
         if (bindMode != null && bindMode.isJsonPrimitive()) {
            return bindMode.getAsString().toLowerCase(Locale.ROOT);
         }
      } catch (Exception ignored) {
      }

      return "toggle";
   }
}
