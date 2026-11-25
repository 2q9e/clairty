package need.clarity.clickgui;

final class Icons {
   private Icons() {
   }

   static void draw(Canvas canvas, String iconName, float centerX, float centerY, float size, int color) {
      float strokeWidth = Math.max(1.2F, size * 0.11F);
      switch (iconName) {
         case "Combat":
            canvas.ring(centerX, centerY, size * 0.36F, strokeWidth, color);
            canvas.line(centerX - size * 0.5F, centerY, centerX - size * 0.18F, centerY, strokeWidth, color);
            canvas.line(centerX + size * 0.18F, centerY, centerX + size * 0.5F, centerY, strokeWidth, color);
            canvas.line(centerX, centerY - size * 0.5F, centerX, centerY - size * 0.18F, strokeWidth, color);
            canvas.line(centerX, centerY + size * 0.18F, centerX, centerY + size * 0.5F, strokeWidth, color);
            canvas.circle(centerX, centerY, size * 0.07F, color);
            break;
         case "Utility":
            canvas.ring(centerX, centerY, size * 0.22F, strokeWidth, color);

            for (int utilityTickIndex = 0; utilityTickIndex < 8; utilityTickIndex++) {
               double tickAngle = utilityTickIndex * Math.PI / 4.0;
               canvas.line(
                  centerX + (float)Math.cos(tickAngle) * size * 0.3F,
                  centerY + (float)Math.sin(tickAngle) * size * 0.3F,
                  centerX + (float)Math.cos(tickAngle) * size * 0.44F,
                  centerY + (float)Math.sin(tickAngle) * size * 0.44F,
                  strokeWidth * 1.3F,
                  color
               );
            }
            break;
         case "Movement":
            for (int movementChevronIndex = 0; movementChevronIndex < 2; movementChevronIndex++) {
               float movementOffsetX = (movementChevronIndex - 0.5F) * size * 0.28F;
               canvas.line(centerX + movementOffsetX - size * 0.14F, centerY - size * 0.3F, centerX + movementOffsetX + size * 0.14F, centerY, strokeWidth, color);
               canvas.line(centerX + movementOffsetX + size * 0.14F, centerY, centerX + movementOffsetX - size * 0.14F, centerY + size * 0.3F, strokeWidth, color);
            }
            break;
         case "Visual":
            canvas.arc(centerX, centerY + size * 0.32F, size * 0.48F, -2.576106F, -0.56548667F, strokeWidth, color);
            canvas.arc(centerX, centerY - size * 0.32F, size * 0.48F, 0.56548667F, 2.576106F, strokeWidth, color);
            canvas.circle(centerX, centerY, size * 0.14F, color);
            break;
         case "Themes":
            canvas.circle(centerX - size * 0.18F, centerY - size * 0.12F, size * 0.13F, color);
            canvas.circle(centerX + size * 0.18F, centerY - size * 0.12F, size * 0.13F, Theme.withAlpha(color, 0.7F));
            canvas.circle(centerX, centerY + size * 0.2F, size * 0.13F, Theme.withAlpha(color, 0.45F));
            break;
         case "Profiles":
            canvas.stroke(centerX - size * 0.32F, centerY - size * 0.28F, size * 0.64F, size * 0.22F, size * 0.06F, strokeWidth, color);
            canvas.stroke(centerX - size * 0.32F, centerY - size * 0.02F, size * 0.64F, size * 0.22F, size * 0.06F, strokeWidth, Theme.withAlpha(color, 0.75F));
            canvas.stroke(centerX - size * 0.32F, centerY + size * 0.24F, size * 0.64F, size * 0.08F, size * 0.04F, strokeWidth, Theme.withAlpha(color, 0.5F));
            break;
         case "Binds":
            canvas.stroke(centerX - size * 0.36F, centerY - size * 0.3F, size * 0.72F, size * 0.6F, size * 0.12F, strokeWidth, color);
            canvas.line(centerX - size * 0.16F, centerY + size * 0.1F, centerX + size * 0.16F, centerY + size * 0.1F, strokeWidth, color);
            break;
         case "Servers":
            canvas.ring(centerX, centerY, size * 0.38F, strokeWidth, color);
            canvas.line(centerX - size * 0.38F, centerY, centerX + size * 0.38F, centerY, strokeWidth, color);
            canvas.arc(centerX, centerY, size * 0.38F, (float) (-Math.PI / 2), (float) (Math.PI / 2), strokeWidth * 0.01F, 0);
            canvas.stroke(centerX - size * 0.16F, centerY - size * 0.38F, size * 0.32F, size * 0.76F, size * 0.16F, strokeWidth, color);
            break;
         case "GUI":
            for (int guiRowIndex = -1; guiRowIndex <= 1; guiRowIndex++) {
               float guiRowY = centerY + guiRowIndex * size * 0.24F;
               canvas.line(centerX - size * 0.36F, guiRowY, centerX + size * 0.36F, guiRowY, strokeWidth, Theme.withAlpha(color, 0.55F));
               canvas.circle(centerX + (guiRowIndex == 0 ? size * 0.14F : -size * 0.16F + guiRowIndex * size * 0.05F), guiRowY, size * 0.1F, color);
            }
            break;
         case "search":
            canvas.ring(centerX - size * 0.08F, centerY - size * 0.08F, size * 0.26F, strokeWidth, color);
            canvas.line(centerX + size * 0.12F, centerY + size * 0.12F, centerX + size * 0.34F, centerY + size * 0.34F, strokeWidth * 1.2F, color);
            break;
         case "chevron":
            canvas.line(centerX - size * 0.12F, centerY - size * 0.24F, centerX + size * 0.12F, centerY, strokeWidth, color);
            canvas.line(centerX + size * 0.12F, centerY, centerX - size * 0.12F, centerY + size * 0.24F, strokeWidth, color);
            break;
         case "down":
            canvas.line(centerX - size * 0.24F, centerY - size * 0.1F, centerX, centerY + size * 0.14F, strokeWidth, color);
            canvas.line(centerX, centerY + size * 0.14F, centerX + size * 0.24F, centerY - size * 0.1F, strokeWidth, color);
            break;
         case "close":
            canvas.line(centerX - size * 0.22F, centerY - size * 0.22F, centerX + size * 0.22F, centerY + size * 0.22F, strokeWidth, color);
            canvas.line(centerX + size * 0.22F, centerY - size * 0.22F, centerX - size * 0.22F, centerY + size * 0.22F, strokeWidth, color);
            break;
         case "check":
            canvas.line(centerX - size * 0.26F, centerY, centerX - size * 0.06F, centerY + size * 0.2F, strokeWidth * 1.3F, color);
            canvas.line(centerX - size * 0.06F, centerY + size * 0.2F, centerX + size * 0.28F, centerY - size * 0.2F, strokeWidth * 1.3F, color);
            break;
         case "reset":
            canvas.arc(centerX, centerY, size * 0.3F, (float) (-Math.PI * 3.0 / 5.0), (float) (Math.PI * 11.0 / 10.0), strokeWidth, color);
            canvas.line(centerX - size * 0.3F, centerY - size * 0.28F, centerX - size * 0.12F, centerY - size * 0.26F, strokeWidth, color);
            break;
         default:
            canvas.circle(centerX, centerY, size * 0.16F, color);
      }
   }
}
