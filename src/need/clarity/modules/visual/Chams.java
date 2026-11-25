package need.clarity.modules.visual;

import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;
import need.clarity.api.Bus;
import need.clarity.api.IChams;
import need.clarity.modules.ModuleBase;
import need.clarity.util.ThemeColors;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.scores.PlayerTeam;
import need.clarity.util.OpaqueControlFlow;

public class Chams extends ModuleBase {
   public static final String[] a;
   public static Chams b;
   private static final Map<LivingEntityRenderState, Integer> c;

   public static void a(Avatar var0, AvatarRenderState var1) {
      if (b != null && b.isEnabled() && a(var0)) {
         c.put(var1, b(var0));
      } else {
         c.remove(var1);
      }
   }

   public static Integer a(LivingEntityRenderState var0) {
      return b != null && b.isEnabled() ? c.get(var0) : null;
   }

   private static boolean a(Avatar var0) {
      Minecraft var3 = Minecraft.getInstance();
      if (var3 != null && var3.player != null && var0 instanceof Player) {
         LocalPlayer var4 = var3.player;
         if (var0 == var4 && i()) {
            return false;
         } else if (!var0.isAlive() || var0.isSpectator()) {
            return false;
         } else if (var0 != var4 && j() && a(var0, var4)) {
            return false;
         } else {
            float var5 = m();
            return !(var5 > 0.5F) || !(var4.distanceTo(var0) > var5);
         }
      } else {
         return false;
      }
   }

   private static int b(Avatar var0) {
      if (b()) {
         int var41 = Math.round(a(e()) * 255.0F);
         return Math.max(8, var41) << 24 | 16777215;
      } else {
         int var69;
         if (k()) {
            var69 = b((float)(System.nanoTime() / 1.0E9 * l() + var0.getX() * 0.03 + var0.getZ() * 0.03));
         } else {
            var69 = c() & 16777215;
         }

         int var48 = Math.round(a(d()) * 255.0F);
         return Math.max(8, var48) << 24 | var69;
      }
   }

   public Chams() {
      super("Chams", "Visual");
      b = this;
      ChamsApiAdapter var6 = new ChamsApiAdapter();
      Bus.register(IChams.class, var6);
   }

   public static String a() {
      if (b == null) {
         return "Color";
      } else {
         String var3 = b.getSetting("Mode", "Color");
         String[] var4 = a;
         int var5 = var4.length;

         for (int var6 = 0; var6 < var5; var6++) {
            if (var4[var6].equals(var3)) {
               return var3;
            }
         }

         return "Color";
      }
   }

   public static boolean b() {
      return "Normal".equals(a());
   }

   public static int c() {
      return b == null ? -43776 : ThemeColors.resolveArgb(b.getSetting("Color", ""), -43776, false);
   }

   public static float d() {
      float var6;
      if (b != null) {
         var6 = b.getSetting("Opacity", 0.85F);
      } else {
         var6 = 0.85F;
      }

      return var6;
   }

   public static float e() {
      float var6;
      if (b != null) {
         var6 = b.getSetting("Normal Opacity", 1.0F);
      } else {
         var6 = 1.0F;
      }

      return var6;
   }

   public static boolean f() {
      boolean var8;
      if (!b() && (b == null || !b.getSetting("Render Armour", false))) {
         var8 = false;
      } else {
         var8 = true;
      }

      return var8;
   }

   public static boolean g() {
      boolean var8;
      if (!b() && b != null && !b.getSetting("Armour Through Walls", true)) {
         var8 = false;
      } else {
         var8 = true;
      }

      return var8;
   }

   public static boolean h() {
      boolean var7;
      if (b != null && b.getSetting("Through Walls", true)) {
         var7 = true;
      } else {
         var7 = false;
      }

      return var7;
   }

   public static boolean i() {
      boolean var7;
      if (b != null && !b.getSetting("Hide Self", true)) {
         var7 = false;
      } else {
         var7 = true;
      }

      return var7;
   }

   public static boolean j() {
      boolean var7;
      if (b != null && b.getSetting("Hide Teammates", false)) {
         var7 = true;
      } else {
         var7 = false;
      }

      return var7;
   }

   public static boolean k() {
      boolean var7;
      if (b != null && b.getSetting("Chroma", false)) {
         var7 = true;
      } else {
         var7 = false;
      }

      return var7;
   }

   public static float l() {
      float var6;
      if (b != null) {
         var6 = b.getSetting("Chroma Speed", 0.3F);
      } else {
         var6 = 0.3F;
      }

      return var6;
   }

   public static float m() {
      float var6;
      if (b != null) {
         var6 = b.getSetting("Max Distance", 0.0F);
      } else {
         var6 = 0.0F;
      }

      return var6;
   }

   private static float a(float var0) {
      return Math.max(0.0F, Math.min(1.0F, var0));
   }

   private static boolean a(Entity var0, Entity var1) {
      PlayerTeam var4 = var0.getTeam();
      PlayerTeam var5 = var1.getTeam();
      if (var4 != null && var5 != null) {
         String var6 = var4.getName();
         boolean var18;
         if (var6 != null && var6.equals(var5.getName())) {
            var18 = true;
         } else {
            var18 = false;
         }

         return var18;
      } else {
         return false;
      }
   }

   private static int b(float var0) {
      float var5 = (var0 - (float)Math.floor(var0)) * 6.0F;
      int var6 = (int)var5;
      float var7 = var5 - var6;
      float var8 = 1.0F;
      float var9 = var8 * (1.0F - var7);
      float var10 = var8 * (1.0F - (1.0F - var7));
      float var75;
      float var76;
      float var77;
      switch (OpaqueControlFlow.transformSwitchKey(var6 % 6 ^ 921072770)) {
         case 173979429:
            var75 = var10;
            var76 = 0.0F;
            var77 = var8;
            break;
         case 173979483:
            var75 = var9;
            var76 = var8;
            var77 = 0.0F;
            break;
         case 173979485:
            var75 = var8;
            var76 = var10;
            var77 = 0.0F;
            break;
         case 173979486:
            var75 = 0.0F;
            var76 = var8;
            var77 = var10;
            break;
         case 173979487:
            var75 = 0.0F;
            var76 = var9;
            var77 = var8;
            break;
         default:
            var75 = var8;
            var76 = 0.0F;
            var77 = var9;
      }

      return (int)(var75 * 255.0F) << 16 | (int)(var76 * 255.0F) << 8 | (int)(var77 * 255.0F);
   }

   static {
      String[] var3 = new String[2];
      String var2 = "Color";
      var3[0] = var2;
      String var7 = "Normal";
      var3[1] = var7;
      a = var3;
      WeakHashMap var4 = new WeakHashMap();
      c = Collections.synchronizedMap(var4);
   }
}
