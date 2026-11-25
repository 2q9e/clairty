package need.clarity.modules.utility;

import it.unimi.dsi.fastutil.ints.Int2ObjectArrayMap;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import need.clarity.modules.ModuleBase;
import need.clarity.modules.movement.MoveFix;
import need.clarity.util.ContainerScreenHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.HashedStack;
import net.minecraft.network.HashedPatchMap.HashGenerator;
import net.minecraft.network.protocol.game.ServerboundContainerClickPacket;
import net.minecraft.network.protocol.game.ServerboundContainerClosePacket;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.ItemAttributeModifiers.Entry;
import need.clarity.util.OpaqueControlFlow;

public class AutoArmour extends ModuleBase {
   private static final int[] ARMOR_MENU_SLOT_BY_INDEX;
   private static final EquipmentSlot[] EQUIPMENT_SLOT_BY_INDEX;
   private AutoArmourState silentEquipState = AutoArmourState.READY;
   private long nextSilentActionAtMillis = 0L;
   private final List<ArmorUpgradeCandidate> pendingArmorUpgrades;
   private long lastInventoryEquipAtMillis;
   private static final Random randomDelayGenerator;

   public AutoArmour() {
      super("Auto Armour", "utility");
      this.pendingArmorUpgrades = new ArrayList<>();
      this.lastInventoryEquipAtMillis = 0L;
   }

   @Override
   public void onDisable() {
      MoveFix.setForced(false);
      this.resetState();
   }

   @Override
   public void onTick() {
      Minecraft minecraft = Minecraft.getInstance();
      if (!this.isEnabled() || minecraft.player == null || minecraft.level == null) {
         return;
      }

      if (this.getSetting("Silent", false)) {
         this.tickSilentMode(minecraft);
      } else {
         this.equipFromOpenInventory(minecraft);
      }
   }

   private void equipFromOpenInventory(Minecraft minecraft) {
      if (minecraft.screen instanceof InventoryScreen) {
         long currentTimeMillis = nowMillis();
         int delayMillis = this.randomizedSettingDelay("Delay_lo", "Delay_hi");
         if (currentTimeMillis - this.lastInventoryEquipAtMillis >= delayMillis) {
            for (int armorSlotIndex = 0; armorSlotIndex < ARMOR_MENU_SLOT_BY_INDEX.length; armorSlotIndex++) {
               int inventorySlotIndex = this.findBestArmorInventorySlot(minecraft, armorSlotIndex);
               if (inventorySlotIndex != -1 && minecraft.gameMode != null) {
                  ContainerScreenHelper.shiftClick(
                     minecraft.gameMode,
                     minecraft.player.inventoryMenu.containerId,
                     this.inventoryMenuSlot(inventorySlotIndex),
                     minecraft.player
                  );
                  this.lastInventoryEquipAtMillis = currentTimeMillis;
                  return;
               }
            }
         }
      }
   }

   private void tickSilentMode(Minecraft minecraft) {
      if (minecraft.screen != null && !(minecraft.screen instanceof InventoryScreen)) {
         if (this.silentEquipState != AutoArmourState.READY) {
            this.abortSilentEquip(minecraft);
         }

         MoveFix.setForced(false);
      } else {
         switch (this.silentEquipState) {
            case READY -> this.prepareSilentEquip(minecraft);
            case WAITING_TO_EQUIP -> this.equipSilentCandidates(minecraft);
            case WAITING_TO_CLOSE -> this.closeSilentInventoryWhenReady(minecraft);
         }

         MoveFix.setForced(this.getSetting("Bypass", true) && this.silentEquipState != AutoArmourState.READY);
      }
   }

   private void prepareSilentEquip(Minecraft minecraft) {
      this.pendingArmorUpgrades.clear();

      for (int armorSlotIndex = 0; armorSlotIndex < ARMOR_MENU_SLOT_BY_INDEX.length; armorSlotIndex++) {
         int inventorySlotIndex = this.findBestArmorInventorySlot(minecraft, armorSlotIndex);
         if (inventorySlotIndex != -1) {
            this.pendingArmorUpgrades.add(new ArmorUpgradeCandidate(armorSlotIndex, inventorySlotIndex));
         }
      }

      if (!this.pendingArmorUpgrades.isEmpty()) {
         this.nextSilentActionAtMillis = nowMillis() + this.randomizedSettingDelay("Open Delay_lo", "Open Delay_hi");
         this.silentEquipState = AutoArmourState.WAITING_TO_EQUIP;
      }
   }

   private void equipSilentCandidates(Minecraft minecraft) {
      if (nowMillis() >= this.nextSilentActionAtMillis) {
         for (ArmorUpgradeCandidate upgrade : this.pendingArmorUpgrades) {
            ItemStack candidateStack = minecraft.player.getInventory().getItem(upgrade.inventorySlotIndex);
            if (!candidateStack.isEmpty() && this.isArmorForSlot(candidateStack, EQUIPMENT_SLOT_BY_INDEX[upgrade.armorSlotIndex])) {
               EquipmentSlot equipmentSlot = EQUIPMENT_SLOT_BY_INDEX[upgrade.armorSlotIndex];
               LocalPlayer player = minecraft.player;
               if (!player.getItemBySlot(equipmentSlot).isEmpty()) {
                  this.unequipCurrentArmor(minecraft, upgrade.armorSlotIndex);
               }

               this.equipCandidateArmor(minecraft, upgrade.inventorySlotIndex, upgrade.armorSlotIndex);
            }
         }

         this.pendingArmorUpgrades.clear();
         this.nextSilentActionAtMillis = nowMillis() + this.randomizedSettingDelay("Close Delay_lo", "Close Delay_hi");
         this.silentEquipState = AutoArmourState.WAITING_TO_CLOSE;
      }
   }

   private void closeSilentInventoryWhenReady(Minecraft minecraft) {
      if (nowMillis() >= this.nextSilentActionAtMillis) {
         this.sendInventoryClose(minecraft);
         this.resetState();
      }
   }

   private int findBestArmorInventorySlot(Minecraft minecraft, int armorSlotIndex) {
      EquipmentSlot equipmentSlot = EQUIPMENT_SLOT_BY_INDEX[armorSlotIndex];
      int bestInventorySlot = -1;
      int bestArmorRating = this.overallArmorRating(minecraft.player.getItemBySlot(equipmentSlot));
      Inventory inventory = minecraft.player.getInventory();

      for (int inventoryRange = 0; inventoryRange < 2; inventoryRange++) {
         int firstInventorySlot = inventoryRange == 0 ? 9 : 0;
         int inventorySlotLimit = inventoryRange == 0 ? 36 : 9;
         for (int inventorySlotIndex = firstInventorySlot; inventorySlotIndex < inventorySlotLimit; inventorySlotIndex++) {
            ItemStack candidateStack = inventory.getItem(inventorySlotIndex);
            if (!candidateStack.isEmpty() && this.isArmorForSlot(candidateStack, equipmentSlot)) {
               int candidateArmorRating = this.armorRatingForSlot(candidateStack, equipmentSlot);
               if (candidateArmorRating > bestArmorRating) {
                  bestArmorRating = candidateArmorRating;
                  bestInventorySlot = inventorySlotIndex;
               }
            }
         }
      }

      return bestInventorySlot;
   }

   private boolean isArmorForSlot(ItemStack itemStack, EquipmentSlot equipmentSlot) {
      if (itemStack.isEmpty()) {
         return false;
      }

      return switch (equipmentSlot) {
         case HEAD -> itemStack.is(ItemTags.HEAD_ARMOR);
         case CHEST -> itemStack.is(ItemTags.CHEST_ARMOR);
         case LEGS -> itemStack.is(ItemTags.LEG_ARMOR);
         case FEET -> itemStack.is(ItemTags.FOOT_ARMOR);
         default -> false;
      };
   }

   // $VF: Handled exception range with multiple entry points by splitting it
   // $VF: Duplicated exception handlers to handle obfuscated exceptions
   private int overallArmorRating(ItemStack var1) {
      int var98 = 1484815210;
      var98 = 200548829;
      if (var1.isEmpty()) {
         var98 = 986361221;
         return 0;
      } else {
         var98 = 1352502125;
         double var8 = 0.0;
         double var10 = 0.0;
         double var12 = 0.0;
         var98 = 1186711092;

         ItemAttributeModifiers var14;
         try {
            var14 = (ItemAttributeModifiers)var1.get(DataComponents.ATTRIBUTE_MODIFIERS);
            if (var14 == null) {
               var98 = 764100433;
               var98 = 53932900;
               return 0;
            }
         } catch (Throwable var103) {
            var98 = 776590346;
            return (byte)(776590346 ^ var98);
         }

         var98 = 1225958424;

         label191: {
            label192: {
               label193: {
                  label194: {
                     label195: {
                        label196: {
                           label197: {
                              label198: {
                                 label199: {
                                    label133: {
                                       Iterator var15;
                                       try {
                                          var15 = var14.modifiers().iterator();
                                          var98 = 1462649306;
                                       } catch (Throwable var102) {
                                          switch (OpaqueControlFlow.transformStateKey(var98)) {
                                             case -2099461822:
                                                break label193;
                                             case -1768674263:
                                                break label199;
                                             case -1403478037:
                                                break label194;
                                             case -1385825734:
                                                break label197;
                                             case -1183707438:
                                                break label195;
                                             case 153723323:
                                                break label196;
                                             case 534171259:
                                                break label133;
                                             case 931070786:
                                                break label198;
                                             case 1217732802:
                                                break label192;
                                             default:
                                                throw new RuntimeException("Error in hash");
                                          }
                                       }

                                       label130:
                                       while (true) {
                                          label128: {
                                             label158: {
                                                Holder var17;
                                                double var18;
                                                try {
                                                   if (!var15.hasNext()) {
                                                      break label191;
                                                   }

                                                   var98 = 1629828151;
                                                   Entry var16 = (Entry)var15.next();
                                                   var17 = var16.attribute();
                                                   var18 = var16.modifier().amount();
                                                   if (var17.is(Attributes.ARMOR)) {
                                                      var98 = 1348180008;
                                                      var8 += var18;
                                                      break label158;
                                                   }
                                                } catch (Throwable var101) {
                                                   switch (OpaqueControlFlow.transformStateKey(var98)) {
                                                      case -2099461822:
                                                         break label193;
                                                      case -1768674263:
                                                         break label199;
                                                      case -1403478037:
                                                         break label194;
                                                      case -1385825734:
                                                         break label197;
                                                      case -1183707438:
                                                         break label195;
                                                      case 153723323:
                                                         break label196;
                                                      case 534171259:
                                                         break label130;
                                                      case 931070786:
                                                         break label198;
                                                      case 1217732802:
                                                         break label192;
                                                      default:
                                                         throw new RuntimeException("Error in hash");
                                                   }
                                                }

                                                var98 = 1190125672;

                                                label160: {
                                                   try {
                                                      if (var17.is(Attributes.ARMOR_TOUGHNESS)) {
                                                         var98 = 1677384143;
                                                         var10 += var18;
                                                         break label160;
                                                      }
                                                   } catch (Throwable var100) {
                                                      switch (OpaqueControlFlow.transformStateKey(var98)) {
                                                         case -2099461822:
                                                            break label193;
                                                         case -1768674263:
                                                            break label199;
                                                         case -1403478037:
                                                            break label194;
                                                         case -1385825734:
                                                            break label197;
                                                         case -1183707438:
                                                            break label195;
                                                         case 153723323:
                                                            break label196;
                                                         case 534171259:
                                                            break label130;
                                                         case 931070786:
                                                            break label198;
                                                         case 1217732802:
                                                            break label192;
                                                         default:
                                                            throw new RuntimeException("Error in hash");
                                                      }
                                                   }

                                                   var98 = 852657541;

                                                   try {
                                                      if (var17.is(Attributes.KNOCKBACK_RESISTANCE)) {
                                                         var98 = 1437384519;
                                                         var12 += var18;
                                                         var98 = 1972048893;
                                                         break label128;
                                                      }
                                                   } catch (Throwable var99) {
                                                      switch (OpaqueControlFlow.transformStateKey(var98)) {
                                                         case -2099461822:
                                                            break label193;
                                                         case -1768674263:
                                                            break label199;
                                                         case -1403478037:
                                                            break label194;
                                                         case -1385825734:
                                                            break label197;
                                                         case -1183707438:
                                                            break label195;
                                                         case 153723323:
                                                            break label196;
                                                         case 534171259:
                                                            break label130;
                                                         case 931070786:
                                                            break label198;
                                                         case 1217732802:
                                                            break label192;
                                                         default:
                                                            throw new RuntimeException("Error in hash");
                                                      }
                                                   }

                                                   var98 = 1972048893;
                                                   break label128;
                                                }

                                                var98 = 73848621;
                                                var98 = 1816831875;
                                                var98 = 1972048893;
                                                break label128;
                                             }

                                             var98 = 1001252051;
                                             var98 = 1918601236;
                                             var98 = 1972048893;
                                          }

                                          var98 = 792585399;
                                          var98 = 247265301;
                                          var98 = 1462649306;
                                       }
                                    }

                                    var98 = fsmetzrvjgxfgiqb(var98, 1303580101);
                                    return (byte)(776590346 ^ var98);
                                 }

                                 var98 = 479941007 ^ var98;
                                 return (byte)(776590346 ^ var98);
                              }

                              var98 = fsmetzrvjgxfgiqb(var98, 1755722850);
                              return (byte)(776590346 ^ var98);
                           }

                           var98 = fsmetzrvjgxfgiqb(var98, 2078632781);
                           return (byte)(776590346 ^ var98);
                        }

                        var98 = 1332535357 ^ var98;
                        return (byte)(776590346 ^ var98);
                     }

                     var98 = fsmetzrvjgxfgiqb(var98, 2036831696);
                     return (byte)(776590346 ^ var98);
                  }

                  var98 = 1539491831 ^ var98;
                  return (byte)(776590346 ^ var98);
               }

               var98 = 2115128354 ^ var98;
               return (byte)(776590346 ^ var98);
            }

            var98 = 1734045714 ^ var98;
            return (byte)(776590346 ^ var98);
         }

         var98 = 692380370;
         var98 = 1743862869;
         var98 = 704930369;
         var98 = 1280323494;
         return (int)(var8 * 1000.0 + var10 * 100.0 + var12 * 10.0);
      }
   }

   // $VF: Handled exception range with multiple entry points by splitting it
   // $VF: Duplicated exception handlers to handle obfuscated exceptions
   private int armorRatingForSlot(ItemStack var1, EquipmentSlot var2) {
      int var103 = 787717426;
      var103 = 1302393421;
      if (var1.isEmpty()) {
         var103 = 1146315473;
         return 0;
      } else {
         var103 = 1954464366;
         double var9 = 0.0;
         double var11 = 0.0;
         double var13 = 0.0;
         var103 = 255744846;

         ItemAttributeModifiers var15;
         try {
            var15 = (ItemAttributeModifiers)var1.get(DataComponents.ATTRIBUTE_MODIFIERS);
            if (var15 == null) {
               var103 = 1500692994;
               var103 = 816015538;
               return 0;
            }
         } catch (Throwable var109) {
            var103 = 430567760;
            return (byte)(430567760 ^ var103);
         }

         var103 = 2021883734;

         label239: {
            label240: {
               label241: {
                  label242: {
                     label243: {
                        label244: {
                           label245: {
                              label246: {
                                 label247: {
                                    label248: {
                                       label249: {
                                          label172: {
                                             Iterator var16;
                                             try {
                                                var16 = var15.modifiers().iterator();
                                                var103 = 517101945;
                                             } catch (Throwable var108) {
                                                switch (OpaqueControlFlow.transformStateKey(var103)) {
                                                   case -2085831038:
                                                      break label244;
                                                   case -1931095103:
                                                      break label240;
                                                   case -1004799309:
                                                      break label243;
                                                   case -563743279:
                                                      break label241;
                                                   case -489224888:
                                                      break label172;
                                                   case -158151736:
                                                      break label246;
                                                   case 155492873:
                                                      break label249;
                                                   case 602849073:
                                                      break label247;
                                                   case 1078519810:
                                                      break label248;
                                                   case 1981853682:
                                                      break label245;
                                                   case 2018864985:
                                                      break label242;
                                                   default:
                                                      throw AutoArmour.<RuntimeException>sneakyThrow(new IOException("Error in hash"));
                                                }
                                             }

                                             label169:
                                             while (true) {
                                                while (true) {
                                                   Entry var17;
                                                   try {
                                                      if (!var16.hasNext()) {
                                                         break label239;
                                                      }

                                                      var103 = 475717801;
                                                      var17 = (Entry)var16.next();
                                                      if (!var17.slot().test(var2)) {
                                                         var103 = 789229035;
                                                         break;
                                                      }
                                                   } catch (Throwable var107) {
                                                      switch (OpaqueControlFlow.transformStateKey(var103)) {
                                                         case -2085831038:
                                                            break label244;
                                                         case -1931095103:
                                                            break label240;
                                                         case -1004799309:
                                                            break label243;
                                                         case -563743279:
                                                            break label241;
                                                         case -489224888:
                                                            break label169;
                                                         case -158151736:
                                                            break label246;
                                                         case 155492873:
                                                            break label249;
                                                         case 602849073:
                                                            break label247;
                                                         case 1078519810:
                                                            break label248;
                                                         case 1981853682:
                                                            break label245;
                                                         case 2018864985:
                                                            break label242;
                                                         default:
                                                            throw AutoArmour.<RuntimeException>sneakyThrow(new IOException("Error in hash"));
                                                      }
                                                   }

                                                   var103 = 556307521;

                                                   label157: {
                                                      label201: {
                                                         Holder var18;
                                                         double var19;
                                                         try {
                                                            var18 = var17.attribute();
                                                            var19 = var17.modifier().amount();
                                                            if (var18.is(Attributes.ARMOR)) {
                                                               var103 = 1208556800;
                                                               var9 += var19;
                                                               break label201;
                                                            }
                                                         } catch (Throwable var106) {
                                                            switch (OpaqueControlFlow.transformStateKey(var103)) {
                                                               case -2085831038:
                                                                  break label244;
                                                               case -1931095103:
                                                                  break label240;
                                                               case -1004799309:
                                                                  break label243;
                                                               case -563743279:
                                                                  break label241;
                                                               case -489224888:
                                                                  break label169;
                                                               case -158151736:
                                                                  break label246;
                                                               case 155492873:
                                                                  break label249;
                                                               case 602849073:
                                                                  break label247;
                                                               case 1078519810:
                                                                  break label248;
                                                               case 1981853682:
                                                                  break label245;
                                                               case 2018864985:
                                                                  break label242;
                                                               default:
                                                                  throw AutoArmour.<RuntimeException>sneakyThrow(new IOException("Error in hash"));
                                                            }
                                                         }

                                                         var103 = 1321473534;

                                                         label202: {
                                                            try {
                                                               if (var18.is(Attributes.ARMOR_TOUGHNESS)) {
                                                                  var103 = 832354936;
                                                                  var11 += var19;
                                                                  break label202;
                                                               }
                                                            } catch (Throwable var105) {
                                                               switch (OpaqueControlFlow.transformStateKey(var103)) {
                                                                  case -2085831038:
                                                                     break label244;
                                                                  case -1931095103:
                                                                     break label240;
                                                                  case -1004799309:
                                                                     break label243;
                                                                  case -563743279:
                                                                     break label241;
                                                                  case -489224888:
                                                                     break label169;
                                                                  case -158151736:
                                                                     break label246;
                                                                  case 155492873:
                                                                     break label249;
                                                                  case 602849073:
                                                                     break label247;
                                                                  case 1078519810:
                                                                     break label248;
                                                                  case 1981853682:
                                                                     break label245;
                                                                  case 2018864985:
                                                                     break label242;
                                                                  default:
                                                                     throw AutoArmour.<RuntimeException>sneakyThrow(new IOException("Error in hash"));
                                                               }
                                                            }

                                                            var103 = 1003273914;

                                                            try {
                                                               if (var18.is(Attributes.KNOCKBACK_RESISTANCE)) {
                                                                  var103 = 612227046;
                                                                  var13 += var19;
                                                                  var103 = 1349883856;
                                                                  break label157;
                                                               }
                                                            } catch (Throwable var104) {
                                                               switch (OpaqueControlFlow.transformStateKey(var103)) {
                                                                  case -2085831038:
                                                                     break label244;
                                                                  case -1931095103:
                                                                     break label240;
                                                                  case -1004799309:
                                                                     break label243;
                                                                  case -563743279:
                                                                     break label241;
                                                                  case -489224888:
                                                                     break label169;
                                                                  case -158151736:
                                                                     break label246;
                                                                  case 155492873:
                                                                     break label249;
                                                                  case 602849073:
                                                                     break label247;
                                                                  case 1078519810:
                                                                     break label248;
                                                                  case 1981853682:
                                                                     break label245;
                                                                  case 2018864985:
                                                                     break label242;
                                                                  default:
                                                                     throw AutoArmour.<RuntimeException>sneakyThrow(new IOException("Error in hash"));
                                                               }
                                                            }

                                                            var103 = 1349883856;
                                                            break label157;
                                                         }

                                                         var103 = 1421842449;
                                                         var103 = 2087419120;
                                                         var103 = 1349883856;
                                                         break label157;
                                                      }

                                                      var103 = 478650307;
                                                      var103 = 738769087;
                                                      var103 = 1349883856;
                                                   }

                                                   var103 = 925246995;
                                                   var103 = 1716110324;
                                                   var103 = 517101945;
                                                }

                                                var103 = 115260918;
                                                var103 = 929128701;
                                                var103 = 517101945;
                                             }
                                          }

                                          var103 = 99815929 ^ var103;
                                          return (byte)(430567760 ^ var103);
                                       }

                                       var103 = fsmetzrvjgxfgiqb(var103, 948004113);
                                       return (byte)(430567760 ^ var103);
                                    }

                                    var103 = 1369500752 ^ var103;
                                    return (byte)(430567760 ^ var103);
                                 }

                                 var103 = fsmetzrvjgxfgiqb(var103, 1037313718);
                                 return (byte)(430567760 ^ var103);
                              }

                              var103 = fsmetzrvjgxfgiqb(var103, 125544489);
                              return (byte)(430567760 ^ var103);
                           }

                           var103 = fsmetzrvjgxfgiqb(var103, 1466819758);
                           return (byte)(430567760 ^ var103);
                        }

                        var103 = fsmetzrvjgxfgiqb(var103, 1239180928);
                        return (byte)(430567760 ^ var103);
                     }

                     var103 = 1630178822 ^ var103;
                     return (byte)(430567760 ^ var103);
                  }

                  var103 = fsmetzrvjgxfgiqb(var103, 916675771);
                  return (byte)(430567760 ^ var103);
               }

               var103 = 577064938 ^ var103;
               return (byte)(430567760 ^ var103);
            }

            var103 = 674581288 ^ var103;
            return (byte)(430567760 ^ var103);
         }

         var103 = 277979464;
         var103 = 1071631248;
         var103 = 1078958577;
         var103 = 98067517;
         return (int)(var9 * 1000.0 + var11 * 100.0 + var13 * 10.0);
      }
   }

   private void unequipCurrentArmor(Minecraft minecraft, int armorSlotIndex) {
      EquipmentSlot equipmentSlot = EQUIPMENT_SLOT_BY_INDEX[armorSlotIndex];
      int menuArmorSlot = ARMOR_MENU_SLOT_BY_INDEX[armorSlotIndex];
      int containerId = minecraft.player.inventoryMenu.containerId;
      int containerStateId = minecraft.player.inventoryMenu.getStateId();
      HashGenerator hashGenerator = minecraft.player.connection.decoratedHashOpsGenenerator();
      Int2ObjectArrayMap<HashedStack> changedSlots = new Int2ObjectArrayMap<>();
      changedSlots.put(menuArmorSlot, HashedStack.create(ItemStack.EMPTY, hashGenerator));
      ClientPacketListener connection = minecraft.player.connection;
      short clickedSlot = (short)menuArmorSlot;
      ClickType clickType = ClickType.QUICK_MOVE;
      HashedStack carriedItem = HashedStack.EMPTY;
      ServerboundContainerClickPacket clickPacket = new ServerboundContainerClickPacket(
         containerId, containerStateId, clickedSlot, (byte)0, clickType, changedSlots, carriedItem
      );
      connection.send(clickPacket);
      minecraft.player.setItemSlot(equipmentSlot, ItemStack.EMPTY);
   }

   private void equipCandidateArmor(Minecraft minecraft, int inventorySlotIndex, int armorSlotIndex) {
      EquipmentSlot equipmentSlot = EQUIPMENT_SLOT_BY_INDEX[armorSlotIndex];
      int menuArmorSlot = ARMOR_MENU_SLOT_BY_INDEX[armorSlotIndex];
      int menuInventorySlot = this.inventoryMenuSlot(inventorySlotIndex);
      ItemStack candidateStack = minecraft.player.getInventory().getItem(inventorySlotIndex);
      int containerId = minecraft.player.inventoryMenu.containerId;
      int containerStateId = minecraft.player.inventoryMenu.getStateId();
      HashGenerator hashGenerator = minecraft.player.connection.decoratedHashOpsGenenerator();
      Int2ObjectArrayMap<HashedStack> changedSlots = new Int2ObjectArrayMap<>();
      changedSlots.put(menuInventorySlot, HashedStack.create(ItemStack.EMPTY, hashGenerator));
      changedSlots.put(menuArmorSlot, HashedStack.create(candidateStack, hashGenerator));
      ClientPacketListener connection = minecraft.player.connection;
      short clickedSlot = (short)menuInventorySlot;
      ClickType clickType = ClickType.QUICK_MOVE;
      HashedStack carriedItem = HashedStack.EMPTY;
      ServerboundContainerClickPacket clickPacket = new ServerboundContainerClickPacket(
         containerId, containerStateId, clickedSlot, (byte)0, clickType, changedSlots, carriedItem
      );
      connection.send(clickPacket);
      minecraft.player.getInventory().setItem(inventorySlotIndex, ItemStack.EMPTY);
      minecraft.player.setItemSlot(equipmentSlot, candidateStack.copy());
   }

   private void sendInventoryClose(Minecraft minecraft) {
      int containerId = minecraft.player.inventoryMenu.containerId;
      ServerboundContainerClosePacket closePacket = new ServerboundContainerClosePacket(containerId);
      minecraft.player.connection.send(closePacket);
   }

   private void abortSilentEquip(Minecraft minecraft) {
      if (this.silentEquipState != AutoArmourState.READY) {
         this.sendInventoryClose(minecraft);
      }

      MoveFix.setForced(false);
      this.resetState();
   }

   private void resetState() {
      this.silentEquipState = AutoArmourState.READY;
      this.nextSilentActionAtMillis = 0L;
      this.pendingArmorUpgrades.clear();
   }

   private int inventoryMenuSlot(int inventorySlotIndex) {
      return inventorySlotIndex < 9 ? inventorySlotIndex + 36 : inventorySlotIndex;
   }

   private int randomizedSettingDelay(String minimumDelaySetting, String maximumDelaySetting) {
      int minimumDelay = this.getSetting(minimumDelaySetting, 0);
      int maximumDelay = this.getSetting(maximumDelaySetting, 0);
      return minimumDelay >= maximumDelay
         ? Math.max(0, minimumDelay)
         : minimumDelay + randomDelayGenerator.nextInt(maximumDelay - minimumDelay + 1);
   }

   private static long nowMillis() {
      return System.currentTimeMillis();
   }

   @SuppressWarnings("unchecked")
   private static <T extends Throwable> RuntimeException sneakyThrow(Throwable exception) throws T {
      throw (T)exception;
   }

   static {
      ARMOR_MENU_SLOT_BY_INDEX = new int[]{5, 6, 7, 8};
      EQUIPMENT_SLOT_BY_INDEX = new EquipmentSlot[] {
         EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
      };
      randomDelayGenerator = new Random();
   }

   private static int fsmetzrvjgxfgiqb(int var0, int var1) {
      return var0 ^ var1;
   }
}
