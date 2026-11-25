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
      Random var35 = new Random();
      this.random = var35;
      PerFrameEvents.register(this::a);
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
      this.b(var3);
      if (var3.player != null && this.originalSelectedSlot != -1) {
         InventoryHelper.setSelected(var3.player.getInventory(), this.originalSelectedSlot);
      }

      this.phase = AutoLungePhase.IDLE;
      this.originalSelectedSlot = -1;
      this.bindWasDown = false;
      this.canRepeatLunge = false;
   }

   private void a() {
      Minecraft var7 = Minecraft.getInstance();
      if (this.isEnabled()) {
         if (var7.player != null && var7.level != null) {
            if (var7.screen == null) {
               LocalPlayer var8 = var7.player;
               long var9 = System.currentTimeMillis();
               if (this.phase == AutoLungePhase.IDLE && "Grim".equals(this.getSetting("Mode", "Normal"))) {
                  this.a(var7);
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
                  if (!a(var7, var186)) {
                     this.phase = AutoLungePhase.IDLE;
                     this.canRepeatLunge = false;
                  } else {
                     if (var9 - this.phaseStartedAtMs >= this.phaseDelayMs) {
                        if (var8.getAttackStrengthScale(0.0F) >= this.b()) {
                           this.a(var7, var8);
                        } else {
                           this.phase = AutoLungePhase.IDLE;
                           this.canRepeatLunge = false;
                        }
                     }
                  }
               } else if (this.phase == AutoLungePhase.SWAP_WAITING) {
                  if (var9 - this.phaseStartedAtMs >= this.phaseDelayMs) {
                     this.a(var7, var8);
                  }
               } else {
                  String var185 = this.getSetting("Lunge Bind", "NONE");
                  boolean var187 = a(var7, var185);
                  if (this.getSetting("Bind Hold Loop", false)) {
                     if (!var187) {
                        this.bindWasDown = false;
                        this.canRepeatLunge = false;
                        return;
                     }

                     this.canRepeatLunge = true;
                     this.a(var7, var8, var9);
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

                     this.a(var7, var8, var9);
                  }
               }
            }
         }
      }
   }

   private void a(Minecraft var1) {
      boolean var6 = a(var1, this.getSetting("Lunge Bind", "NONE"));
      if (this.getSetting("Bind Hold Loop", false)) {
         this.grimBindDown = var6;
         if (!var6) {
            this.bindWasDown = false;
         }
      } else {
         if (var6 && !this.bindWasDown) {
            this.pendingGrimLunge = true;
         }

         this.bindWasDown = var6;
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
            int var76 = this.a(this.getSetting("Hold Loop Delay_lo", 0), this.getSetting("Hold Loop Delay_hi", 100));
            this.nextHoldLoopDelayMs = Math.max(50, var76);
         }
      } else {
         this.pendingGrimLunge = false;
         if (!var57) {
            this.grimBindDown = false;
         }
      }

      if (this.grimOriginalSelectedSlot != -1 && !var10) {
         this.b(var8);
      }

      if (var10) {
         this.a(var8.player);
      }
   }

   private void a(LocalPlayer var1) {
      int var8 = this.b(var1);
      if (var8 >= 0) {
         Inventory var9 = var1.getInventory();
         int var10 = InventoryHelper.getSelected(var9);
         int var22;
         if (this.grimOriginalSelectedSlot != -1) {
            var22 = this.grimOriginalSelectedSlot;
         } else {
            var22 = var10;
         }

         boolean var12 = this.getSetting("Swap Back", true);
         ClientPacketListener var13 = var1.connection;
         System.out.println("[AutoLunge] DEBUG grim: selected=" + var10 + " spearSlot=" + var8 + " home=" + var22 + " swapBack=" + var12);
         if (var8 != var10) {
            InventoryHelper.setSelected(var9, var8);
            this.a(Minecraft.getInstance(), var8);
         }

         Action var57 = Action.STAB;
         BlockPos var58 = BlockPos.ZERO;
         Direction var7 = Direction.DOWN;
         ServerboundPlayerActionPacket var48 = new ServerboundPlayerActionPacket(var57, var58, var7);
         var13.send(var48);
         var1.swing(InteractionHand.MAIN_HAND);
         if (var8 != var22 && var12) {
            this.grimOriginalSelectedSlot = var22;
            this.grimLungeSlot = var8;
         } else {
            this.grimOriginalSelectedSlot = -1;
         }
      }
   }

   private void a(Minecraft var1, int var2) {
      if (!reflectionLookupComplete) {
         reflectionLookupComplete = true;

         try {
            Method var7 = MultiPlayerGameMode.class.getDeclaredMethod("ensureHasSentCarriedItem");
            var7.setAccessible(true);
            ensureCarriedItemSentMethod = var7;
         } catch (Throwable var27) {
         }
      }

      if (ensureCarriedItemSentMethod != null && var1.gameMode != null) {
         try {
            ensureCarriedItemSentMethod.invoke(var1.gameMode);
            return;
         } catch (Throwable var28) {
         }
      }

      ClientPacketListener var10000 = var1.player.connection;
      ServerboundSetCarriedItemPacket var26 = new ServerboundSetCarriedItemPacket(var2);
      var10000.send(var26);
   }

   private void b(Minecraft var1) {
      int var5 = this.grimOriginalSelectedSlot;
      this.grimOriginalSelectedSlot = -1;
      if (var5 >= 0 && var1.player != null) {
         Inventory var6 = var1.player.getInventory();
         int var7 = InventoryHelper.getSelected(var6);
         if (var7 == this.grimLungeSlot && var7 != var5) {
            InventoryHelper.setSelected(var6, var5);
            this.a(var1, var5);
         }
      }
   }

   private float b() {
      return Math.clamp((long)this.getSetting("Cooldown %", 85).intValue(), 0, 100) / 100.0F;
   }

   private void a(Minecraft var1, LocalPlayer var2, long var3) {
      if (this.b(var2) >= 0) {
         if (this.getSetting("Bind Hold Loop", false) && this.canRepeatLunge) {
            if (var2.getAttackStrengthScale(0.0F) >= this.b() && this.phase == AutoLungePhase.IDLE) {
               this.originalSelectedSlot = InventoryHelper.getSelected(var2.getInventory());
               this.phase = AutoLungePhase.HOLD_LOOP_WAITING;
               this.phaseStartedAtMs = var3;
               this.phaseDelayMs = this.a(this.getSetting("Hold Loop Delay_lo", 0), this.getSetting("Hold Loop Delay_hi", 100));
            }
         } else if (!(var2.getAttackStrengthScale(0.0F) < this.b())) {
            this.originalSelectedSlot = InventoryHelper.getSelected(var2.getInventory());
            long var13 = this.a(this.getSetting("Swap Delay_lo", 0), this.getSetting("Swap Delay_hi", 0));
            if (var13 == 0L) {
               this.a(var1, var2);
            } else {
               this.phase = AutoLungePhase.SWAP_WAITING;
               this.phaseStartedAtMs = var3;
               this.phaseDelayMs = var13;
            }
         }
      }
   }

   private void a(Minecraft var1, LocalPlayer var2) {
      Inventory var9 = var2.getInventory();
      boolean var10 = this.getSetting("Swap Back", true);
      int var11 = this.b(var2);
      if (var11 < 0) {
         if (this.originalSelectedSlot != -1) {
            InventoryHelper.setSelected(var9, this.originalSelectedSlot);
            this.originalSelectedSlot = -1;
         }

         this.phase = AutoLungePhase.IDLE;
         this.canRepeatLunge = false;
      } else {
         InventoryHelper.setSelected(var9, var11);
         ((KeyMappingAccessor)var1.options.keyAttack).setClickCount(((KeyMappingAccessor)var1.options.keyAttack).getClickCount() + 1);
         if (var10 && this.originalSelectedSlot != -1 && this.originalSelectedSlot != var11) {
            this.phase = AutoLungePhase.SWAP_BACK_WAITING;
            this.phaseStartedAtMs = System.currentTimeMillis();
            this.phaseDelayMs = this.a(this.getSetting("Swap Back Delay_lo", 100), this.getSetting("Swap Back Delay_hi", 100));
         } else {
            this.originalSelectedSlot = -1;
            this.phase = AutoLungePhase.IDLE;
            this.canRepeatLunge = true;
            this.phaseStartedAtMs = System.currentTimeMillis();
         }
      }
   }

   private int b(LocalPlayer var1) {
      Inventory var5 = var1.getInventory();
      int var6 = -1;
      int var7 = 0;

      for (int var8 = 0; var8 < 9; var8++) {
         ItemStack var9 = var5.getItem(var8);
         if (!var9.isEmpty()) {
            int var10 = this.a(var9, var1);
            if (var10 > var7) {
               var7 = var10;
               var6 = var8;
            }
         }
      }

      return var6;
   }

   private int a(ItemStack var1, LocalPlayer var2) {
      try {
         Optional var7 = var2.level().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).get(LUNGE_ENCHANTMENT_KEY);
         if (var7.isEmpty()) {
            return 0;
         } else {
            Holder var8 = (Holder)var7.get();
            ItemEnchantments var9 = (ItemEnchantments)var1.get(DataComponents.ENCHANTMENTS);
            return var9 == null ? 0 : var9.getLevel(var8);
         }
      } catch (Exception var27) {
         return 0;
      }
   }

   private static boolean a(Minecraft var0, String var1) {
      if (var1 != null && !var1.isEmpty() && !"NONE".equalsIgnoreCase(var1) && !"None".equalsIgnoreCase(var1)) {
         long var5 = var0.getWindow().handle();
         int var7 = KeybindHandler.mouseButtonIndex(var1);
         if (var7 >= 0) {
            boolean var25;
            if (GLFW.glfwGetMouseButton(var5, var7) == 1) {
               var25 = true;
            } else {
               var25 = false;
            }

            return var25;
         } else {
            int var8 = KeybindHandler.glfwKeyCode(var1);
            if (var8 == -1) {
               return false;
            } else {
               boolean var32;
               if (GLFW.glfwGetKey(var5, var8) == 1) {
                  var32 = true;
               } else {
                  var32 = false;
               }

               return var32;
            }
         }
      } else {
         return false;
      }
   }

   private int a(int var1, int var2) {
      return var2 <= var1 ? var1 : var1 + this.random.nextInt(var2 - var1 + 1);
   }
}
