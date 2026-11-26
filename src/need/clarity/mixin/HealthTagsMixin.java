package need.clarity.mixin;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import need.clarity.api.Modules;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({EntityRenderer.class})
public abstract class HealthTagsMixin {
   private static final Map<Class<?>, Field> NAME_TAG_FIELD = new ConcurrentHashMap<>();

   private static Field findNameTagField(EntityRenderState renderState) {
      return NAME_TAG_FIELD.computeIfAbsent(renderState.getClass(), renderStateClass -> {
         for (Class<?> currentType = renderStateClass; currentType != null && currentType != Object.class; currentType = currentType.getSuperclass()) {
            for (Field candidateField : currentType.getDeclaredFields()) {
               if (Component.class.isAssignableFrom(candidateField.getType())) {
                  candidateField.setAccessible(true);
                  return candidateField;
               }
            }
         }

         return null;
      });
   }

   @Inject(
      method = {"extractRenderState"},
      at = {@At("RETURN")}
   )
   private void clarity$appendHealthTag(Entity entity, EntityRenderState renderState, float partialTick, CallbackInfo callbackInfo) {
      if (Modules.healthTagsEnabled()) {
         if (entity instanceof LivingEntity livingEntity) {
            Minecraft minecraft = Minecraft.getInstance();
            if (entity != minecraft.player) {
               Field nameTagField = findNameTagField(renderState);
               if (nameTagField != null) {
                  try {
                     if (!(nameTagField.get(renderState) instanceof Component currentNameTag)) {
                        return;
                     }

                     int healthTagColor = Modules.healthTagsColor(livingEntity.getHealth(), livingEntity.getMaxHealth()) & 16777215;
                     MutableComponent healthTag = Component.literal("  " + Modules.healthTagsDisplayHp(livingEntity))
                        .setStyle(Style.EMPTY.withColor(healthTagColor));
                     nameTagField.set(renderState, currentNameTag.copy().append(healthTag));
                  } catch (Exception nameTagUpdateFailure) {
                  }
               }
            }
         }
      }
   }
}
