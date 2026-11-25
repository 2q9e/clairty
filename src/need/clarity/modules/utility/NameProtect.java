package need.clarity.modules.utility;

import java.util.ArrayList;
import java.util.List;
import need.clarity.api.Hooks;
import need.clarity.modules.ModuleBase;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentContents;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.contents.PlainTextContents.LiteralContents;
import net.minecraft.network.chat.contents.TranslatableContents;

public class NameProtect extends ModuleBase {
   private static NameProtect instance;

   public NameProtect() {
      super("Name Protect", "Utility");
      instance = this;
      Hooks.bool0("NameProtect.enabled", () -> instance != null && instance.isEnabled());
      Hooks.obj1("NameProtect.replaceInTree", component -> replaceInComponentTree((Component)component));
      Hooks.obj1("NameProtect.maybeReplace", text -> replaceCurrentPlayerName((String)text));
      Hooks.obj0("NameProtect.spoofName", () -> instance == null ? "" : instance.getSpoofName());
   }

   public static NameProtect getInstance() {
      return instance;
   }

   public String getSpoofName() {
      String spoofName = this.getSetting("Spoof Name", "Player");
      return spoofName != null && !spoofName.isBlank() ? spoofName : "Player";
   }

   private static String getCurrentPlayerName() {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.player != null) {
         return minecraft.player.getGameProfile().name();
      }

      return minecraft.getUser() != null ? minecraft.getUser().getName() : null;
   }

   public static boolean isCurrentPlayerName(String candidate) {
      if (candidate == null) {
         return false;
      }

      String currentPlayerName = getCurrentPlayerName();
      return currentPlayerName != null && candidate.equals(currentPlayerName);
   }

   public static String replaceCurrentPlayerName(String text) {
      if (text == null) {
         return null;
      }

      String currentPlayerName = getCurrentPlayerName();
      if (currentPlayerName == null || !text.contains(currentPlayerName)) {
         return text;
      }

      NameProtect nameProtect = instance;
      String replacement = nameProtect != null && nameProtect.isEnabled()
         ? nameProtect.getSpoofName()
         : currentPlayerName;
      return text.replace(currentPlayerName, replacement);
   }

   public static Component replaceInComponentTree(Component component) {
      if (component == null) {
         return null;
      }

      NameProtect nameProtect = instance;
      if (nameProtect == null || !nameProtect.isEnabled()) {
         return component;
      }

      String currentPlayerName = getCurrentPlayerName();
      if (currentPlayerName == null) {
         return component;
      }

      return replaceNamesRecursively(component, currentPlayerName, nameProtect.getSpoofName());
   }

   private static Component replaceNamesRecursively(Component component, String playerName, String replacementName) {
      ComponentContents originalContents = component.getContents();
      ComponentContents rewrittenContents = originalContents;
      List<Component> originalSiblings = component.getSiblings();
      List<Component> rewrittenSiblings = originalSiblings;
      boolean changed = false;

      if (originalContents instanceof LiteralContents literalContents) {
         String literalText = literalContents.text();
         if (literalText.contains(playerName)) {
            rewrittenContents = new LiteralContents(literalText.replace(playerName, replacementName));
            changed = true;
         }
      } else if (originalContents instanceof TranslatableContents translatableContents) {
         Object[] originalArguments = translatableContents.getArgs();
         Object[] rewrittenArguments = null;

         for (int index = 0; index < originalArguments.length; index++) {
            Object argument = originalArguments[index];
            if (argument instanceof Component argumentComponent) {
               Component rewrittenComponent = replaceNamesRecursively(argumentComponent, playerName, replacementName);
               if (rewrittenComponent != argumentComponent) {
                  if (rewrittenArguments == null) {
                     rewrittenArguments = originalArguments.clone();
                  }
                  rewrittenArguments[index] = rewrittenComponent;
                  changed = true;
               }
            } else if (argument instanceof String argumentText && argumentText.contains(playerName)) {
               if (rewrittenArguments == null) {
                  rewrittenArguments = originalArguments.clone();
               }
               rewrittenArguments[index] = argumentText.replace(playerName, replacementName);
               changed = true;
            }
         }

         if (rewrittenArguments != null) {
            rewrittenContents = new TranslatableContents(
               translatableContents.getKey(),
               translatableContents.getFallback(),
               rewrittenArguments
            );
         }
      } else {
         String flattenedText = component.getString();
         if (flattenedText != null && flattenedText.contains(playerName)) {
            rewrittenContents = new LiteralContents(flattenedText.replace(playerName, replacementName));
            rewrittenSiblings = List.of();
            changed = true;
         }
      }

      if (!rewrittenSiblings.isEmpty()) {
         ArrayList<Component> copiedSiblings = null;
         for (int index = 0; index < rewrittenSiblings.size(); index++) {
            Component sibling = rewrittenSiblings.get(index);
            Component rewrittenSibling = replaceNamesRecursively(sibling, playerName, replacementName);
            if (rewrittenSibling != sibling) {
               if (copiedSiblings == null) {
                  copiedSiblings = new ArrayList<>(rewrittenSiblings);
               }
               copiedSiblings.set(index, rewrittenSibling);
               changed = true;
            }
         }

         if (copiedSiblings != null) {
            rewrittenSiblings = copiedSiblings;
         }
      }

      if (!changed) {
         return component;
      }

      MutableComponent rewrittenComponent = MutableComponent.create(rewrittenContents).withStyle(component.getStyle());
      for (Component sibling : rewrittenSiblings) {
         rewrittenComponent.append(sibling);
      }
      return rewrittenComponent;
   }
}
