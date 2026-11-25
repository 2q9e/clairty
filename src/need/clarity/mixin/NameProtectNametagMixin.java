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

   private static Field cl$npFindNameTagField(EntityRenderState var0) {
      return NP_NAME_TAG_FIELD.computeIfAbsent(var0.getClass(), var0x -> {
         for (Class var1 = var0x; var1 != null && var1 != Object.class; var1 = var1.getSuperclass()) {
            for (Field var5 : var1.getDeclaredFields()) {
               if (Component.class.isAssignableFrom(var5.getType())) {
                  var5.setAccessible(true);
                  return var5;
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
   private void cl$nameProtectNametag(Entity var1, EntityRenderState var2, float var3, CallbackInfo var4) {
      if (Modules.nameProtectEnabled()) {
         Minecraft var5 = Minecraft.getInstance();
         if (var1 == var5.player) {
            Field var6 = cl$npFindNameTagField(var2);
            if (var6 != null) {
               try {
                  if (!(var6.get(var2) instanceof Component var8)) {
                     return;
                  }

                  Component var9 = Modules.nameProtectReplaceInTree(var8);
                  if (var9 != var8) {
                     var6.set(var2, var9);
                  }
               } catch (Exception var10) {
               }
            }
         }
      }
   }
}
