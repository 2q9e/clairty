package need.clarity.modules.visual;

import java.util.Objects;
import net.minecraft.world.phys.Vec3;

final class ProjectileFlightParameters {
   final Vec3 a;
   final Vec3 b;
   final double c;
   final double d;
   final double e;

   ProjectileFlightParameters(Vec3 start, Vec3 dir, double speed, double gravity, double drag) {
      this.a = start;
      this.b = dir;
      this.c = speed;
      this.d = gravity;
      this.e = drag;
   }

   public Vec3 c() {
      return this.a;
   }

   public Vec3 d() {
      return this.b;
   }

   public double e() {
      return this.c;
   }

   public double f() {
      return this.d;
   }

   public double g() {
      return this.e;
   }

   public Vec3 start() {
      return this.a;
   }

   public Vec3 dir() {
      return this.b;
   }

   public double speed() {
      return this.c;
   }

   public double gravity() {
      return this.d;
   }

   public double drag() {
      return this.e;
   }

   public final String a() {
      return this.toString();
   }

   public final int b() {
      return this.hashCode();
   }

   public final boolean a(Object var1) {
      return this.equals(var1);
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      }
      if (!(other instanceof ProjectileFlightParameters that)) {
         return false;
      }
      return Objects.equals(this.a, that.a)
         && Objects.equals(this.b, that.b)
         && Double.compare(this.c, that.c) == 0
         && Double.compare(this.d, that.d) == 0
         && Double.compare(this.e, that.e) == 0;
   }

   @Override
   public int hashCode() {
      return Objects.hash(this.a, this.b, this.c, this.d, this.e);
   }

   @Override
   public String toString() {
      return "ao[start=" + this.a
         + ", dir=" + this.b
         + ", speed=" + this.c
         + ", gravity=" + this.d
         + ", drag=" + this.e
         + "]";
   }
}
