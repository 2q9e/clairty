package need.clarity.clickgui;

import java.util.ArrayList;
import java.util.List;

public final class GuiData$Module {
   public final String name;
   public final String description;
   public final String category;
   public final List<GuiData$Setting> settings = new ArrayList<>();

   GuiData$Module(String name, String description, String category) {
      this.name = name;
      this.description = description;
      this.category = category;
   }
}
