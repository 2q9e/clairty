package need.clarity.modules.visual;

import java.util.ArrayList;
import java.util.List;
import need.clarity.api.Hooks;
import need.clarity.modules.ModuleBase;
import need.clarity.util.ThemeColors;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvent;

public class Notifications extends ModuleBase {
   public static Notifications instance;
   private static final List<NotificationEntry> entries = new ArrayList<>();

   public Notifications() {
      super("Notifications", "Visual");
      instance = this;
      Hooks.act1("Notifications.moduleToggled", event -> {
         Object[] arguments = (Object[])event;
         onModuleToggled((String)arguments[0], (Boolean)arguments[1]);
      });
   }

   public long durationMillis() {
      return (long)(Math.max(0.5F, this.getSetting("Duration", 3.0F)) * 1000.0F);
   }

   public String position() {
      return this.getSetting("Position", "Bottom Right");
   }

   public int xOffset() {
      return this.getSetting("X Offset", 12);
   }

   public int yOffset() {
      return this.getSetting("Y Offset", 12);
   }

   public float scale() {
      return Math.max(0.5F, Math.min(2.0F, this.getSetting("Scale", 1.0F)));
   }

   public float opacity() {
      return Math.max(0.1F, Math.min(1.0F, this.getSetting("Opacity", 1.0F)));
   }

   public int maxVisible() {
      return Math.max(1, Math.min(10, this.getSetting("Max Visible", 6)));
   }

   public String animation() {
      return this.getSetting("Animation", "Slide");
   }

   public boolean showEnabled() {
      return this.getSetting("Show Enabled", true);
   }

   public boolean showDisabled() {
      return this.getSetting("Show Disabled", true);
   }

   public boolean compact() {
      return this.getSetting("Compact", false);
   }

   public String enabledSound() {
      return this.getSetting("Enabled Sound", "None");
   }

   public String disabledSound() {
      return this.getSetting("Disabled Sound", "None");
   }

   public float volume() {
      return Math.max(0.0F, Math.min(2.0F, this.getSetting("Volume", 1.0F)));
   }

   public float pitch() {
      return Math.max(0.5F, Math.min(2.0F, this.getSetting("Pitch", 1.0F)));
   }

   public String style() {
      return this.getSetting("Style", "Modern");
   }

   public int blurStrength() {
      return Math.max(1, Math.min(4, this.getSetting("Blur Strength", 2)));
   }

   public float blurTint() {
      return Math.max(0.0F, Math.min(0.9F, this.getSetting("Blur Tint", 0.35F)));
   }

   public boolean showStatusBar() {
      return this.getSetting("Status Bar", true);
   }

   public boolean showProgressBar() {
      return this.getSetting("Progress Bar", false);
   }

   public boolean useThemeColors() {
      return this.getSetting("Theme Colors", false);
   }

   public int enabledColor() {
      return ThemeColors.resolveRgb(this.getSetting("Enabled Color", ""), -12845218, false) & 0xFFFFFF;
   }

   public int disabledColor() {
      return ThemeColors.resolveRgb(this.getSetting("Disabled Color", ""), -50373, true) & 0xFFFFFF;
   }

   @Override
   public void onDisable() {
      synchronized (entries) {
         entries.clear();
      }
   }

   private static void onModuleToggled(String moduleName, boolean enabled) {
      Notifications notifications = instance;
      if (notifications == null || !notifications.isEnabled()) {
         return;
      }

      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft == null || minecraft.player == null) {
         return;
      }
      if (enabled && !notifications.showEnabled() || !enabled && !notifications.showDisabled()) {
         return;
      }

      show(moduleName, enabled ? "Enabled" : "Disabled", enabled);
   }

   public static void show(String title, String status, boolean enabled) {
      Notifications notifications = instance;
      if (notifications == null || !notifications.isEnabled()) {
         return;
      }

      NotificationEntry entry = new NotificationEntry(title, status, enabled, notifications.durationMillis());
      notifications.playNotificationSound(enabled);
      synchronized (entries) {
         entries.removeIf(existing -> existing.title.equals(title));
         entries.add(entry);
         while (entries.size() > notifications.maxVisible()) {
            entries.remove(0);
         }
      }
   }

   private void playNotificationSound(boolean enabled) {
      String soundName = enabled ? this.enabledSound() : this.disabledSound();
      if (soundName == null || "None".equals(soundName)) {
         return;
      }

      SoundEvent sound = HitSounds.getSoundEvent(soundName);
      float volume = this.volume();
      float pitch = this.pitch();
      if (sound != null && volume > 0.0F) {
         Minecraft minecraft = Minecraft.getInstance();
         if (minecraft != null) {
            minecraft.execute(() -> minecraft.getSoundManager().play(SimpleSoundInstance.forUI(sound, pitch, volume)));
         }
      }
   }

   public static List<NotificationEntry> activeEntries() {
      long currentTimeMillis = System.currentTimeMillis();
      synchronized (entries) {
         entries.removeIf(entry -> currentTimeMillis - entry.createdAtMillis > entry.durationMillis);
         return new ArrayList<>(entries);
      }
   }

   public static List<NotificationEntry> previewEntries() {
      Notifications notifications = instance;
      int visibleCount = notifications != null ? notifications.maxVisible() : 3;
      int previewCount = Math.min(3, visibleCount);
      long createdAtMillis = System.currentTimeMillis() - 1000L;
      String[] moduleNames = {"Kill Aura", "Reach", "Sprint"};
      ArrayList<NotificationEntry> previews = new ArrayList<>(previewCount);

      for (int index = 0; index < previewCount; index++) {
         boolean enabled = index % 2 == 0;
         String status = enabled ? "Enabled" : "Disabled";
         previews.add(new NotificationEntry(moduleNames[index], status, enabled, createdAtMillis, 3_600_000L));
      }
      return previews;
   }

   public static boolean shouldRenderBlur() {
      Notifications notifications = instance;
      return notifications != null && notifications.isEnabled() && "Blur".equals(notifications.style()) && !activeEntries().isEmpty();
   }

   public static boolean hasActiveNotifications() {
      Notifications notifications = instance;
      return notifications != null && notifications.isEnabled() && !activeEntries().isEmpty();
   }
}
