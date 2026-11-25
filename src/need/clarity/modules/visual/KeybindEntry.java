package need.clarity.modules.visual;

public final class KeybindEntry {
   public final String moduleName;
   public final String key;
   public final String mode;
   public final boolean enabled;

   KeybindEntry(String moduleName, String key, String mode, boolean enabled) {
      this.moduleName = moduleName;
      this.key = key;
      this.mode = mode;
      this.enabled = enabled;
   }
}
