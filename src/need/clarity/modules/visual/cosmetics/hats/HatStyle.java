package need.clarity.modules.visual.cosmetics.hats;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

public enum HatStyle {
   CAT_EARS("Ears", "Cat Ears", need.clarity.modules.visual.cosmetics.hats.CatEarsRenderer::new),
   FOX_EARS("Ears", "Fox Ears", need.clarity.modules.visual.cosmetics.hats.FoxEarsRenderer::new),
   BUNNY_EARS("Ears", "Bunny Ears", need.clarity.modules.visual.cosmetics.hats.BunnyEarsRenderer::new),
   BEAR_EARS("Ears", "Bear Ears", need.clarity.modules.visual.cosmetics.hats.HatRenderContext::new),
   DEMON_HORNS("Horns", "Demon Horns", need.clarity.modules.visual.cosmetics.hats.DemonHornsRenderer::new),
   STAG_ANTLERS("Horns", "Stag Antlers", need.clarity.modules.visual.cosmetics.hats.StagAntlersRenderer::new),
   REINDEER_ANTLERS("Horns", "Reindeer Antlers", need.clarity.modules.visual.cosmetics.hats.ReindeerAntlersRenderer::new),
   UNICORN_HORN("Horns", "Unicorn Horn", need.clarity.modules.visual.cosmetics.hats.UnicornHornRenderer::new),
   VIKING_HORNS("Horns", "Viking Horns", need.clarity.modules.visual.cosmetics.hats.VikingHornsRenderer::new),
   CLASSIC_RING("Halos", "Classic Ring", need.clarity.modules.visual.cosmetics.hats.ClassicHaloRenderer::new),
   DOUBLE_RING("Halos", "Double Ring", need.clarity.modules.visual.cosmetics.hats.DoubleHaloRenderer::new),
   THORN_HALO("Halos", "Thorn Halo", need.clarity.modules.visual.cosmetics.hats.ThornHaloRenderer::new),
   ORBITING_ORBS("Halos", "Orbiting Orbs", need.clarity.modules.visual.cosmetics.hats.OrbitingOrbsHatRenderer::new),
   RUNIC_HALO("Halos", "Runic Halo", need.clarity.modules.visual.cosmetics.hats.RunicHaloRenderer::new),
   ROYAL_CROWN("Crowns", "Royal Crown", need.clarity.modules.visual.cosmetics.hats.RoyalCrownRenderer::new),
   SPIKED_CROWN("Crowns", "Spiked Crown", need.clarity.modules.visual.cosmetics.hats.SpikedCrownRenderer::new),
   LAUREL_WREATH("Crowns", "Laurel Wreath", need.clarity.modules.visual.cosmetics.hats.LaurelWreathRenderer::new),
   TIARA("Crowns", "Tiara", need.clarity.modules.visual.cosmetics.hats.TiaraRenderer::new),
   FLAME_CROWN("Crowns", "Flame Crown", need.clarity.modules.visual.cosmetics.hats.FlameCrownRenderer::new),
   ICE_CROWN("Crowns", "Ice Crown", need.clarity.modules.visual.cosmetics.hats.IceCrownRenderer::new),
   FLOATING_CROWN("Crowns", "Floating Crown", need.clarity.modules.visual.cosmetics.hats.FloatingCrownRenderer::new),
   CHINA_HAT("Misc", "China Hat", need.clarity.modules.visual.cosmetics.hats.ChinaHatRenderer::new);

   public static final List<String> CATEGORIES = List.of("Ears", "Horns", "Halos", "Crowns", "Misc");
   public final String category;
   public final String displayName;
   private final Function<HatRenderSettings, need.clarity.modules.visual.cosmetics.CosmeticRenderer> rendererFactory;

   private HatStyle(
      String category,
      String displayName,
      Function<HatRenderSettings, need.clarity.modules.visual.cosmetics.CosmeticRenderer> rendererFactory
   ) {
      this.category = category;
      this.displayName = displayName;
      this.rendererFactory = rendererFactory;
   }

   public need.clarity.modules.visual.cosmetics.CosmeticRenderer createRenderer(HatRenderSettings settings) {
      return this.rendererFactory.apply(settings);
   }

   public static List<HatStyle> findByCategory(String category) {
      ArrayList<HatStyle> matchingStyles = new ArrayList<>();
      for (HatStyle style : values()) {
         if (style.category.equals(category)) {
            matchingStyles.add(style);
         }
      }

      return matchingStyles;
   }

   public static HatStyle findByDisplayName(String displayName) {
      for (HatStyle style : values()) {
         if (style.displayName.equalsIgnoreCase(displayName)) {
            return style;
         }
      }

      return CHINA_HAT;
   }

}
