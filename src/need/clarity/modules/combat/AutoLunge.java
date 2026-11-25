package need.clarity.modules.combat;

import java.lang.reflect.Method;
import java.util.Optional;
import java.util.Random;
import need.clarity.PerFrameEvents;
import need.clarity.keybind.KeybindHandler;
import need.clarity.mixin.KeyMappingAccessor;
import need.clarity.modules.ModuleBase;
import need.clarity.util.InventoryHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket.Action;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import org.lwjgl.glfw.GLFW;

public class AutoLunge extends ModuleBase {
   private static final ResourceKey<Enchantment> LUNGE_ENCHANTMENT_KEY = ResourceKey.create(Registries.ENCHANTMENT, Identifier.withDefaultNamespace("lunge"));
   private AutoLungePhase phase = AutoLungePhase.IDLE;
   private long phaseStartedAtMs = 0L;
   private long phaseDelayMs = 0L;
   private int originalSelectedSlot = -1;
   private boolean bindWasDown = false;
   private boolean canRepeatLunge = false;
   private int grimOriginalSelectedSlot = -1;
   private int grimLungeSlot = -1;
   private boolean pendingGrimLunge = false;
   private boolean grimBindDown = false;
   private long lastGrimLungeAtMs = 0L;
   private long nextHoldLoopDelayMs = 50L;
   private final Random random;
   private static Method ensureCarriedItemSentMethod;
   private static boolean reflectionLookupComplete;

   public AutoLunge() {
      super("Auto Lunge", "combat");
      this.random = new Random();
      PerFrameEvents.register(this::onFrame);
   }

   @Override
   public void onEnable() {
      this.phase = AutoLungePhase.IDLE;
      this.phaseStartedAtMs = 0L;
      this.originalSelectedSlot = -1;
      this.bindWasDown = false;
      this.canRepeatLunge = false;
   }

   @Override
   public void onDisable() {
      Minecraft var3 = Minecraft.getInstance();
      this.restoreGrimSelectedSlot(var3);
      if (var3.player != null && this.originalSelectedSlot != -1) {
         InventoryHelper.setSelected(var3.player.getInventory(), this.originalSelectedSlot);
      }

      this.phase = AutoLungePhase.IDLE;
      this.originalSelectedSlot = -1;
      this.bindWasDown = false;
      this.canRepeatLunge = false;
   }

   private void onFrame() {
      Minecraft var7 = Minecraft.getInstance();
      if (this.isEnabled()) {
         if (var7.player != null && var7.level != null) {
            if (var7.screen == null) {
               LocalPlayer var8 = var7.player;
               long var9 = System.currentTimeMillis();
               if (this.phase == AutoLungePhase.IDLE && "Grim".equals(this.getSetting("Mode", "Normal"))) {
                  this.updateGrimBindState(var7);
               } else if (this.phase == AutoLungePhase.SWAP_BACK_WAITING) {
                  boolean var38;
                  if (((KeyMappingAccessor)var7.options.keyAttack).getClickCount() == 0) {
                     var38 = true;
                  } else {
                     var38 = false;
                  }

                  boolean var111;
                  if (var9 - this.phaseStartedAtMs >= this.phaseDelayMs) {
                     var111 = true;
                  } else {
                     var111 = false;
                  }

                  boolean var49;
                  if (var9 - this.phaseStartedAtMs >= this.phaseDelayMs + 500L) {
                     var49 = true;
                  } else {
                     var49 = false;
                  }

                  if (var38 && var111 || var49) {
                     if (this.originalSelectedSlot != -1) {
                        InventoryHelper.setSelected(var8.getInventory(), this.originalSelectedSlot);
                        this.originalSelectedSlot = -1;
                     }

                     this.phase = AutoLungePhase.IDLE;
                     this.canRepeatLunge = true;
                     this.phaseStartedAtMs = var9;
                  }
               } else if (this.phase == AutoLungePhase.HOLD_LOOP_WAITING) {
                  String var186 = this.getSetting("Lunge Bind", "NONE");
                  if (!isBindDown(var7, var186)) {
                     this.phase = AutoLungePhase.IDLE;
                     this.canRepeatLunge = false;
                  } else {
                     if (var9 - this.phaseStartedAtMs >= this.phaseDelayMs) {
                        if (var8.getAttackStrengthScale(0.0F) >= this.getCooldownThreshold()) {
                           this.swapToLungeAndAttack(var7, var8);
                        } else {
                           this.phase = AutoLungePhase.IDLE;
                           this.canRepeatLunge = false;
                        }
                     }
                  }
               } else if (this.phase == AutoLungePhase.SWAP_WAITING) {
                  if (var9 - this.phaseStartedAtMs >= this.phaseDelayMs) {
                     this.swapToLungeAndAttack(var7, var8);
                  }
               } else {
                  String var185 = this.getSetting("Lunge Bind", "NONE");
                  boolean var187 = isBindDown(var7, var185);
                  if (this.getSetting("Bind Hold Loop", false)) {
                     if (!var187) {
                        this.bindWasDown = false;
                        this.canRepeatLunge = false;
                        return;
                     }

                     this.canRepeatLunge = true;
                     this.scheduleLunge(var7, var8, var9);
                  } else {
                     boolean var112;
                     if (var187 && !this.bindWasDown) {
                        var112 = true;
                     } else {
                        var112 = false;
                     }

                     this.bindWasDown = var187;
                     if (!var112) {
                        return;
                     }

                     this.scheduleLunge(var7, var8, var9);
                  }
               }
            }
         }
      }
   }

   private void updateGrimBindState(Minecraft minecraft) {
      boolean bindDown = isBindDown(minecraft, this.getSetting("Lunge Bind", "NONE"));
      if (this.getSetting("Bind Hold Loop", false)) {
         this.grimBindDown = bindDown;
         if (!bindDown) {
            this.bindWasDown = false;
         }
      } else {
         if (bindDown && !this.bindWasDown) {
            this.pendingGrimLunge = true;
         }

         this.bindWasDown = bindDown;
      }
   }

   @Override
   public void onTick() {
      Minecraft var8 = Minecraft.getInstance();
      boolean var57;
      if (this.isEnabled() && "Grim".equals(this.getSetting("Mode", "Normal"))) {
         var57 = true;
      } else {
         var57 = false;
      }

      boolean var10 = false;
      if (var57 && var8.player != null && var8.level != null && var8.screen == null) {
         long var11 = System.currentTimeMillis();
         if (this.getSetting("Bind Hold Loop", false)) {
            if (this.grimBindDown && var11 - this.lastGrimLungeAtMs >= this.nextHoldLoopDelayMs) {
               var10 = true;
            }
         } else if (this.pendingGrimLunge) {
            this.pendingGrimLunge = false;
            var10 = true;
         }

         if (var10) {
            this.lastGrimLungeAtMs = var11;
            int var76 = this.randomBetween(this.getSetting("Hold Loop Delay_lo", 0), this.getSetting("Hold Loop Delay_hi", 100));
            this.nextHoldLoopDelayMs = Math.max(50, var76);
         }
      } else {
         this.pendingGrimLunge = false;
         if (!var57) {
            this.grimBindDown = false;
         }
      }

      if (this.grimOriginalSelectedSlot != -1 && !var10) {
         this.restoreGrimSelectedSlot(var8);
      }

      if (var10) {
         this.executeGrimLunge(var8.player);
      }
   }

   private void executeGrimLunge(LocalPlayer player) {
      int lungeSlot = this.findLungeSlot(player);
      if (lungeSlot >= 0) {
         Inventory inventory = player.getInventory();
         int selectedSlot = InventoryHelper.getSelected(inventory);
         int homeSlot;
         if (this.grimOriginalSelectedSlot != -1) {
            homeSlot = this.grimOriginalSelectedSlot;
         } else {
            homeSlot = selectedSlot;
         }

         boolean swapBack = this.getSetting("Swap Back", true);
         ClientPacketListener connection = player.connection;
         if (lungeSlot != selectedSlot) {
            InventoryHelper.setSelected(inventory, lungeSlot);
            this.syncSelectedHotbarSlot(Minecraft.getInstance(), lungeSlot);
         }

         ServerboundPlayerActionPacket stabPacket = new ServerboundPlayerActionPacket(Action.STAB, BlockPos.ZERO, Direction.DOWN);
         connection.send(stabPacket);
         player.swing(InteractionHand.MAIN_HAND);
         if (lungeSlot != homeSlot && swapBack) {
            this.grimOriginalSelectedSlot = homeSlot;
            this.grimLungeSlot = lungeSlot;
         } else {
            this.grimOriginalSelectedSlot = -1;
         }
      }
   }

   private void syncSelectedHotbarSlot(Minecraft minecraft, int slot) {
      if (!reflectionLookupComplete) {
         reflectionLookupComplete = true;

         try {
            Method method = MultiPlayerGameMode.class.getDeclaredMethod("ensureHasSentCarriedItem");
            method.setAccessible(true);
            ensureCarriedItemSentMethod = method;
         } catch (Throwable var27) {
         }
      }

      if (ensureCarriedItemSentMethod != null && minecraft.gameMode != null) {
         try {
            ensureCarriedItemSentMethod.invoke(minecraft.gameMode);
            return;
         } catch (Throwable var28) {
         }
      }

      minecraft.player.connection.send(new ServerboundSetCarriedItemPacket(slot));
   }

   private void restoreGrimSelectedSlot(Minecraft minecraft) {
      int originalSlot = this.grimOriginalSelectedSlot;
      this.grimOriginalSelectedSlot = -1;
      if (originalSlot >= 0 && minecraft.player != null) {
         Inventory inventory = minecraft.player.getInventory();
         int selectedSlot = InventoryHelper.getSelected(inventory);
         if (selectedSlot == this.grimLungeSlot && selectedSlot != originalSlot) {
            InventoryHelper.setSelected(inventory, originalSlot);
            this.syncSelectedHotbarSlot(minecraft, originalSlot);
         }
      }
   }

   private float getCooldownThreshold() {
      return Math.clamp((long)this.getSetting("Cooldown %", 85).intValue(), 0, 100) / 100.0F;
   }

   private void scheduleLunge(Minecraft minecraft, LocalPlayer player, long now) {
      if (this.findLungeSlot(player) >= 0) {
         if (this.getSetting("Bind Hold Loop", false) && this.canRepeatLunge) {
            if (player.getAttackStrengthScale(0.0F) >= this.getCooldownThreshold() && this.phase == AutoLungePhase.IDLE) {
               this.originalSelectedSlot = InventoryHelper.getSelected(player.getInventory());
               this.phase = AutoLungePhase.HOLD_LOOP_WAITING;
               this.phaseStartedAtMs = now;
               this.phaseDelayMs = this.randomBetween(this.getSetting("Hold Loop Delay_lo", 0), this.getSetting("Hold Loop Delay_hi", 100));
            }
         } else if (!(player.getAttackStrengthScale(0.0F) < this.getCooldownThreshold())) {
            this.originalSelectedSlot = InventoryHelper.getSelected(player.getInventory());
            long swapDelay = this.randomBetween(this.getSetting("Swap Delay_lo", 0), this.getSetting("Swap Delay_hi", 0));
            if (swapDelay == 0L) {
               this.swapToLungeAndAttack(minecraft, player);
            } else {
               this.phase = AutoLungePhase.SWAP_WAITING;
               this.phaseStartedAtMs = now;
               this.phaseDelayMs = swapDelay;
            }
         }
      }
   }

   private void swapToLungeAndAttack(Minecraft minecraft, LocalPlayer player) {
      Inventory inventory = player.getInventory();
      boolean swapBack = this.getSetting("Swap Back", true);
      int lungeSlot = this.findLungeSlot(player);
      if (lungeSlot < 0) {
         if (this.originalSelectedSlot != -1) {
            InventoryHelper.setSelected(inventory, this.originalSelectedSlot);
            this.originalSelectedSlot = -1;
         }

         this.phase = AutoLungePhase.IDLE;
         this.canRepeatLunge = false;
      } else {
         InventoryHelper.setSelected(inventory, lungeSlot);
         ((KeyMappingAccessor)minecraft.options.keyAttack).setClickCount(((KeyMappingAccessor)minecraft.options.keyAttack).getClickCount() + 1);
         if (swapBack && this.originalSelectedSlot != -1 && this.originalSelectedSlot != lungeSlot) {
            this.phase = AutoLungePhase.SWAP_BACK_WAITING;
            this.phaseStartedAtMs = System.currentTimeMillis();
            this.phaseDelayMs = this.randomBetween(this.getSetting("Swap Back Delay_lo", 100), this.getSetting("Swap Back Delay_hi", 100));
         } else {
            this.originalSelectedSlot = -1;
            this.phase = AutoLungePhase.IDLE;
            this.canRepeatLunge = true;
            this.phaseStartedAtMs = System.currentTimeMillis();
         }
      }
   }

   private int findLungeSlot(LocalPlayer player) {
      Inventory inventory = player.getInventory();
      int bestSlot = -1;
      int bestLevel = 0;

      for (int slot = 0; slot < 9; slot++) {
         ItemStack stack = inventory.getItem(slot);
         if (!stack.isEmpty()) {
            int enchantmentLevel = getLungeEnchantmentLevel(stack, player);
            if (enchantmentLevel > bestLevel) {
               bestLevel = enchantmentLevel;
               bestSlot = slot;
            }
         }
      }

      return bestSlot;
   }

   @SuppressWarnings("unchecked")
   private static int getLungeEnchantmentLevel(ItemStack stack, LocalPlayer player) {
      try {
         Optional<?> enchantment = player.level().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).get(LUNGE_ENCHANTMENT_KEY);
         if (enchantment.isEmpty()) {
            return 0;
         } else {
            Holder<Enchantment> enchantmentHolder = (Holder<Enchantment>)enchantment.get();
            ItemEnchantments enchantments = stack.get(DataComponents.ENCHANTMENTS);
            return enchantments == null ? 0 : enchantments.getLevel(enchantmentHolder);
         }
      } catch (Exception ignored) {
         return 0;
      }
   }

   private static boolean isBindDown(Minecraft minecraft, String bindName) {
      if (bindName == null || bindName.isEmpty() || "NONE".equalsIgnoreCase(bindName)) {
         return false;
      }

      long windowHandle = minecraft.getWindow().handle();
      int mouseButton = KeybindHandler.mouseButtonIndex(bindName);
      if (mouseButton >= 0) {
         return GLFW.glfwGetMouseButton(windowHandle, mouseButton) == 1;
      }

      int keyCode = KeybindHandler.glfwKeyCode(bindName);
      if (keyCode == -1) {
               return false;
      }

      return GLFW.glfwGetKey(windowHandle, keyCode) == 1;
   }

   private int randomBetween(int minimum, int maximum) {
      return maximum <= minimum ? minimum : minimum + this.random.nextInt(maximum - minimum + 1);
   }
}
