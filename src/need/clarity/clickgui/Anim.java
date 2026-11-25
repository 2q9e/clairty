package need.clarity.clickgui;

import java.util.HashMap;
import java.util.Map;

public final class Anim {
   private final Map<String, Anim$Val> vals = new HashMap<>();
   private float dt = 0.016666668F;
   private float speed = 1.0F;
   private boolean active;

   public void frame(float var1, float var2) {
      this.dt = Math.max(0.0F, Math.min(var1, 0.05F));
      this.speed = Math.max(0.1F, var2);
      this.active = false;
   }

   public boolean busy() {
      return this.active;
   }

   public float to(String var1, float var2, float var3) {
      Anim$Val var4 = this.vals.computeIfAbsent(var1, var0 -> new Anim$Val());
      if (!var4.init) {
         var4.v = var2;
         var4.init = true;
         return var2;
      } else {
         float var5 = 1.0F - (float)Math.exp(-var3 * this.speed * this.dt);
         var4.v = var4.v + (var2 - var4.v) * var5;
         if (Math.abs(var2 - var4.v) < 0.001F) {
            var4.v = var2;
         } else {
            this.active = true;
         }

         return var4.v;
      }
   }

   public float from(String var1, float var2, float var3, float var4) {
      Anim$Val var5 = this.vals.get(var1);
      if (var5 == null) {
         var5 = new Anim$Val();
         var5.v = var2;
         var5.init = true;
         this.vals.put(var1, var5);
      }

      return this.to(var1, var3, var4);
   }

   public float spring(String var1, float var2, float var3, float var4) {
      Anim$Val var5 = this.vals.computeIfAbsent(var1, var0 -> new Anim$Val());
      if (!var5.init) {
         var5.v = var2;
         var5.init = true;
         return var2;
      } else {
         float var6 = this.dt * this.speed;
         int var7 = Math.max(1, (int)Math.ceil(var6 / 0.008F));
         float var8 = var6 / var7;

         for (int var9 = 0; var9 < var7; var9++) {
            float var10 = (var2 - var5.v) * var3 - var5.vel * var4;
            var5.vel += var10 * var8;
            var5.v = var5.v + var5.vel * var8;
         }

         if (Math.abs(var2 - var5.v) < 0.001F && Math.abs(var5.vel) < 0.001F) {
            var5.v = var2;
            var5.vel = 0.0F;
         } else {
            this.active = true;
         }

         return var5.v;
      }
   }

   public void set(String var1, float var2) {
      Anim$Val var3 = this.vals.computeIfAbsent(var1, var0 -> new Anim$Val());
      var3.v = var2;
      var3.vel = 0.0F;
      var3.init = true;
   }

   public void reset(String var1) {
      this.vals.remove(var1);
   }

   public void resetPrefix(String var1) {
      this.vals.keySet().removeIf(var1x -> var1x.startsWith(var1));
   }

   public static float ease(float var0) {
      var0 = Math.max(0.0F, Math.min(1.0F, var0));
      return var0 * var0 * (3.0F - 2.0F * var0);
   }

   public static float easeOutBack(float var0) {
      var0 = Math.max(0.0F, Math.min(1.0F, var0));
      float var1 = 1.70158F;
      float var2 = var1 + 1.0F;
      return 1.0F + var2 * (float)Math.pow(var0 - 1.0F, 3.0) + var1 * (float)Math.pow(var0 - 1.0F, 2.0);
   }

   public static float easeOutCubic(float var0) {
      var0 = Math.max(0.0F, Math.min(1.0F, var0));
      return 1.0F - (float)Math.pow(1.0F - var0, 3.0);
   }
}
