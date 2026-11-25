package need.clarity.clickgui;

import java.util.ArrayList;
import java.util.List;

public final class GuiData$Module {
   public final String name;
   public final String description;
   public final String category;
   public final List<GuiData$Setting> settings = new ArrayList<>();

   GuiData$Module(String var1, String var2, String var3) {
      this.name = var1;
      this.description = var2;
      this.category = var3;
   }
}
