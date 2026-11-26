package need.clarity.modules.visual.wings;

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
      switch (this) {
         case PHOENIX -> WingMeshBuilder.buildPhoenixWings(sink);
         case BUTTERFLY -> WingMeshBuilder.buildButterflyWings(sink);
         case DRAGON -> WingMeshBuilder.buildDragonWings(sink);
         case ANGEL -> WingMeshBuilder.buildAngelWings(sink);
         case CLASSIC -> WingMeshBuilder.buildClassicWings(sink);
         case FAIRY -> WingMeshBuilder.buildFairyWings(sink);
         case CYBER -> WingMeshBuilder.buildCyberWings(sink);
         case CRYSTAL -> WingMeshBuilder.buildCrystalWings(sink);
         default -> { }
   }
   }

}
