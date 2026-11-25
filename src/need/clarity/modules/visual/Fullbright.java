package need.clarity.modules.visual;

import java.lang.reflect.Field;
import need.clarity.modules.ModuleBase;
import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

public class Fullbright extends ModuleBase {
   private static final double a = 16.0;
   private double b = 1.0;
   private static Field c;

   public Fullbright() {
      super("Fullbright", "Visual");
   }

   @Override
   public void onEnable() {
      Minecraft var3 = Minecraft.getInstance();
      if (var3.player != null) {
         if (this.a(var3)) {
            if (var3.options != null) {
               this.b = (Double)var3.options.gamma().get();
               a(var3, 16.0);
            }
         } else {
            b(var3);
         }
      }
   }

   @Override
   public void onDisable() {
      Minecraft var3 = Minecraft.getInstance();
      if (var3.player != null) {
         if (var3.options != null) {
            a(var3, this.b);
         }

         c(var3);
      }
   }

   @Override
   public void onTick() {
      Minecraft var5 = Minecraft.getInstance();
      if (var5.player != null) {
         if (this.a(var5)) {
            c(var5);
            if (var5.options != null) {
               a(var5, 16.0);
            }
         } else {
            if (var5.options != null && (Double)var5.options.gamma().get() > 1.0) {
               a(var5, this.b);
            }

            b(var5);
         }
      }
   }

   private boolean a(Minecraft var1) {
      Object var5 = this.getSetting("Mode", "Gamma");
      boolean var10;
      if (var5 != null && !"Gamma".equals(var5.toString())) {
         var10 = false;
      } else {
         var10 = true;
      }

      return var10;
   }

   private static void b(Minecraft var0) {
      if (var0.player != null) {
         Holder var9 = MobEffects.NIGHT_VISION;
         MobEffectInstance var10 = var0.player.getEffect(var9);
         if (var10 == null || var10.getDuration() < 40) {
            LocalPlayer var10000 = var0.player;
            MobEffectInstance var23 = new MobEffectInstance(var9, Integer.MAX_VALUE, 0, false, false, false);
            var10000.addEffect(var23);
         }
      }
   }

   private static void c(Minecraft var0) {
      if (var0.player != null) {
         var0.player.removeEffect(MobEffects.NIGHT_VISION);
      }
   }

   private static void a(Minecraft var0, double var1) {
      if (var0.options != null) {
         if (c == null) {
            var0.options.gamma().set(Math.min(var1, 1.0));
         } else {
            try {
               c.set(var0.options.gamma(), var1);
            } catch (IllegalAccessException var3) {
            }
         }
      }
   }

   static {
      try {
         c = OptionInstance.class.getDeclaredField("value");
         c.setAccessible(true);
      } catch (NoSuchFieldException var1) {
         try {
            c = OptionInstance.class.getDeclaredField("f_231548_");
            c.setAccessible(true);
         } catch (NoSuchFieldException var0) {
         }
      }
   }
}
