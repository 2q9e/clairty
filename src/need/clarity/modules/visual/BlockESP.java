package need.clarity.modules.visual;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Predicate;
import need.clarity.WorldRenderEvent;
import need.clarity.WorldRenderEvent$Listener;
import need.clarity.config.ClarityConfig;
import need.clarity.modules.ModuleBase;
import need.clarity.util.ClarityRenderUtils;
import need.clarity.util.ClarityRenderUtils$ESPEntry;
import need.clarity.util.ThemeColors;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import need.clarity.util.OpaqueControlFlow;

public class BlockESP extends ModuleBase {
   public static BlockESP a;
   private final Map<ChunkPos, BlockEspChunkScanner> b;
   private static final ExecutorService c;
   private volatile Set<Block> d;
   private volatile boolean e;
   private final WorldRenderEvent$Listener f;

   public BlockESP() {
      super("Block ESP", "Visual");
      HashMap<ChunkPos, BlockEspChunkScanner> var14 = new HashMap<>();
      this.b = var14;
      this.d = Collections.emptySet();
      this.e = false;
      this.f = this::a;
      a = this;
      if (this.isEnabled()) {
         WorldRenderEvent.register(this.f);
         this.d = this.l();
      }
   }

   @Override
   public void onEnable() {
      WorldRenderEvent.register(this.f);
      this.d = this.l();
      this.k();
   }

   @Override
   public void onDisable() {
      WorldRenderEvent.unregister(this.f);
      this.j();
      this.d = Collections.emptySet();
   }

   @Override
   public void onTick() {
      Minecraft var6 = Minecraft.getInstance();
      if (var6 != null && var6.level != null && var6.player != null) {
         boolean var7 = this.getSetting("Only Visible Blocks", false);
         Set<Block> var8 = this.l();
         if (!var8.equals(this.d) || var7 != this.e) {
            this.d = var8;
            this.e = var7;
            this.j();
         }

         if (!this.d.isEmpty()) {
            int var9 = (Integer)var6.options.renderDistance().get();
            int var10000 = var9 + 2;
            ChunkPos var11 = var6.player.chunkPosition();
            Set<Entry<ChunkPos, BlockEspChunkScanner>> var50 = this.b.entrySet();
            int var92 = var10000;
            Predicate<Entry<ChunkPos, BlockEspChunkScanner>> var81 = var3 -> {
               ChunkPos var7x = var3.getKey();
               boolean var20;
               if (Math.abs(var7x.x - var11.x) <= var92 && Math.abs(var7x.z - var11.z) <= var92) {
                  var20 = false;
               } else {
                  var20 = true;
               }

               boolean var31;
               if (!var6.level.hasChunk(var7x.x, var7x.z)) {
                  var31 = true;
               } else {
                  var31 = false;
               }

               if (!var20 && !var31) {
                  return false;
               } else {
                  var3.getValue().cancelScan();
                  return true;
               }
            };
            var50.removeIf(var81);

            for (int var12 = -var9; var12 <= var9; var12++) {
               for (int var13 = -var9; var13 <= var9; var13++) {
                  int var95 = var11.x + var12;
                  int var105 = var11.z + var13;
                  ChunkPos var58 = new ChunkPos(var95, var105);
                  if (!this.b.containsKey(var58) && var6.level.hasChunk(var58.x, var58.z)) {
                     LevelChunk var100 = var6.level.getChunk(var58.x, var58.z);
                     Set<Block> var107 = this.d;
                     BlockEspChunkScanner var68 = new BlockEspChunkScanner(var100, var107, var7);
                     this.b.put(var58, var68);
                     var68.scanAsync(c);
                  }
               }
            }
         }
      }
   }

   private void a(PoseStack var1, float var2) {
      if (!this.b.isEmpty()) {
         String var13 = a();
         boolean var44;
         if (!"Fill".equals(var13) && !"Both".equals(var13)) {
            var44 = false;
         } else {
            var44 = true;
         }

         boolean var14 = var44;
         boolean var49;
         if (!"Outline".equals(var13) && !"Both".equals(var13)) {
            var49 = false;
         } else {
            var49 = true;
         }

         boolean var15 = var49;
         boolean var16 = e();
         float var17 = i();
         double var18 = f();
         String var20 = b();
         boolean var21 = "Rainbow".equals(var20);
         boolean var22 = "Map".equals(var20);
         float var23 = d();
         double var24 = System.nanoTime() / 1.0E9;
         Vec3 var26 = ClarityRenderUtils.getCameraPos();
         JsonObject var70;
         if ("Per Block".equals(var20)) {
            var70 = ClarityConfig.getBlockColors("Block ESP");
         } else {
            var70 = null;
         }

         JsonObject var27 = var70;
         HashMap<Integer, List<ClarityRenderUtils$ESPEntry>> var71 = new HashMap<>();
         HashMap<Integer, List<ClarityRenderUtils$ESPEntry>> var28 = var71;
         Iterator<BlockEspChunkScanner> var29 = this.b.values().iterator();

         while (var29.hasNext()) {
            for (BlockEspBlock var248 : var29.next().getScannedBlocks()) {
               double var192 = var248.box().minX + 0.5;
               double var229 = var248.box().minY + 0.5;
               double var243 = var248.box().minZ + 0.5;
               Vec3 var116 = new Vec3(var192, var229, var243);
               if (!(var18 > 0.5) || !(var26.distanceTo(var116) > var18)) {
                  int var250;
                  if (var21) {
                     float var251 = (float)(var24 * var23 + var248.pos().getX() * 0.015 + var248.pos().getZ() * 0.015);
                     var250 = a(Math.round((var251 - (float)Math.floor(var251)) * 20.0F) / 20.0F, 0.85F, 1.0F);
                  } else if (var22) {
                     var250 = var248.mapColor();
                  } else if (var27 != null) {
                     var250 = a(var248.block(), var27);
                  } else {
                     var250 = c() & 16777215;
                  }

                  List<ClarityRenderUtils$ESPEntry> var10000 = var28.computeIfAbsent(
                     var250 & 16777215, var0 -> new java.util.ArrayList<>()
                  );
                  AABB var220 = var248.box();
                  ClarityRenderUtils$ESPEntry var183 = new ClarityRenderUtils$ESPEntry(var220, 0);
                  var10000.add(var183);
               }
            }
         }

         for (Entry<Integer, List<ClarityRenderUtils$ESPEntry>> var30 : var28.entrySet()) {
            int var31 = var30.getKey();
            int var32 = a(var31, h());
            int var33 = a(var31, g());
            List<ClarityRenderUtils$ESPEntry> var34 = var30.getValue();

            for (int var35 = 0; var35 < var34.size(); var35++) {
               AABB var221 = var34.get(var35).box();
               ClarityRenderUtils$ESPEntry var186 = new ClarityRenderUtils$ESPEntry(var221, var32);
               var34.set(var35, var186);
            }

            ClarityRenderUtils.drawEspBoxes(var1, var34, var14, var33, var15, var16, false, var17);
         }
      }
   }

   private void j() {
      this.b.values().forEach(BlockEspChunkScanner::cancelScan);
      this.b.clear();
   }

   private void k() {
      this.j();
   }

   private Set<Block> l() {
      try {
         JsonObject var3 = ClarityConfig.getCurrent().getAsJsonObject("Block ESP");
         if (var3 == null) {
            return Collections.emptySet();
         } else {
            JsonObject var4 = var3.getAsJsonObject("values");
            if (var4 == null) {
               return Collections.emptySet();
            } else {
               JsonElement var5 = var4.get("Blocks");
               if (var5 != null && var5.isJsonArray()) {
                  HashSet var21 = new HashSet();
                  HashSet var6 = var21;

                  for (JsonElement var8 : var5.getAsJsonArray()) {
                     if (var8.isJsonPrimitive()) {
                        try {
                           String var9 = var8.getAsString();
                           if (!var9.contains(":")) {
                              var9 = "minecraft:" + var9;
                           }

                           Block var10 = (Block)BuiltInRegistries.BLOCK.getValue(Identifier.parse(var9));
                           if (var10 != Blocks.AIR) {
                              var6.add(var10);
                           }
                        } catch (Exception var51) {
                        }
                     }
                  }

                  return var6;
               } else {
                  return Collections.emptySet();
               }
            }
         }
      } catch (Exception var52) {
         return Collections.emptySet();
      }
   }

   private static int a(Block var0, JsonObject var1) {
      String var5 = BuiltInRegistries.BLOCK.getKey(var0).toString();
      String var30;
      if (var5.contains(":")) {
         var30 = var5.split(":", 2)[1];
      } else {
         var30 = var5;
      }

      String var7 = null;
      if (var1.has(var30)) {
         var7 = var1.get(var30).getAsString();
      } else if (var1.has(var5)) {
         var7 = var1.get(var5).getAsString();
      }

      return var7 == null ? c() & 16777215 : ThemeColors.resolveRgb(var7, c(), false);
   }

   public static String a() {
      return a.getSetting("Render", "Outline");
   }

   public static String b() {
      return a.getSetting("Color Mode", "Static");
   }

   public static int c() {
      return ThemeColors.resolveArgb(a.getSetting("Color", ""), 16758062, false);
   }

   public static float d() {
      return a.getSetting("Rainbow Speed", 0.3F);
   }

   public static boolean e() {
      return a.getSetting("Through Walls", true);
   }

   public static float f() {
      return a.getSetting("Max Distance", 0.0F);
   }

   public static float g() {
      return a.getSetting("Fill Opacity", 0.25F);
   }

   public static float h() {
      return a.getSetting("Outline Opacity", 0.85F);
   }

   public static float i() {
      return a.getSetting("Outline Thickness", 2.0F);
   }

   private static int a(int var0, float var1) {
      return Math.round(a(var1) * 255.0F) << 24 | var0 & 16777215;
   }

   private static float a(float var0) {
      float var6;
      if (var0 < 0.0F) {
         var6 = 0.0F;
      } else if (var0 > 1.0F) {
         var6 = 1.0F;
      } else {
         var6 = var0;
      }

      return var6;
   }

   private static int a(float var0, float var1, float var2) {
      float var8 = (var0 - (float)Math.floor(var0)) * 6.0F;
      int var9 = (int)var8;
      float var10 = var8 - var9;
      float var11 = var2 * (1.0F - var1);
      float var12 = var2 * (1.0F - var1 * var10);
      float var13 = var2 * (1.0F - var1 * (1.0F - var10));
      float var85;
      float var86;
      float var87;
      switch (OpaqueControlFlow.transformSwitchKey(var9 % 6 ^ 1210014538)) {
         case 196905152:
            var85 = var2;
            var86 = var13;
            var87 = var11;
            break;
         case 196905154:
            var85 = var11;
            var86 = var12;
            var87 = var2;
            break;
         case 196905156:
            var85 = var11;
            var86 = var2;
            var87 = var13;
            break;
         case 196905208:
            var85 = var13;
            var86 = var11;
            var87 = var2;
            break;
         case 196905214:
            var85 = var12;
            var86 = var2;
            var87 = var11;
            break;
         default:
            var85 = var2;
            var86 = var11;
            var87 = var12;
      }

      return Math.round(var85 * 255.0F) << 16 | Math.round(var86 * 255.0F) << 8 | Math.round(var87 * 255.0F);
   }

   static {
      int var6 = Runtime.getRuntime().availableProcessors() - 1;
      c = Executors.newFixedThreadPool(Math.max(1, var6), var0 -> {
         String var3 = "clarity-blockesp-chunk";
         Thread var1 = new Thread(var0, var3);
         var1.setDaemon(true);
         var1.setPriority(1);
         return var1;
      });
   }
}
