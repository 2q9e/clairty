package need.clarity.mixin;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import need.clarity.api.Modules;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
   value = {EntityRenderer.class},
   priority = 900
)
public abstract class NameProtectNametagMixin {
   private static final Map<Class<?>, Field> NP_NAME_TAG_FIELD = new ConcurrentHashMap<>();

   private static Field cl$npFindNameTagField(EntityRenderState renderState) {
      return NP_NAME_TAG_FIELD.computeIfAbsent(renderState.getClass(), stateClass -> {
         for (Class<?> currentClass = stateClass; currentClass != null && currentClass != Object.class; currentClass = currentClass.getSuperclass()) {
            for (Field field : currentClass.getDeclaredFields()) {
               if (Component.class.isAssignableFrom(field.getType())) {
                  field.setAccessible(true);
                  return field;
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
   private void cl$nameProtectNametag(Entity entity, EntityRenderState renderState, float partialTick, CallbackInfo callbackInfo) {
      if (Modules.nameProtectEnabled()) {
         Minecraft minecraft = Minecraft.getInstance();
         if (entity == minecraft.player) {
            Field nameTagField = cl$npFindNameTagField(renderState);
            if (nameTagField != null) {
               try {
                  if (!(nameTagField.get(renderState) instanceof Component originalName)) {
                     return;
                  }

                  Component protectedName = Modules.nameProtectReplaceInTree(originalName);
                  if (protectedName != originalName) {
                     nameTagField.set(renderState, protectedName);
                  }
               } catch (Exception ignored) {
               }
            }
         }
      }
   }
}
