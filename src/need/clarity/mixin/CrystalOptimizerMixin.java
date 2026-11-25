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
   private void clarity$onPacketSend(Packet<?> packet, CallbackInfo callbackInfo) {
      if (packet instanceof ServerboundInteractPacket interactPacket && this.clarity$isAttackPacket(interactPacket)) {
         int targetEntityId = this.clarity$entityId(interactPacket);
         if (Modules.crystalOptimizerActive()) {
            Minecraft minecraft = Minecraft.getInstance();
            if (minecraft.level != null) {
               if (minecraft.level.getEntity(targetEntityId) instanceof EndCrystal crystal) {
                  LocalPlayer player = minecraft.player;
                  if (player != null) {
                     if (this.clarity$canDestroyCrystal(player)) {
                        this.clarity$destroyCrystal(crystal);
                        this.clarity$retargetCrosshair(minecraft, crystal);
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
   private boolean clarity$canDestroyCrystal(LocalPlayer player) {
      double attackDamage = player.getAttributeBaseValue(Attributes.ATTACK_DAMAGE);
      attackDamage += this.clarity$getWeaponDamage(player.getMainHandItem());
      MobEffectInstance strengthEffect = player.getEffect(MobEffects.STRENGTH);
      if (strengthEffect != null) {
         attackDamage += 3.0 * (strengthEffect.getAmplifier() + 1);
      }

      MobEffectInstance weaknessEffect = player.getEffect(MobEffects.WEAKNESS);
      if (weaknessEffect != null) {
         attackDamage -= 4.0 * (weaknessEffect.getAmplifier() + 1);
      }

      return attackDamage > 0.0;
   }

   @Unique
   private double clarity$getWeaponDamage(ItemStack itemStack) {
      if (itemStack.isEmpty()) {
         return 0.0;
      } else {
         double[] bonusDamage = new double[]{0.0};
         itemStack.forEachModifier(EquipmentSlot.MAINHAND, (attribute, modifier) -> {
            if (Attributes.ATTACK_DAMAGE.equals(attribute)) {
               bonusDamage[0] += modifier.amount();
            }
         });
         return bonusDamage[0];
      }
   }

   @Unique
   private void clarity$destroyCrystal(EndCrystal crystal) {
      crystal.remove(RemovalReason.KILLED);
      crystal.gameEvent(GameEvent.ENTITY_DIE);
   }

   @Unique
   private void clarity$retargetCrosshair(Minecraft minecraft, EndCrystal crystal) {
      LocalPlayer player = minecraft.player;
      if (player != null && minecraft.hitResult != null && minecraft.crosshairPickEntity == crystal) {
         HitResult hitResult = player.pick(player.blockInteractionRange(), 1.0F, false);
         minecraft.crosshairPickEntity = null;
         minecraft.hitResult = hitResult;
      }
   }
}
