package need.clarity.clickgui;

import java.util.function.Consumer;

record ClickGui$Hit(
   float x,
   float y,
   float w,
   float h,
   float cx,
   float cy,
   float cw,
   float ch,
   int layer,
   Runnable click,
   Runnable right,
   Consumer<Float> wheel
) {

   boolean contains(float mouseX, float mouseY) {
      return mouseX >= this.x
         && mouseY >= this.y
         && mouseX <= this.x + this.w
         && mouseY <= this.y + this.h
         && mouseX >= this.cx
         && mouseY >= this.cy
         && mouseX <= this.cx + this.cw
         && mouseY <= this.cy + this.ch;
   }
}
