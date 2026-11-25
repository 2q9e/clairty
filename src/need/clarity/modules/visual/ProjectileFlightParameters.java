package need.clarity.modules.visual;

import java.util.Objects;
import net.minecraft.world.phys.Vec3;

final class ProjectileFlightParameters {
   final Vec3 startPosition;
   final Vec3 initialDirection;
   final double initialSpeed;
   final double gravityPerTick;
   final double dragPerTick;

   ProjectileFlightParameters(Vec3 startPosition, Vec3 initialDirection, double initialSpeed, double gravityPerTick, double dragPerTick) {
      this.startPosition = startPosition;
      this.initialDirection = initialDirection;
      this.initialSpeed = initialSpeed;
      this.gravityPerTick = gravityPerTick;
      this.dragPerTick = dragPerTick;
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      }
      if (!(other instanceof ProjectileFlightParameters that)) {
         return false;
      }
      return Objects.equals(this.startPosition, that.startPosition)
         && Objects.equals(this.initialDirection, that.initialDirection)
         && Double.compare(this.initialSpeed, that.initialSpeed) == 0
         && Double.compare(this.gravityPerTick, that.gravityPerTick) == 0
         && Double.compare(this.dragPerTick, that.dragPerTick) == 0;
   }

   @Override
   public int hashCode() {
      return Objects.hash(this.startPosition, this.initialDirection, this.initialSpeed, this.gravityPerTick, this.dragPerTick);
   }

   @Override
   public String toString() {
      return "ProjectileFlightParameters[startPosition=" + this.startPosition
         + ", initialDirection=" + this.initialDirection
         + ", initialSpeed=" + this.initialSpeed
         + ", gravityPerTick=" + this.gravityPerTick
         + ", dragPerTick=" + this.dragPerTick
         + "]";
   }
}
