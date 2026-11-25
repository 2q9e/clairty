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
   private AutoLungePhase lungePhase = AutoLungePhase.IDLE;
   private long phaseStartedAtMillis = 0L;
   private long phaseDelayMillis = 0L;
   private int originalHotbarSlot = -1;
   private boolean bindWasDown = false;
   private boolean canRepeatLunge = false;
   private int originalGrimHotbarSlot = -1;
   private int grimLungeHotbarSlot = -1;
   private boolean pendingGrimLunge = false;
   private boolean grimBindDown = false;
   private long lastGrimLungeAtMillis = 0L;
   private long nextHoldLoopDelayMillis = 50L;
   private final Random delayRandomizer;
   private static Method ensureCarriedItemSentMethod;
   private static boolean reflectionLookupComplete;

   public AutoLunge() {
      super("Auto Lunge", "combat");
      this.delayRandomizer = new Random();
      PerFrameEvents.register(this::onFrame);
   }

   @Override
   public void onEnable() {
      this.lungePhase = AutoLungePhase.IDLE;
      this.phaseStartedAtMillis = 0L;
      this.originalHotbarSlot = -1;
      this.bindWasDown = false;
      this.canRepeatLunge = false;
   }

   @Override
   public void onDisable() {
      Minecraft minecraft = Minecraft.getInstance();
      this.restoreGrimSelectedSlot(minecraft);
      if (minecraft.player != null && this.originalHotbarSlot != -1) {
         InventoryHelper.setSelected(minecraft.player.getInventory(), this.originalHotbarSlot);
      }

      this.lungePhase = AutoLungePhase.IDLE;
      this.originalHotbarSlot = -1;
      this.bindWasDown = false;
      this.canRepeatLunge = false;
   }

   private void onFrame() {
      Minecraft minecraft = Minecraft.getInstance();
      if (!this.isEnabled() || minecraft.player == null || minecraft.level == null || minecraft.screen != null) {
         return;
      }

      LocalPlayer player = minecraft.player;
      long currentTimeMillis = System.currentTimeMillis();
      if (this.lungePhase == AutoLungePhase.IDLE && "Grim".equals(this.getSetting("Mode", "Normal"))) {
         this.updateGrimBindState(minecraft);
      } else if (this.lungePhase == AutoLungePhase.SWAP_BACK_WAITING) {
         boolean attackClickReleased = ((KeyMappingAccessor)minecraft.options.keyAttack).getClickCount() == 0;
         boolean swapBackDelayElapsed = currentTimeMillis - this.phaseStartedAtMillis >= this.phaseDelayMillis;
         boolean swapBackTimedOut = currentTimeMillis - this.phaseStartedAtMillis >= this.phaseDelayMillis + 500L;

         if (attackClickReleased && swapBackDelayElapsed || swapBackTimedOut) {
            if (this.originalHotbarSlot != -1) {
               InventoryHelper.setSelected(player.getInventory(), this.originalHotbarSlot);
               this.originalHotbarSlot = -1;
            }

            this.lungePhase = AutoLungePhase.IDLE;
            this.canRepeatLunge = true;
            this.phaseStartedAtMillis = currentTimeMillis;
         }
      } else if (this.lungePhase == AutoLungePhase.HOLD_LOOP_WAITING) {
         String bindName = this.getSetting("Lunge Bind", "NONE");
         if (!isBindDown(minecraft, bindName)) {
            this.lungePhase = AutoLungePhase.IDLE;
            this.canRepeatLunge = false;
         } else if (currentTimeMillis - this.phaseStartedAtMillis >= this.phaseDelayMillis) {
            if (player.getAttackStrengthScale(0.0F) >= this.getCooldownThreshold()) {
               this.swapToLungeAndAttack(minecraft, player);
            } else {
               this.lungePhase = AutoLungePhase.IDLE;
               this.canRepeatLunge = false;
            }
         }
      } else if (this.lungePhase == AutoLungePhase.SWAP_WAITING) {
         if (currentTimeMillis - this.phaseStartedAtMillis >= this.phaseDelayMillis) {
            this.swapToLungeAndAttack(minecraft, player);
         }
      } else {
         String bindName = this.getSetting("Lunge Bind", "NONE");
         boolean bindDown = isBindDown(minecraft, bindName);
         if (this.getSetting("Bind Hold Loop", false)) {
            if (!bindDown) {
               this.bindWasDown = false;
               this.canRepeatLunge = false;
               return;
            }

            this.canRepeatLunge = true;
            this.scheduleLunge(minecraft, player, currentTimeMillis);
         } else {
            boolean bindJustPressed = bindDown && !this.bindWasDown;
            this.bindWasDown = bindDown;
            if (!bindJustPressed) {
               return;
            }

            this.scheduleLunge(minecraft, player, currentTimeMillis);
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
      Minecraft minecraft = Minecraft.getInstance();
      boolean grimModeEnabled = this.isEnabled() && "Grim".equals(this.getSetting("Mode", "Normal"));
      boolean shouldExecuteGrimLunge = false;
      if (grimModeEnabled && minecraft.player != null && minecraft.level != null && minecraft.screen == null) {
         long currentTimeMillis = System.currentTimeMillis();
         if (this.getSetting("Bind Hold Loop", false)) {
            if (this.grimBindDown && currentTimeMillis - this.lastGrimLungeAtMillis >= this.nextHoldLoopDelayMillis) {
               shouldExecuteGrimLunge = true;
            }
         } else if (this.pendingGrimLunge) {
            this.pendingGrimLunge = false;
            shouldExecuteGrimLunge = true;
         }

         if (shouldExecuteGrimLunge) {
            this.lastGrimLungeAtMillis = currentTimeMillis;
            int holdLoopDelayMillis = this.randomBetween(this.getSetting("Hold Loop Delay_lo", 0), this.getSetting("Hold Loop Delay_hi", 100));
            this.nextHoldLoopDelayMillis = Math.max(50, holdLoopDelayMillis);
         }
      } else {
         this.pendingGrimLunge = false;
         if (!grimModeEnabled) {
            this.grimBindDown = false;
         }
      }

      if (this.originalGrimHotbarSlot != -1 && !shouldExecuteGrimLunge) {
         this.restoreGrimSelectedSlot(minecraft);
      }

      if (shouldExecuteGrimLunge) {
         this.executeGrimLunge(minecraft.player);
      }
   }

   private void executeGrimLunge(LocalPlayer player) {
      int lungeSlot = this.findLungeSlot(player);
      if (lungeSlot >= 0) {
         Inventory inventory = player.getInventory();
         int selectedSlot = InventoryHelper.getSelected(inventory);
         int homeSlot;
         if (this.originalGrimHotbarSlot != -1) {
            homeSlot = this.originalGrimHotbarSlot;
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
            this.originalGrimHotbarSlot = homeSlot;
            this.grimLungeHotbarSlot = lungeSlot;
         } else {
            this.originalGrimHotbarSlot = -1;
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
         } catch (Throwable ignored) {
         }
      }

      if (ensureCarriedItemSentMethod != null && minecraft.gameMode != null) {
         try {
            ensureCarriedItemSentMethod.invoke(minecraft.gameMode);
            return;
         } catch (Throwable ignored) {
         }
      }

      minecraft.player.connection.send(new ServerboundSetCarriedItemPacket(slot));
   }

   private void restoreGrimSelectedSlot(Minecraft minecraft) {
      int originalSlot = this.originalGrimHotbarSlot;
      this.originalGrimHotbarSlot = -1;
      if (originalSlot >= 0 && minecraft.player != null) {
         Inventory inventory = minecraft.player.getInventory();
         int selectedSlot = InventoryHelper.getSelected(inventory);
         if (selectedSlot == this.grimLungeHotbarSlot && selectedSlot != originalSlot) {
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
            if (player.getAttackStrengthScale(0.0F) >= this.getCooldownThreshold() && this.lungePhase == AutoLungePhase.IDLE) {
               this.originalHotbarSlot = InventoryHelper.getSelected(player.getInventory());
               this.lungePhase = AutoLungePhase.HOLD_LOOP_WAITING;
               this.phaseStartedAtMillis = now;
               this.phaseDelayMillis = this.randomBetween(this.getSetting("Hold Loop Delay_lo", 0), this.getSetting("Hold Loop Delay_hi", 100));
            }
         } else if (!(player.getAttackStrengthScale(0.0F) < this.getCooldownThreshold())) {
            this.originalHotbarSlot = InventoryHelper.getSelected(player.getInventory());
            long swapDelay = this.randomBetween(this.getSetting("Swap Delay_lo", 0), this.getSetting("Swap Delay_hi", 0));
            if (swapDelay == 0L) {
               this.swapToLungeAndAttack(minecraft, player);
            } else {
               this.lungePhase = AutoLungePhase.SWAP_WAITING;
               this.phaseStartedAtMillis = now;
               this.phaseDelayMillis = swapDelay;
            }
         }
      }
   }

   private void swapToLungeAndAttack(Minecraft minecraft, LocalPlayer player) {
      Inventory inventory = player.getInventory();
      boolean swapBack = this.getSetting("Swap Back", true);
      int lungeSlot = this.findLungeSlot(player);
      if (lungeSlot < 0) {
         if (this.originalHotbarSlot != -1) {
            InventoryHelper.setSelected(inventory, this.originalHotbarSlot);
            this.originalHotbarSlot = -1;
         }

         this.lungePhase = AutoLungePhase.IDLE;
         this.canRepeatLunge = false;
      } else {
         InventoryHelper.setSelected(inventory, lungeSlot);
         ((KeyMappingAccessor)minecraft.options.keyAttack).setClickCount(((KeyMappingAccessor)minecraft.options.keyAttack).getClickCount() + 1);
         if (swapBack && this.originalHotbarSlot != -1 && this.originalHotbarSlot != lungeSlot) {
            this.lungePhase = AutoLungePhase.SWAP_BACK_WAITING;
            this.phaseStartedAtMillis = System.currentTimeMillis();
            this.phaseDelayMillis = this.randomBetween(this.getSetting("Swap Back Delay_lo", 100), this.getSetting("Swap Back Delay_hi", 100));
         } else {
            this.originalHotbarSlot = -1;
            this.lungePhase = AutoLungePhase.IDLE;
            this.canRepeatLunge = true;
            this.phaseStartedAtMillis = System.currentTimeMillis();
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
      return maximum <= minimum ? minimum : minimum + this.delayRandomizer.nextInt(maximum - minimum + 1);
   }
}
