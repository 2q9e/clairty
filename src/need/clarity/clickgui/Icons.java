package need.clarity.clickgui;

final class Icons {
   private Icons() {
   }

   static void draw(Canvas var0, String var1, float var2, float var3, float var4, int var5) {
      float var6 = Math.max(1.2F, var4 * 0.11F);
      switch (var1) {
         case "Combat":
            var0.ring(var2, var3, var4 * 0.36F, var6, var5);
            var0.line(var2 - var4 * 0.5F, var3, var2 - var4 * 0.18F, var3, var6, var5);
            var0.line(var2 + var4 * 0.18F, var3, var2 + var4 * 0.5F, var3, var6, var5);
            var0.line(var2, var3 - var4 * 0.5F, var2, var3 - var4 * 0.18F, var6, var5);
            var0.line(var2, var3 + var4 * 0.18F, var2, var3 + var4 * 0.5F, var6, var5);
            var0.circle(var2, var3, var4 * 0.07F, var5);
            break;
         case "Utility":
            var0.ring(var2, var3, var4 * 0.22F, var6, var5);

            for (int var13 = 0; var13 < 8; var13++) {
               double var15 = var13 * Math.PI / 4.0;
               var0.line(
                  var2 + (float)Math.cos(var15) * var4 * 0.3F,
                  var3 + (float)Math.sin(var15) * var4 * 0.3F,
                  var2 + (float)Math.cos(var15) * var4 * 0.44F,
                  var3 + (float)Math.sin(var15) * var4 * 0.44F,
                  var6 * 1.3F,
                  var5
               );
            }
            break;
         case "Movement":
            for (int var12 = 0; var12 < 2; var12++) {
               float var14 = (var12 - 0.5F) * var4 * 0.28F;
               var0.line(var2 + var14 - var4 * 0.14F, var3 - var4 * 0.3F, var2 + var14 + var4 * 0.14F, var3, var6, var5);
               var0.line(var2 + var14 + var4 * 0.14F, var3, var2 + var14 - var4 * 0.14F, var3 + var4 * 0.3F, var6, var5);
            }
            break;
         case "Visual":
            var0.arc(var2, var3 + var4 * 0.32F, var4 * 0.48F, -2.576106F, -0.56548667F, var6, var5);
            var0.arc(var2, var3 - var4 * 0.32F, var4 * 0.48F, 0.56548667F, 2.576106F, var6, var5);
            var0.circle(var2, var3, var4 * 0.14F, var5);
            break;
         case "Themes":
            var0.circle(var2 - var4 * 0.18F, var3 - var4 * 0.12F, var4 * 0.13F, var5);
            var0.circle(var2 + var4 * 0.18F, var3 - var4 * 0.12F, var4 * 0.13F, Theme.a(var5, 0.7F));
            var0.circle(var2, var3 + var4 * 0.2F, var4 * 0.13F, Theme.a(var5, 0.45F));
            break;
         case "Profiles":
            var0.stroke(var2 - var4 * 0.32F, var3 - var4 * 0.28F, var4 * 0.64F, var4 * 0.22F, var4 * 0.06F, var6, var5);
            var0.stroke(var2 - var4 * 0.32F, var3 - var4 * 0.02F, var4 * 0.64F, var4 * 0.22F, var4 * 0.06F, var6, Theme.a(var5, 0.75F));
            var0.stroke(var2 - var4 * 0.32F, var3 + var4 * 0.24F, var4 * 0.64F, var4 * 0.08F, var4 * 0.04F, var6, Theme.a(var5, 0.5F));
            break;
         case "Binds":
            var0.stroke(var2 - var4 * 0.36F, var3 - var4 * 0.3F, var4 * 0.72F, var4 * 0.6F, var4 * 0.12F, var6, var5);
            var0.line(var2 - var4 * 0.16F, var3 + var4 * 0.1F, var2 + var4 * 0.16F, var3 + var4 * 0.1F, var6, var5);
            break;
         case "Servers":
            var0.ring(var2, var3, var4 * 0.38F, var6, var5);
            var0.line(var2 - var4 * 0.38F, var3, var2 + var4 * 0.38F, var3, var6, var5);
            var0.arc(var2, var3, var4 * 0.38F, (float) (-Math.PI / 2), (float) (Math.PI / 2), var6 * 0.01F, 0);
            var0.stroke(var2 - var4 * 0.16F, var3 - var4 * 0.38F, var4 * 0.32F, var4 * 0.76F, var4 * 0.16F, var6, var5);
            break;
         case "GUI":
            for (int var9 = -1; var9 <= 1; var9++) {
               float var10 = var3 + var9 * var4 * 0.24F;
               var0.line(var2 - var4 * 0.36F, var10, var2 + var4 * 0.36F, var10, var6, Theme.a(var5, 0.55F));
               var0.circle(var2 + (var9 == 0 ? var4 * 0.14F : -var4 * 0.16F + var9 * var4 * 0.05F), var10, var4 * 0.1F, var5);
            }
            break;
         case "search":
            var0.ring(var2 - var4 * 0.08F, var3 - var4 * 0.08F, var4 * 0.26F, var6, var5);
            var0.line(var2 + var4 * 0.12F, var3 + var4 * 0.12F, var2 + var4 * 0.34F, var3 + var4 * 0.34F, var6 * 1.2F, var5);
            break;
         case "chevron":
            var0.line(var2 - var4 * 0.12F, var3 - var4 * 0.24F, var2 + var4 * 0.12F, var3, var6, var5);
            var0.line(var2 + var4 * 0.12F, var3, var2 - var4 * 0.12F, var3 + var4 * 0.24F, var6, var5);
            break;
         case "down":
            var0.line(var2 - var4 * 0.24F, var3 - var4 * 0.1F, var2, var3 + var4 * 0.14F, var6, var5);
            var0.line(var2, var3 + var4 * 0.14F, var2 + var4 * 0.24F, var3 - var4 * 0.1F, var6, var5);
            break;
         case "close":
            var0.line(var2 - var4 * 0.22F, var3 - var4 * 0.22F, var2 + var4 * 0.22F, var3 + var4 * 0.22F, var6, var5);
            var0.line(var2 + var4 * 0.22F, var3 - var4 * 0.22F, var2 - var4 * 0.22F, var3 + var4 * 0.22F, var6, var5);
            break;
         case "check":
            var0.line(var2 - var4 * 0.26F, var3, var2 - var4 * 0.06F, var3 + var4 * 0.2F, var6 * 1.3F, var5);
            var0.line(var2 - var4 * 0.06F, var3 + var4 * 0.2F, var2 + var4 * 0.28F, var3 - var4 * 0.2F, var6 * 1.3F, var5);
            break;
         case "reset":
            var0.arc(var2, var3, var4 * 0.3F, (float) (-Math.PI * 3.0 / 5.0), (float) (Math.PI * 11.0 / 10.0), var6, var5);
            var0.line(var2 - var4 * 0.3F, var3 - var4 * 0.28F, var2 - var4 * 0.12F, var3 - var4 * 0.26F, var6, var5);
            break;
         default:
            var0.circle(var2, var3, var4 * 0.16F, var5);
      }
   }
}
