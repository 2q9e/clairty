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

   public static final HatStyle a = CAT_EARS;
   public static final HatStyle b = FOX_EARS;
   public static final HatStyle c = BUNNY_EARS;
   public static final HatStyle d = BEAR_EARS;
   public static final HatStyle e = DEMON_HORNS;
   public static final HatStyle f = STAG_ANTLERS;
   public static final HatStyle g = REINDEER_ANTLERS;
   public static final HatStyle h = UNICORN_HORN;
   public static final HatStyle i = VIKING_HORNS;
   public static final HatStyle j = CLASSIC_RING;
   public static final HatStyle k = DOUBLE_RING;
   public static final HatStyle l = THORN_HALO;
   public static final HatStyle m = ORBITING_ORBS;
   public static final HatStyle n = RUNIC_HALO;
   public static final HatStyle o = ROYAL_CROWN;
   public static final HatStyle p = SPIKED_CROWN;
   public static final HatStyle q = LAUREL_WREATH;
   public static final HatStyle r = TIARA;
   public static final HatStyle s = FLAME_CROWN;
   public static final HatStyle t = ICE_CROWN;
   public static final HatStyle u = FLOATING_CROWN;
   public static final HatStyle v = CHINA_HAT;

   public static final List<String> w = List.of("Ears", "Horns", "Halos", "Crowns", "Misc");
   public final String x;
   public final String y;
   private final Function<HatRenderSettings, need.clarity.modules.visual.cosmetics.CosmeticRenderer> z;

   private HatStyle(
      String category,
      String displayName,
      Function<HatRenderSettings, need.clarity.modules.visual.cosmetics.CosmeticRenderer> rendererFactory
   ) {
      this.x = category;
      this.y = displayName;
      this.z = rendererFactory;
   }

   public need.clarity.modules.visual.cosmetics.CosmeticRenderer a(HatRenderSettings settings) {
      return this.z.apply(settings);
   }

   public static List<HatStyle> a(String category) {
      ArrayList<HatStyle> matchingStyles = new ArrayList<>();
      for (HatStyle style : values()) {
         if (style.x.equals(category)) {
            matchingStyles.add(style);
         }
      }

      return matchingStyles;
   }

   public static HatStyle b(String displayName) {
      for (HatStyle style : values()) {
         if (style.y.equalsIgnoreCase(displayName)) {
            return style;
         }
      }

      return v;
   }

}
