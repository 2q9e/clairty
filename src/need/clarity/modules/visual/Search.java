package need.clarity.modules.visual;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;
import need.clarity.PerPacketEvents;
import need.clarity.WorldRenderEvent;
import need.clarity.WorldRenderEvent$Listener;
import need.clarity.config.ClarityConfig;
import need.clarity.event.EventPacketReceive;
import need.clarity.modules.ModuleBase;
import need.clarity.util.ClarityRenderUtils;
import need.clarity.util.ThemeColors;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.network.protocol.game.ClientboundLevelChunkWithLightPacket;
import net.minecraft.network.protocol.game.ClientboundSectionBlocksUpdatePacket;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class Search extends ModuleBase {
   private static Search a;
   private final Map<ChunkPos, SearchChunkScanner> b;
   private final Set<ChunkPos> c;
   private static final ExecutorService d;
   private volatile Set<Block> e;
   private volatile boolean f;
   private final Consumer<EventPacketReceive> g;
   private final WorldRenderEvent$Listener h;

   public Search() {
      super("Search", "Visual");
      HashMap<ChunkPos, SearchChunkScanner> var11 = new HashMap<>();
      this.b = var11;
      HashSet<ChunkPos> var12 = new HashSet<>();
      this.c = Collections.synchronizedSet(var12);
      this.e = Collections.emptySet();
      this.f = false;
      this.g = this::a;
      this.h = this::a;
      a = this;
   }

   @Override
   public void onEnable() {
      PerPacketEvents.register(this.g);
      WorldRenderEvent.register(this.h);
      this.e = this.d();
      this.c();
   }

   @Override
   public void onDisable() {
      PerPacketEvents.unregister(this.g);
      WorldRenderEvent.unregister(this.h);
      this.b();
      this.c.clear();
      this.e = Collections.emptySet();
   }

   @Override
   public void onTick() {
      Minecraft var10 = Minecraft.getInstance();
      if (var10.level != null && var10.player != null) {
         boolean var11 = this.getSetting("Only Visible Blocks", false);
         Set<Block> var12 = this.d();
         if (!var12.equals(this.e) || var11 != this.f) {
            this.e = var12;
            this.f = var11;
            this.b();
         }

         if (!this.e.isEmpty()) {
            HashSet<ChunkPos> var13;
            synchronized (this.c) {
               var13 = new HashSet<>(this.c);
               this.c.clear();
            }

            for (ChunkPos var216 : var13) {
               SearchChunkScanner var16 = this.b.remove(var216);
               if (var16 != null) {
                  var16.cancel();
               }
            }

            int var215 = (Integer)var10.options.renderDistance().get();
            int var217 = var215 + 2;
            ChunkPos var218 = var10.player.chunkPosition();
            this.b.entrySet().removeIf(var3 -> {
               ChunkPos var7 = var3.getKey();
               boolean var31;
               if (Math.abs(var7.x - var218.x) <= var217 && Math.abs(var7.z - var218.z) <= var217) {
                  var31 = false;
               } else {
                  var31 = true;
               }

               boolean var23;
               if (!var10.level.hasChunk(var7.x, var7.z)) {
                  var23 = true;
               } else {
                  var23 = false;
               }

               if (!var31 && !var23) {
                  return false;
               } else {
                  var3.getValue().cancel();
                  return true;
               }
            });

            for (int var17 = -var215; var17 <= var215; var17++) {
               for (int var18 = -var215; var18 <= var215; var18++) {
                  int var172 = var218.x + var17;
                  int var206 = var218.z + var18;
                  ChunkPos var88 = new ChunkPos(var172, var206);
                  if (!this.b.containsKey(var88) && var10.level.hasChunk(var88.x, var88.z)) {
                     LevelChunk var20 = var10.level.getChunk(var88.x, var88.z);
                     LevelChunk var101;
                     if (var10.level.hasChunk(var88.x, var88.z - 1)) {
                        var101 = var10.level.getChunk(var88.x, var88.z - 1);
                     } else {
                        var101 = null;
                     }

                     LevelChunk var105;
                     if (var10.level.hasChunk(var88.x, var88.z + 1)) {
                        var105 = var10.level.getChunk(var88.x, var88.z + 1);
                     } else {
                        var105 = null;
                     }

                     LevelChunk var125;
                     if (var10.level.hasChunk(var88.x - 1, var88.z)) {
                        var125 = var10.level.getChunk(var88.x - 1, var88.z);
                     } else {
                        var125 = null;
                     }

                     LevelChunk var126;
                     if (var10.level.hasChunk(var88.x + 1, var88.z)) {
                        var126 = var10.level.getChunk(var88.x + 1, var88.z);
                     } else {
                        var126 = null;
                     }

                     Set<Block> var213 = this.e;
                     SearchChunkScanner var114 = new SearchChunkScanner(var20, var101, var105, var125, var126, var213, var11);
                     this.b.put(var88, var114);
                     var114.scanAsync(d);
                  }
               }
            }
         }
      }
   }

   private void a(EventPacketReceive var1) {
      ChunkPos var4 = a(var1.getPacket());
      if (var4 != null) {
         this.c.add(var4);
      }
   }

   private static ChunkPos a(Packet<?> var0) {
      if (var0 instanceof ClientboundLevelChunkWithLightPacket var4) {
         int var30 = var4.getX();
         int var32 = var4.getZ();
         return new ChunkPos(var30, var32);
      } else if (var0 instanceof ClientboundBlockUpdatePacket) {
         return new ChunkPos(((ClientboundBlockUpdatePacket)var0).getPos());
      } else if (var0 instanceof ClientboundSectionBlocksUpdatePacket var10000) {
         ChunkPos[] var18 = new ChunkPos[1];
         Object var33 = null;
         var18[0] = (ChunkPos)var33;
         var10000.runUpdates((var1, var2) -> {
            if (var18[0] == null) {
               ChunkPos var9 = new ChunkPos(var1);
               var18[0] = var9;
            }
         });
         return var18[0];
      } else {
         return null;
      }
   }

   private void a(PoseStack var1, float var2) {
      if (!this.b.isEmpty()) {
         boolean var14 = this.getSetting("Show Fill", true);
         boolean var15 = this.getSetting("Show Outline", true);
         int var16 = this.getSetting("Fill Opacity", 80);
         int var17 = this.getSetting("Outline Opacity", 200);
         boolean var18 = this.getSetting("Show Tracers", false);
         float var19 = this.getSetting("Tracer Thickness", 2.0F);
         JsonObject var20 = ClarityConfig.getBlockColors("Search");
         Map<Integer, List<AABB>> var21 = new HashMap<>();
         Map<Integer, List<Vec3>> var22 = var18 ? new HashMap<>() : null;

         for (SearchChunkScanner var24 : this.b.values()) {
            for (SearchBlockMatch var27 : var24.matches()) {
               int var28 = a(var27.block(), var20);
               Integer var136 = a(var16, var28 >> 16 & 0xFF, var28 >> 8 & 0xFF, var28 & 0xFF);
               var21.computeIfAbsent(var136, var0 -> new java.util.ArrayList<>()).add(var27.box());
               if (var18 && var22 != null) {
                  int var10000 = a(var17, var28 >> 16 & 0xFF, var28 >> 8 & 0xFF, var28 & 0xFF);
                  AABB var31 = var27.box();
                  List<Vec3> var214 = var22.computeIfAbsent(var10000, var0 -> new java.util.ArrayList<>());
                  double var187 = var31.minX + 0.5;
                  double var200 = var31.minY + 0.5;
                  double var206 = var31.minZ + 0.5;
                  Vec3 var144 = new Vec3(var187, var200, var206);
                  var214.add(var144);
               }
            }
         }

         for (Entry<Integer, List<AABB>> var211 : var21.entrySet()) {
            int var212 = var211.getKey();
            int var213 = a(var212, var17);
            ClarityRenderUtils.drawBoxes(var1, var211.getValue(), var212, var213, var14, var15);
         }

         if (var18 && var22 != null) {
            for (Entry<Integer, List<Vec3>> var210 : var22.entrySet()) {
               ClarityRenderUtils.drawTracers(var1, var2, var210.getValue(), var210.getKey(), var19);
            }
         }
      }
   }

   private void b() {
      this.b.values().forEach(SearchChunkScanner::cancel);
      this.b.clear();
   }

   private void c() {
      this.b();
   }

   private Set<Block> d() {
      try {
         JsonObject var3 = ClarityConfig.getCurrent().getAsJsonObject("Search");
         if (var3 == null) {
            return Collections.emptySet();
         } else {
            JsonObject var4 = var3.getAsJsonObject("values");
            if (var4 == null) {
               return Collections.emptySet();
            } else {
               JsonElement var5 = var4.get("Blocks");
               if (var5 != null && var5.isJsonArray()) {
                  HashSet<Block> var6 = new HashSet<>();

                  for (JsonElement var8 : var5.getAsJsonArray()) {
                     if (var8.isJsonPrimitive()) {
                        try {
                           String var9 = var8.getAsString();
                           if (!var9.contains(":")) {
                              var9 = "minecraft:" + var9;
                           }

                           Block var10 = BuiltInRegistries.BLOCK.getValue(Identifier.parse(var9));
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
      String var31;
      if (var5.contains(":")) {
         var31 = var5.split(":", 2)[1];
      } else {
         var31 = var5;
      }

      String var7 = null;
      if (var1.has(var31)) {
         var7 = var1.get(var31).getAsString();
      } else if (var1.has(var5)) {
         var7 = var1.get(var5).getAsString();
      }

      if (var7 == null) {
         int var23;
         if (ThemeColors.isEnabled()) {
            int var36 = ThemeColors.getAccentRgb();
            var23 = 0xFF000000 | var36;
         } else {
            var23 = 16758062;
         }

         return var23;
      } else {
         return ThemeColors.resolveArgb(var7, 16758062, false);
      }
   }

   private static int a(int var0, int var1, int var2, int var3) {
      return (var0 & 0xFF) << 24 | (var1 & 0xFF) << 16 | (var2 & 0xFF) << 8 | var3 & 0xFF;
   }

   private static int a(int var0, int var1) {
      return var0 & 16777215 | (var1 & 0xFF) << 24;
   }

   public static Search a() {
      return a;
   }

   static {
      int var6 = Runtime.getRuntime().availableProcessors() - 1;
      d = Executors.newFixedThreadPool(Math.max(1, var6), var0 -> {
         String var3 = "clarity-search-chunk";
         Thread var1 = new Thread(var0, var3);
         var1.setDaemon(true);
         var1.setPriority(1);
         return var1;
      });
   }
}
