package need.clarity.clickgui;

import java.util.function.Consumer;

record ClickGui$Hit(
   float x,
   float y,
   float width,
   float height,
   float clipX,
   float clipY,
   float clipWidth,
   float clipHeight,
   int layer,
   Runnable clickAction,
   Runnable rightClickAction,
   Consumer<Float> scrollAction
) {

   boolean contains(float mouseX, float mouseY) {
      return mouseX >= this.x
         && mouseY >= this.y
         && mouseX <= this.x + this.width
         && mouseY <= this.y + this.height
         && mouseX >= this.clipX
         && mouseY >= this.clipY
         && mouseX <= this.clipX + this.clipWidth
         && mouseY <= this.clipY + this.clipHeight;
   }
}
