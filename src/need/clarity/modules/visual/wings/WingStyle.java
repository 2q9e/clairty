package need.clarity.modules.visual.wings;

import need.clarity.util.OpaqueControlFlow;

public enum WingStyle {
   ANGEL("Angel", 0.6),
   DRAGON("Dragon", 0.64),
   BUTTERFLY("Butterfly", 1.05),
   PHOENIX("Phoenix", 0.42),
   CRYSTAL("Crystal", 0.62),
   CYBER("Cyber", 0.52),
   FAIRY("Fairy", 0.66),
   CLASSIC("Classic", 1.0);

   public final String displayName;
   public final double scale;

   private WingStyle(String displayName, double scale) {
      this.displayName = displayName;
      this.scale = scale;
   }

   public static WingStyle fromName(String name) {
      if (name != null) {
         for (WingStyle style : values()) {
            if (style.displayName.equalsIgnoreCase(name)) {
               return style;
            }
         }
      }

      return ANGEL;
   }

   public void render(WingRenderSink sink) {
      switch (OpaqueControlFlow.transformSwitchKey(this.ordinal() ^ 1946538353)) {
         case 13316553:
            need.clarity.modules.visual.wings.WingMeshBuilder.d(sink);
            break;
         case 13316555:
            need.clarity.modules.visual.wings.WingMeshBuilder.c(sink);
            break;
         case 13316556:
            need.clarity.modules.visual.wings.WingMeshBuilder.b(sink);
            break;
         case 13316559:
            need.clarity.modules.visual.wings.WingMeshBuilder.a(sink);
            break;
         case 13316561:
            need.clarity.modules.visual.wings.WingMeshBuilder.h(sink);
            break;
         case 13316563:
            need.clarity.modules.visual.wings.WingMeshBuilder.g(sink);
            break;
         case 13316565:
            need.clarity.modules.visual.wings.WingMeshBuilder.f(sink);
            break;
         case 13316567:
            need.clarity.modules.visual.wings.WingMeshBuilder.e(sink);
      }
   }

}
