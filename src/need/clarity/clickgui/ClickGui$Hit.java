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

   boolean contains(float var1, float var2) {
      return var1 >= this.x
         && var2 >= this.y
         && var1 <= this.x + this.w
         && var2 <= this.y + this.h
         && var1 >= this.cx
         && var2 >= this.cy
         && var1 <= this.cx + this.cw
         && var2 <= this.cy + this.ch;
   }
}
