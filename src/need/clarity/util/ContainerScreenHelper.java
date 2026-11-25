package need.clarity.util;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;

public final class ContainerScreenHelper {
   private static final Field HOVERED_SLOT;
   private static final Method HANDLE_INV_CLICK;
   private static final Object CLICK_TYPE_SWAP;
   private static final Object CLICK_TYPE_QUICK_MOVE;

   private ContainerScreenHelper() {
   }

   public static Slot getHoveredSlot(AbstractContainerScreen<?> var0) {
      if (HOVERED_SLOT != null && var0 != null) {
         try {
            return (Slot)HOVERED_SLOT.get(var0);
         } catch (Throwable var8) {
            return null;
         }
      } else {
         return null;
      }
   }

   public static void swapToOffhand(MultiPlayerGameMode var0, int var1, int var2, LocalPlayer var3) {
      Object var8 = CLICK_TYPE_SWAP;
      invokeClick(var0, var1, var2, 40, var8, var3);
   }

   public static void swapToHotbar(MultiPlayerGameMode var0, int var1, int var2, int var3, LocalPlayer var4) {
      invokeClick(var0, var1, var2, var3, CLICK_TYPE_SWAP, var4);
   }

   public static void shiftClick(MultiPlayerGameMode var0, int var1, int var2, LocalPlayer var3) {
      Object var8 = CLICK_TYPE_QUICK_MOVE;
      invokeClick(var0, var1, var2, 0, var8, var3);
   }

   private static void invokeClick(MultiPlayerGameMode var0, int var1, int var2, int var3, Object var4, LocalPlayer var5) {
      if (HANDLE_INV_CLICK != null && var4 != null && var0 != null) {
         try {
            Method var10000 = HANDLE_INV_CLICK;
            Object[] var17 = new Object[5];
            Integer var22 = var1;
            var17[0] = var22;
            Integer var24 = var2;
            var17[1] = var24;
            Integer var26 = var3;
            var17[2] = var26;
            var17[3] = var4;
            var17[4] = var5;
            var10000.invoke(var0, var17);
         } catch (Throwable var29) {
         }
      }
   }

   static {
      Field var2 = null;

      label60:
      for (Class<?> var3 = AbstractContainerScreen.class; var3 != null; var3 = var3.getSuperclass()) {
         try {
            Field var4 = var3.getDeclaredField("hoveredSlot");
            var4.setAccessible(true);
            var2 = var4;
            break;
         } catch (NoSuchFieldException var110) {
            for (Field var108 : var3.getDeclaredFields()) {
               if (var108.getType() == Slot.class) {
                  var108.setAccessible(true);
                  var2 = var108;
                  break label60;
               }
            }
         }
      }

      HOVERED_SLOT = var2;
      Method var102 = null;
      Object var5 = null;
      Object var6 = null;

      try {
         for (Method var10 : MultiPlayerGameMode.class.getDeclaredMethods()) {
            Class[] var11 = var10.getParameterTypes();
            if (var11.length == 5
               && var11[0] == int.class
               && var11[1] == int.class
               && var11[2] == int.class
               && var11[3].isEnum()
               && var11[4] == Player.class
               && var10.getReturnType() == void.class) {
               var10.setAccessible(true);
               var102 = var10;
               Object[] var12 = var11[3].getEnumConstants();
               if (var12 != null && var12.length > 2) {
                  var6 = var12[1];
                  var5 = var12[2];
               }
               break;
            }
         }
      } catch (Throwable var109) {
      }

      HANDLE_INV_CLICK = var102;
      CLICK_TYPE_SWAP = var5;
      CLICK_TYPE_QUICK_MOVE = var6;
   }
}
