package need.clarity.mixin;

import need.clarity.api.Modules;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerboundInteractPacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({Connection.class})
public class CrystalOptimizerMixin {
   @Inject(
      method = {"send(Lnet/minecraft/network/protocol/Packet;)V"},
      at = {@At("HEAD")}
   )
   private void clarity$onPacketSend(Packet<?> var1, CallbackInfo var2) {
      if (var1 instanceof ServerboundInteractPacket var4 && this.clarity$isAttackPacket(var4)) {
         int var5 = this.clarity$entityId(var4);
         if (Modules.crystalOptimizerActive()) {
            Minecraft var10 = Minecraft.getInstance();
            if (var10.level != null) {
               if (var10.level.getEntity(var5) instanceof EndCrystal var6) {
                  LocalPlayer var7 = var10.player;
                  if (var7 != null) {
                     if (this.clarity$canDestroyCrystal(var7)) {
                        this.clarity$destroyCrystal(var6);
                        this.clarity$retargetCrosshair(var10, var6);
                     }
                  }
               }
            }
         }
      }
   }

   @Unique
   private boolean clarity$isAttackPacket(ServerboundInteractPacket packet) {
      boolean[] attack = {false};
      packet.dispatch(new ServerboundInteractPacket.Handler() {
         @Override
         public void onInteraction(InteractionHand hand) {
         }

         @Override
         public void onInteraction(InteractionHand hand, Vec3 location) {
         }

         @Override
         public void onAttack() {
            attack[0] = true;
         }
      });
      return attack[0];
   }

   @Unique
   private int clarity$entityId(ServerboundInteractPacket packet) {
      for (Field field : ServerboundInteractPacket.class.getDeclaredFields()) {
         if (field.getType() == int.class && !Modifier.isStatic(field.getModifiers())) {
            try {
               if (field.trySetAccessible()) {
                  return field.getInt(packet);
               }
            } catch (IllegalAccessException ignored) {
            }
         }
      }

      return Integer.MIN_VALUE;
   }

   @Unique
   private boolean clarity$canDestroyCrystal(LocalPlayer var1) {
      double var2 = var1.getAttributeBaseValue(Attributes.ATTACK_DAMAGE);
      var2 += this.clarity$getWeaponDamage(var1.getMainHandItem());
      MobEffectInstance var4 = var1.getEffect(MobEffects.STRENGTH);
      if (var4 != null) {
         var2 += 3.0 * (var4.getAmplifier() + 1);
      }

      MobEffectInstance var5 = var1.getEffect(MobEffects.WEAKNESS);
      if (var5 != null) {
         var2 -= 4.0 * (var5.getAmplifier() + 1);
      }

      return var2 > 0.0;
   }

   @Unique
   private double clarity$getWeaponDamage(ItemStack var1) {
      if (var1.isEmpty()) {
         return 0.0;
      } else {
         double[] var2 = new double[]{0.0};
         var1.forEachModifier(EquipmentSlot.MAINHAND, (var1x, var2x) -> {
            if (Attributes.ATTACK_DAMAGE.equals(var1x)) {
               var2[0] += var2x.amount();
            }
         });
         return var2[0];
      }
   }

   @Unique
   private void clarity$destroyCrystal(EndCrystal var1) {
      var1.remove(RemovalReason.KILLED);
      var1.gameEvent(GameEvent.ENTITY_DIE);
   }

   @Unique
   private void clarity$retargetCrosshair(Minecraft var1, EndCrystal var2) {
      LocalPlayer var3 = var1.player;
      if (var3 != null && var1.hitResult != null && var1.crosshairPickEntity == var2) {
         HitResult var4 = var3.pick(var3.blockInteractionRange(), 1.0F, false);
         var1.crosshairPickEntity = null;
         var1.hitResult = var4;
      }
   }
}
