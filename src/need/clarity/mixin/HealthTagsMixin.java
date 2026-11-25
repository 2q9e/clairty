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

   private static Field findNameTagField(EntityRenderState var0) {
      return NAME_TAG_FIELD.computeIfAbsent(var0.getClass(), var0x -> {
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
   private void clarity$appendHealthTag(Entity var1, EntityRenderState var2, float var3, CallbackInfo var4) {
      if (Modules.healthTagsEnabled()) {
         if (var1 instanceof LivingEntity var5) {
            Minecraft var6 = Minecraft.getInstance();
            if (var1 != var6.player) {
               Field var7 = findNameTagField(var2);
               if (var7 != null) {
                  try {
                     if (!(var7.get(var2) instanceof Component var9)) {
                        return;
                     }

                     int var12 = Modules.healthTagsColor(var5.getHealth(), var5.getMaxHealth()) & 16777215;
                     MutableComponent var13 = Component.literal("  " + Modules.healthTagsDisplayHp(var5)).setStyle(Style.EMPTY.withColor(var12));
                     var7.set(var2, var9.copy().append(var13));
                  } catch (Exception var14) {
                  }
               }
            }
         }
      }
   }
}
