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

   public static Slot getHoveredSlot(AbstractContainerScreen<?> containerScreen) {
      if (HOVERED_SLOT != null && containerScreen != null) {
         try {
            return (Slot)HOVERED_SLOT.get(containerScreen);
         } catch (Throwable lookupFailure) {
            return null;
         }
      } else {
         return null;
      }
   }

   public static void swapToOffhand(MultiPlayerGameMode gameMode, int containerId, int slotIndex, LocalPlayer player) {
      Object swapClickType = CLICK_TYPE_SWAP;
      invokeClick(gameMode, containerId, slotIndex, 40, swapClickType, player);
   }

   public static void swapToHotbar(MultiPlayerGameMode gameMode, int containerId, int slotIndex, int hotbarButton, LocalPlayer player) {
      invokeClick(gameMode, containerId, slotIndex, hotbarButton, CLICK_TYPE_SWAP, player);
   }

   public static void shiftClick(MultiPlayerGameMode gameMode, int containerId, int slotIndex, LocalPlayer player) {
      Object quickMoveClickType = CLICK_TYPE_QUICK_MOVE;
      invokeClick(gameMode, containerId, slotIndex, 0, quickMoveClickType, player);
   }

   private static void invokeClick(MultiPlayerGameMode gameMode, int containerId, int slotIndex, int button, Object clickType, LocalPlayer player) {
      if (HANDLE_INV_CLICK != null && clickType != null && gameMode != null) {
         try {
            Method inventoryClickMethod = HANDLE_INV_CLICK;
            Object[] clickArguments = new Object[5];
            Integer boxedContainerId = containerId;
            clickArguments[0] = boxedContainerId;
            Integer boxedSlotIndex = slotIndex;
            clickArguments[1] = boxedSlotIndex;
            Integer boxedButton = button;
            clickArguments[2] = boxedButton;
            clickArguments[3] = clickType;
            clickArguments[4] = player;
            inventoryClickMethod.invoke(gameMode, clickArguments);
         } catch (Throwable invocationFailure) {
         }
      }
   }

   static {
      Field hoveredSlotField = null;

      Class<?> screenClass = AbstractContainerScreen.class;
      while (screenClass != null) {
         try {
            Field namedHoveredSlotField = screenClass.getDeclaredField("hoveredSlot");
            namedHoveredSlotField.setAccessible(true);
            hoveredSlotField = namedHoveredSlotField;
            break;
         } catch (NoSuchFieldException missingNamedHoveredSlot) {
            for (Field candidateField : screenClass.getDeclaredFields()) {
               if (candidateField.getType() == Slot.class) {
                  candidateField.setAccessible(true);
                  hoveredSlotField = candidateField;
                  break;
               }
            }

            if (hoveredSlotField != null) {
               break;
            }
         }

         screenClass = screenClass.getSuperclass();
      }

      HOVERED_SLOT = hoveredSlotField;
      Method inventoryClickMethod = null;
      Object swapClickType = null;
      Object quickMoveClickType = null;

      try {
         for (Method candidateMethod : MultiPlayerGameMode.class.getDeclaredMethods()) {
            Class<?>[] parameterTypes = candidateMethod.getParameterTypes();
            if (parameterTypes.length == 5
               && parameterTypes[0] == int.class
               && parameterTypes[1] == int.class
               && parameterTypes[2] == int.class
               && parameterTypes[3].isEnum()
               && parameterTypes[4] == Player.class
               && candidateMethod.getReturnType() == void.class) {
               candidateMethod.setAccessible(true);
               inventoryClickMethod = candidateMethod;
               Object[] clickTypeConstants = parameterTypes[3].getEnumConstants();
               if (clickTypeConstants != null && clickTypeConstants.length > 2) {
                  quickMoveClickType = clickTypeConstants[1];
                  swapClickType = clickTypeConstants[2];
               }
               break;
            }
         }
      } catch (Throwable discoveryFailure) {
      }

      HANDLE_INV_CLICK = inventoryClickMethod;
      CLICK_TYPE_SWAP = swapClickType;
      CLICK_TYPE_QUICK_MOVE = quickMoveClickType;
   }
}
