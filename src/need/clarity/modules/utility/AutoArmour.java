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
   private AutoArmourState phase = AutoArmourState.READY;
   private long nextActionAtMillis = 0L;
   private final List<ArmorUpgradeCandidate> candidates;
   private long lastInventoryEquipAtMillis;
   private static final Random delayRandom;

   public AutoArmour() {
      super("Auto Armour", "utility");
      ArrayList var11 = new ArrayList();
      this.candidates = var11;
      this.lastInventoryEquipAtMillis = 0L;
   }

   @Override
   public void onDisable() {
      MoveFix.setForced(false);
      this.resetState();
   }

   @Override
   public void onTick() {
      Minecraft var4 = Minecraft.getInstance();
      if (this.isEnabled()) {
         if (var4.player != null && var4.level != null) {
            if (this.getSetting("Silent", false)) {
               this.tickSilentMode(var4);
            } else {
               this.equipFromOpenInventory(var4);
            }
         }
      }
   }

   private void equipFromOpenInventory(Minecraft var1) {
      if (var1.screen instanceof InventoryScreen) {
         long var6 = System.currentTimeMillis();
         int var10000 = this.randomizedDelay("Delay_lo", "Delay_hi");
         long var19 = var6 - this.lastInventoryEquipAtMillis;
         long var46 = var10000;
         if (var19 >= var46) {
            for (int var9 = 0; var9 < ARMOR_MENU_SLOT_BY_INDEX.length; var9++) {
               int var10 = this.findBestArmorInventorySlot(var1, var9);
               if (var10 != -1 && var1.gameMode != null) {
                  ContainerScreenHelper.shiftClick(var1.gameMode, var1.player.inventoryMenu.containerId, this.inventoryMenuSlot(var10), var1.player);
                  this.lastInventoryEquipAtMillis = var6;
                  return;
               }
            }
         }
      }
   }

   private void tickSilentMode(Minecraft var1) {
      if (var1.screen != null && !(var1.screen instanceof InventoryScreen)) {
         if (this.phase != AutoArmourState.READY) {
            this.abortSilentEquip(var1);
         }

         MoveFix.setForced(false);
      } else {
         switch (OpaqueControlFlow.transformSwitchKey(this.phase.ordinal() ^ 1326342746)) {
            case 153850240:
               this.prepareSilentEquip(var1);
               break;
            case 153850244:
               this.closeSilentInventoryWhenReady(var1);
               break;
            case 153850270:
               this.equipSilentCandidates(var1);
         }

         boolean var27;
         if (this.getSetting("Bypass", true) && this.phase != AutoArmourState.READY) {
            var27 = true;
         } else {
            var27 = false;
         }

         MoveFix.setForced(var27);
      }
   }

   private void prepareSilentEquip(Minecraft var1) {
      this.candidates.clear();

      for (int var8 = 0; var8 < ARMOR_MENU_SLOT_BY_INDEX.length; var8++) {
         int var9 = this.findBestArmorInventorySlot(var1, var8);
         if (var9 != -1) {
            List var10000 = this.candidates;
            ArmorUpgradeCandidate var27 = new ArmorUpgradeCandidate(var8, var9);
            var10000.add(var27);
         }
      }

      if (!this.candidates.isEmpty()) {
         this.nextActionAtMillis = nowMillis() + this.randomizedDelay("Open Delay_lo", "Open Delay_hi");
         this.phase = AutoArmourState.WAITING_TO_EQUIP;
      }
   }

   private void equipSilentCandidates(Minecraft var1) {
      if (nowMillis() >= this.nextActionAtMillis) {
         for (ArmorUpgradeCandidate upgrade : this.candidates) {
            ItemStack var11 = var1.player.getInventory().getItem(upgrade.inventorySlotIndex);
            if (!var11.isEmpty() && this.isArmorForSlot(var11, EQUIPMENT_SLOT_BY_INDEX[upgrade.armorSlotIndex])) {
               EquipmentSlot var10000 = EQUIPMENT_SLOT_BY_INDEX[upgrade.armorSlotIndex];
               LocalPlayer var34 = var1.player;
               EquipmentSlot var48 = var10000;
               if (!var34.getItemBySlot(var48).isEmpty()) {
                  this.unequipCurrentArmor(var1, upgrade.armorSlotIndex);
               }

               this.equipCandidateArmor(var1, upgrade.inventorySlotIndex, upgrade.armorSlotIndex);
            }
         }

         this.candidates.clear();
         this.nextActionAtMillis = nowMillis() + this.randomizedDelay("Close Delay_lo", "Close Delay_hi");
         this.phase = AutoArmourState.WAITING_TO_CLOSE;
      }
   }

   private void closeSilentInventoryWhenReady(Minecraft var1) {
      if (nowMillis() >= this.nextActionAtMillis) {
         this.sendInventoryClose(var1);
         this.resetState();
      }
   }

   private int findBestArmorInventorySlot(Minecraft var1, int var2) {
      EquipmentSlot var6 = EQUIPMENT_SLOT_BY_INDEX[var2];
      ItemStack var10000 = var1.player.getItemBySlot(var6);
      int var8 = -1;
      ItemStack var48 = var10000;
      int var9 = this.overallArmorRating(var48);
      Inventory var10 = var1.player.getInventory();

      for (int var11 = 0; var11 < 2; var11++) {
         byte var46;
         if (var11 == 0) {
            var46 = 9;
         } else {
            var46 = 0;
         }

         byte var45;
         if (var11 == 0) {
            var45 = 36;
         } else {
            var45 = 9;
         }

         byte var13 = var45;

         for (int var14 = var46; var14 < var13; var14++) {
            ItemStack var15 = var10.getItem(var14);
            if (!var15.isEmpty() && this.isArmorForSlot(var15, var6)) {
               int var16 = this.armorRatingForSlot(var15, var6);
               if (var16 > var9) {
                  var9 = var16;
                  var8 = var14;
               }
            }
         }
      }

      return var8;
   }

   private boolean isArmorForSlot(ItemStack var1, EquipmentSlot var2) {
      if (var1.isEmpty()) {
         return false;
      } else {
         return switch (OpaqueControlFlow.transformSwitchKey(EquipmentSlotSwitchMap.BY_EQUIPMENT_SLOT[var2.ordinal()] ^ 1994688885)) {
            case 106609838 -> var1.is(ItemTags.FOOT_ARMOR);
            case 106609840 -> var1.is(ItemTags.LEG_ARMOR);
            case 106609842 -> var1.is(ItemTags.CHEST_ARMOR);
            case 106609844 -> var1.is(ItemTags.HEAD_ARMOR);
            default -> false;
         };
      }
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

   private void unequipCurrentArmor(Minecraft var1, int var2) {
      EquipmentSlot var13 = EQUIPMENT_SLOT_BY_INDEX[var2];
      int var14 = ARMOR_MENU_SLOT_BY_INDEX[var2];
      int var15 = var1.player.inventoryMenu.containerId;
      int var16 = var1.player.inventoryMenu.getStateId();
      HashGenerator var17 = var1.player.connection.decoratedHashOpsGenenerator();
      Int2ObjectArrayMap var34 = new Int2ObjectArrayMap();
      var34.put(var14, HashedStack.create(ItemStack.EMPTY, var17));
      ClientPacketListener var10000 = var1.player.connection;
      short var49 = (short)var14;
      ClickType var10 = ClickType.QUICK_MOVE;
      HashedStack var12 = HashedStack.EMPTY;
      ServerboundContainerClickPacket var44 = new ServerboundContainerClickPacket(var15, var16, var49, (byte)0, var10, var34, var12);
      var10000.send(var44);
      var1.player.setItemSlot(var13, ItemStack.EMPTY);
   }

   private void equipCandidateArmor(Minecraft var1, int var2, int var3) {
      EquipmentSlot var14 = EQUIPMENT_SLOT_BY_INDEX[var3];
      int var15 = ARMOR_MENU_SLOT_BY_INDEX[var3];
      int var16 = this.inventoryMenuSlot(var2);
      ItemStack var17 = var1.player.getInventory().getItem(var2);
      int var18 = var1.player.inventoryMenu.containerId;
      int var19 = var1.player.inventoryMenu.getStateId();
      HashGenerator var20 = var1.player.connection.decoratedHashOpsGenenerator();
      Int2ObjectArrayMap var43 = new Int2ObjectArrayMap();
      var43.put(var16, HashedStack.create(ItemStack.EMPTY, var20));
      var43.put(var15, HashedStack.create(var17, var20));
      ClientPacketListener var10000 = var1.player.connection;
      short var72 = (short)var16;
      ClickType var11 = ClickType.QUICK_MOVE;
      HashedStack var13 = HashedStack.EMPTY;
      ServerboundContainerClickPacket var61 = new ServerboundContainerClickPacket(var18, var19, var72, (byte)0, var11, var43, var13);
      var10000.send(var61);
      var1.player.getInventory().setItem(var2, ItemStack.EMPTY);
      var1.player.setItemSlot(var14, var17.copy());
   }

   private void sendInventoryClose(Minecraft var1) {
      ClientPacketListener var10000 = var1.player.connection;
      int var9 = var1.player.inventoryMenu.containerId;
      ServerboundContainerClosePacket var3 = new ServerboundContainerClosePacket(var9);
      var10000.send(var3);
   }

   private void abortSilentEquip(Minecraft var1) {
      if (this.phase != AutoArmourState.READY) {
         this.sendInventoryClose(var1);
      }

      MoveFix.setForced(false);
      this.resetState();
   }

   private void resetState() {
      this.phase = AutoArmourState.READY;
      this.nextActionAtMillis = 0L;
      this.candidates.clear();
   }

   private int inventoryMenuSlot(int var1) {
      int var5;
      if (var1 < 9) {
         var5 = var1 + 36;
      } else {
         var5 = var1;
      }

      return var5;
   }

   private int randomizedDelay(String var1, String var2) {
      int var7 = this.getSetting(var1, 0);
      int var8 = this.getSetting(var2, 0);
      return var7 >= var8 ? Math.max(0, var7) : var7 + delayRandom.nextInt(var8 - var7 + 1);
   }

   private static long nowMillis() {
      return System.currentTimeMillis();
   }

   @SuppressWarnings("unchecked")
   private static <T extends Throwable> RuntimeException sneakyThrow(Throwable exception) throws T {
      throw (T)exception;
   }

   static {
      int[] var3 = new int[]{5, 6, 7, 8};
      ARMOR_MENU_SLOT_BY_INDEX = var3;
      EquipmentSlot[] var5 = new EquipmentSlot[4];
      EquipmentSlot var17 = EquipmentSlot.HEAD;
      var5[0] = var17;
      EquipmentSlot var18 = EquipmentSlot.CHEST;
      var5[1] = var18;
      EquipmentSlot var19 = EquipmentSlot.LEGS;
      var5[2] = var19;
      EquipmentSlot var20 = EquipmentSlot.FEET;
      var5[3] = var20;
      EQUIPMENT_SLOT_BY_INDEX = var5;
      Random var6 = new Random();
      delayRandom = var6;
   }

   private static int fsmetzrvjgxfgiqb(int var0, int var1) {
      return var0 ^ var1;
   }
}
