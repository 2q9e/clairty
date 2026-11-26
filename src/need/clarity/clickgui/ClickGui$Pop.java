package need.clarity.clickgui;

import java.util.List;
import java.util.function.Consumer;

final class ClickGui$Pop {
   final ClickGui parentGui;
   final String id;
   final boolean color;
   float x;
   float y;
   float width;
   float height;
   List<String> options;
   String current;
   Consumer<String> selectionCallback;
   String module;
   String settingName;
   float scrollY;
   float scrollTarget;
   final float openedAt;
   final TextField filter;
   float[] hsv;

   ClickGui$Pop(ClickGui parentGui, String popupId, boolean colorPicker) {
      this.parentGui = parentGui;
      this.scrollY = 0.0F;
      this.scrollTarget = 0.0F;
      this.openedAt = this.parentGui.elapsedTimeSeconds;
      this.filter = new TextField(24);
      this.id = popupId;
      this.color = colorPicker;
   }
}
