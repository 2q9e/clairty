package need.clarity.clickgui;

import java.util.HashMap;
import java.util.Map;

public final class Anim {
   private final Map<String, Anim.Val> animationValues = new HashMap<>();
   private float deltaTimeSeconds = 0.016666668F;
   private float speed = 1.0F;
   private boolean active;

   public void frame(float deltaTime, float speedMultiplier) {
      this.deltaTimeSeconds = Math.max(0.0F, Math.min(deltaTime, 0.05F));
      this.speed = Math.max(0.1F, speedMultiplier);
      this.active = false;
   }

   public boolean busy() {
      return this.active;
   }

   public float to(String key, float targetValue, float responseRate) {
      Anim.Val value = this.animationValues.computeIfAbsent(key, animationKey -> new Anim.Val());
      if (!value.initialized) {
         value.currentValue = targetValue;
         value.initialized = true;
         return targetValue;
      } else {
         float interpolationAmount = 1.0F - (float)Math.exp(-responseRate * this.speed * this.deltaTimeSeconds);
         value.currentValue = value.currentValue + (targetValue - value.currentValue) * interpolationAmount;
         if (Math.abs(targetValue - value.currentValue) < 0.001F) {
            value.currentValue = targetValue;
         } else {
            this.active = true;
         }

         return value.currentValue;
      }
   }

   public float from(String key, float startValue, float targetValue, float responseRate) {
      Anim.Val value = this.animationValues.get(key);
      if (value == null) {
         value = new Anim.Val();
         value.currentValue = startValue;
         value.initialized = true;
         this.animationValues.put(key, value);
      }

      return this.to(key, targetValue, responseRate);
   }

   public float spring(String key, float targetValue, float springStrength, float damping) {
      Anim.Val value = this.animationValues.computeIfAbsent(key, animationKey -> new Anim.Val());
      if (!value.initialized) {
         value.currentValue = targetValue;
         value.initialized = true;
         return targetValue;
      } else {
         float scaledDeltaTime = this.deltaTimeSeconds * this.speed;
         int substepCount = Math.max(1, (int)Math.ceil(scaledDeltaTime / 0.008F));
         float substepDuration = scaledDeltaTime / substepCount;

         for (int stepIndex = 0; stepIndex < substepCount; stepIndex++) {
            float acceleration = (targetValue - value.currentValue) * springStrength - value.velocity * damping;
            value.velocity += acceleration * substepDuration;
            value.currentValue = value.currentValue + value.velocity * substepDuration;
         }

         if (Math.abs(targetValue - value.currentValue) < 0.001F && Math.abs(value.velocity) < 0.001F) {
            value.currentValue = targetValue;
            value.velocity = 0.0F;
         } else {
            this.active = true;
         }

         return value.currentValue;
      }
   }

   public void set(String key, float value) {
      Anim.Val animationValue = this.animationValues.computeIfAbsent(key, animationKey -> new Anim.Val());
      animationValue.currentValue = value;
      animationValue.velocity = 0.0F;
      animationValue.initialized = true;
   }

   public void reset(String key) {
      this.animationValues.remove(key);
   }

   public void resetPrefix(String keyPrefix) {
      this.animationValues.keySet().removeIf(key -> key.startsWith(keyPrefix));
   }

   public static float ease(float progress) {
      progress = Math.max(0.0F, Math.min(1.0F, progress));
      return progress * progress * (3.0F - 2.0F * progress);
   }

   public static float easeOutBack(float progress) {
      progress = Math.max(0.0F, Math.min(1.0F, progress));
      float overshoot = 1.70158F;
      float overshootControl = overshoot + 1.0F;
      return 1.0F + overshootControl * (float)Math.pow(progress - 1.0F, 3.0) + overshoot * (float)Math.pow(progress - 1.0F, 2.0);
   }

   public static float easeOutCubic(float progress) {
      progress = Math.max(0.0F, Math.min(1.0F, progress));
      return 1.0F - (float)Math.pow(1.0F - progress, 3.0);
   }

   static final class Val {
      float currentValue;
      float velocity;
      boolean initialized;

      Val() {
      }
   }
}
