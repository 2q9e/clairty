package need.clarity.modules.utility;

import java.util.ArrayList;
import java.util.List;
import need.clarity.api.Hooks;
import need.clarity.modules.ModuleBase;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentContents;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.network.chat.contents.PlainTextContents.LiteralContents;

public class NameProtect extends ModuleBase {
   private static NameProtect a;

   public NameProtect() {
      super("Name Protect", "Utility");
      a = this;
      Hooks.bool0("NameProtect.enabled", () -> {
         boolean var3;
         if (a != null && a.isEnabled()) {
            var3 = true;
         } else {
            var3 = false;
         }

         return var3;
      });
      Hooks.obj1("NameProtect.replaceInTree", var0 -> a((Component)var0));
      Hooks.obj1("NameProtect.maybeReplace", var0 -> b((String)var0));
      Hooks.obj0("NameProtect.spoofName", () -> {
         String var2;
         if (a != null) {
            var2 = a.b();
         } else {
            var2 = "";
         }

         return var2;
      });
   }

   public static NameProtect a() {
      return a;
   }

   public String b() {
      String var4 = this.getSetting("Spoof Name", "Player");
      return var4 != null && !var4.isBlank() ? var4 : "Player";
   }

   private static String c() {
      Minecraft var1 = Minecraft.getInstance();
      if (var1.player != null) {
         return var1.player.getGameProfile().name();
      } else {
         return var1.getUser() != null ? var1.getUser().getName() : null;
      }
   }

   public static boolean a(String var0) {
      if (var0 == null) {
         return false;
      } else {
         String var3 = c();
         boolean var8;
         if (var3 != null && var0.equals(var3)) {
            var8 = true;
         } else {
            var8 = false;
         }

         return var8;
      }
   }

   public static String b(String var0) {
      if (var0 == null) {
         return null;
      } else {
         String var4 = c();
         if (var4 != null && var0.contains(var4)) {
            NameProtect var5 = a;
            String var17;
            if (var5 != null && var5.isEnabled()) {
               var17 = var5.b();
            } else {
               var17 = var4;
            }

            return var0.replace(var4, var17);
         } else {
            return var0;
         }
      }
   }

   public static Component a(Component var0) {
      if (var0 == null) {
         return null;
      } else {
         NameProtect var4 = a;
         if (var4 != null && var4.isEnabled()) {
            String var5 = c();
            if (var5 == null) {
               return var0;
            } else {
               String var3 = var4.b();
               return a(var0, var5, var3);
            }
         } else {
            return var0;
         }
      }
   }

   private static Component a(Component var0, String var1, String var2) {
      ComponentContents var8 = var0.getContents();
      List var9 = var0.getSiblings();
      boolean var10 = false;
      Object var11 = var8;
      if (var8 instanceof LiteralContents) {
         String var14 = ((LiteralContents)var8).text();
         if (var14.contains(var1)) {
            String var134 = var14.replace(var1, var2);
            LiteralContents var34 = new LiteralContents(var134);
            var11 = var34;
            var10 = true;
         }
      } else if (var8 instanceof TranslatableContents var155) {
         Object[] var159 = var155.getArgs();
         Object[] var161 = null;

         for (byte var162 = 0; var162 < var159.length; var162 += 1) {
            Object var17 = var159[var162];
            if (var17 instanceof Component var18) {
               Component var20 = a(var18, var1, var2);
               if (var20 != var18) {
                  if (var161 == null) {
                     var161 = (Object[])var159.clone();
                  }

                  var161[var162] = var20;
                  var10 = true;
               }
            } else if (var17 instanceof String var19 && var19.contains(var1)) {
               if (var161 == null) {
                  var161 = (Object[])var159.clone();
               }

               var161[var162] = var19.replace(var1, var2);
               var10 = true;
            }
         }

         if (var161 != null) {
            String var141 = var155.getKey();
            String var148 = var155.getFallback();
            TranslatableContents var88 = new TranslatableContents(var141, var148, var161);
            var11 = var88;
         }
      } else {
         String var158 = var0.getString();
         if (var158 != null && var158.contains(var1)) {
            String var139 = var158.replace(var1, var2);
            LiteralContents var77 = new LiteralContents(var139);
            var11 = var77;
            var10 = true;
            var9 = List.of();
         }
      }

      List<Component> var153 = var9;
      if (!var9.isEmpty()) {
         ArrayList var13 = null;

         for (byte var156 = 0; var156 < var9.size(); var156 += 1) {
            Component var15 = (Component)var9.get(var156);
            Component var16 = a(var15, var1, var2);
            if (var16 != var15) {
               if (var13 == null) {
                  ArrayList var49 = new ArrayList(var9);
                  var13 = var49;
               }

               var13.set(var156, var16);
               var10 = true;
            }
         }

         if (var13 != null) {
            var153 = var13;
         }
      }

      if (!var10) {
         return var0;
      } else {
         MutableComponent var154 = MutableComponent.create((ComponentContents)var11).withStyle(var0.getStyle());

         for (Component var160 : var153) {
            var154.append(var160);
         }

         return var154;
      }
   }
}
