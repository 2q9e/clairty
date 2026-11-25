package need.clarity.modules.visual;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentLinkedQueue;
import need.clarity.PerPacketEvents;
import need.clarity.WorldRenderEvent;
import need.clarity.WorldRenderEvent$Listener;
import need.clarity.api.Hooks;
import need.clarity.event.EventPacketReceive;
import need.clarity.modules.ModuleBase;
import need.clarity.render.CrystalRenderer;
import need.clarity.util.ClaritySounds;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundExplodePacket;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.phys.Vec3;
import need.clarity.util.OpaqueControlFlow;

public class CrystalView extends ModuleBase {
   public static CrystalView a;
   public final Map<Integer, CrystalRenderState> b;
   public final List<CrystalPositionSample> c;
   private final ConcurrentLinkedQueue<double[]> e;
   private final WorldRenderEvent$Listener f;
   private boolean g;
   private boolean h;
   public static final Set<String> d = Set.of("Energy Edges", "Hologram", "Galaxy", "Glint");

   public CrystalView() {
      super("Crystal View", "Visual");
      HashMap var18 = new HashMap();
      this.b = var18;
      java.util.ArrayList var19 = new java.util.ArrayList();
      this.c = var19;
      ConcurrentLinkedQueue var20 = new ConcurrentLinkedQueue();
      this.e = var20;
      this.f = this::a;
      this.g = false;
      this.h = true;
      a = this;
      PerPacketEvents.register(this::a);
      Hooks.bool0("CrystalView.active", CrystalView::active);
      Hooks.bool1("CrystalView.shouldMute", var0 -> shouldMute((SoundInstance)var0));
      if (this.isEnabled()) {
         this.onEnable();
      }
   }

   public boolean a() {
      return d.contains(this.b());
   }

   public static boolean active() {
      CrystalView var1 = a;
      boolean var7;
      if (var1 != null && var1.isEnabled() && !var1.a()) {
         var7 = true;
      } else {
         var7 = false;
      }

      return var7;
   }

   public static boolean a(double var0, double var2, double var4) {
      CrystalView var17 = a;
      Minecraft var18 = Minecraft.getInstance();
      if (var17 != null && var18.level != null) {
         for (Entity var20 : var18.level.entitiesForRendering()) {
            if (var20 instanceof EndCrystal && var20.distanceToSqr(var0, var2, var4) < 6.25) {
               return true;
            }
         }

         long var116 = System.nanoTime();

         for (CrystalPositionSample var22 : var17.c) {
            double var23 = var22.d - var0;
            double var25 = var22.e - var2;
            double var27 = var22.f - var4;
            if (var116 - var22.g < 800000000L && var23 * var23 + var25 * var25 + var27 * var27 < 6.25) {
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   public static boolean b(double var0, double var2, double var4) {
      CrystalView var11 = a;
      return var11 != null && var11.isEnabled() && var11.getSetting("Hide Vanilla Particles", true) ? a(var0, var2, var4) : false;
   }

   @Override
   public void onEnable() {
      if (!this.g) {
         WorldRenderEvent.register(this.f);
         this.g = true;
      }

      this.h = true;
   }

   @Override
   public void onDisable() {
      if (this.g) {
         WorldRenderEvent.unregister(this.f);
         this.g = false;
      }

      this.b.clear();
      this.c.clear();
      this.e.clear();
   }

   private void a(EventPacketReceive var1) {
      if (this.isEnabled()) {
         Packet var7 = var1.getPacket();
         if (var7 instanceof ClientboundExplodePacket) {
            Vec3 var31 = ((ClientboundExplodePacket)var7).center();
            double[] var20 = new double[3];
            double var23 = var31.x;
            var20[0] = var23;
            double var26 = var31.y;
            var20[1] = var26;
            double var29 = var31.z;
            var20[2] = var29;
            this.e.add(var20);
         }
      }
   }

   private void a(PoseStack var1, float var2) {
      Minecraft var10 = Minecraft.getInstance();
      if (this.isEnabled() && var10.level != null && var10.player != null) {
         long var11 = System.nanoTime();
         Iterator var13 = this.b.values().iterator();

         while (var13.hasNext()) {
            ((CrystalRenderState)var13.next()).l = false;
         }

         boolean var195;
         if (!this.h && this.getSetting("Spawn Animation", true)) {
            var195 = true;
         } else {
            var195 = false;
         }

         boolean var330 = var195;

         for (Entity var15 : var10.level.entitiesForRendering()) {
            if (var15 instanceof EndCrystal var16) {
               CrystalRenderState var17 = this.b.computeIfAbsent(var16.getId(), var4 -> new CrystalRenderState(var16, var11, var330));
               var17.a = var16;
               var17.l = true;
               double var18 = Mth.lerp(var2, var16.xo, var16.getX());
               double var22 = Mth.lerp(var2, var16.yo, var16.getY());
               double var26 = Mth.lerp(var2, var16.zo, var16.getZ());
               float var28 = var16.time + var2;
               var17.j = var28;
               float var29 = Mth.sin(var28 * 0.2F) / 2.0F + 0.5F;
               float var116;
               if (this.getSetting("Bob", true)) {
                  var116 = (var29 * var29 + var29) * 0.4F * 0.55F;
               } else {
                  var116 = 0.2F;
               }

               var17.f = var18;
               var17.g = var22;
               var17.h = var26;
               var17.c = var18;
               double var221 = var22 + 1.2;
               double var302 = var116;
               double var223 = var221 + var302;
               var17.d = var223;
               var17.e = var26;
               var17.i = var28 * 0.0523599F * this.getSetting("Spin Speed", 1.0F) + var17.m * 6.2832F;
            }
         }

         this.h = false;

         while (true) {
            double[] var121 = this.e.poll();
            double[] var331 = var121;
            if (var121 == null) {
               Iterator var334 = this.b.values().iterator();

               while (var334.hasNext()) {
                  CrystalRenderState var337 = (CrystalRenderState)var334.next();
                  if (!var337.l || var337.a.isRemoved()) {
                     RemovalReason var340 = var337.a.getRemovalReason();
                     boolean var184;
                     if (var340 != RemovalReason.UNLOADED_TO_CHUNK && var340 != RemovalReason.UNLOADED_WITH_PLAYER && var340 != RemovalReason.CHANGED_DIMENSION
                        )
                      {
                        var184 = false;
                     } else {
                        var184 = true;
                     }

                     if (!var337.k && !var184 && var10.player.distanceToSqr(var337.f, var337.g, var337.h) < 16384.0) {
                        this.a(var337, var11);
                     }

                     var334.remove();
                  }
               }

               float var335 = this.j();
               this.c.removeIf(var3 -> {
                  boolean var13x;
                  if ((float)(var11 - var3.g) / 1.0E9F > var335) {
                     var13x = true;
                  } else {
                     var13x = false;
                  }

                  return var13x;
               });
               CrystalRenderer.draw(this, var11);
               return;
            }

            for (CrystalRenderState var336 : this.b.values()) {
               if (!var336.k) {
                  double var338 = var336.f - var331[0];
                  double var20 = var336.g - var331[1];
                  double var24 = var336.h - var331[2];
                  if (var338 * var338 + var20 * var20 + var24 * var24 < 1.0) {
                     this.a(var336, var11);
                     break;
                  }
               }
            }
         }
      } else {
         this.b.clear();
         this.c.clear();
      }
   }

   private void a(CrystalRenderState var1, long var2) {
      var1.k = true;
      if (this.getSetting("Pop Effect", true)) {
         List var10000 = this.c;
         CrystalPositionSample var20 = new CrystalPositionSample(var1, var2);
         var10000.add(var20);
      }

      this.c(var1.f, var1.g, var1.h);
   }

   private void c(double var1, double var3, double var5) {
      String var21 = this.getSetting("Pop Sound", "Shatter");
      byte var22 = -1;
      int var86 = var21.hashCode() ^ 699153116;
      switch (OpaqueControlFlow.transformSwitchKey(var86)) {
         case 32866761:
            if (var21.equals("Chime")) {
               var22 = 4;
            }
            break;
         case 50188076:
            if (var21.equals("Kill Pop")) {
               var22 = 3;
            }
            break;
         case 101825670:
            if (var21.equals("Amethyst")) {
               var22 = 5;
            }
            break;
         case 126450034:
            if (var21.equals("Crystal")) {
               var22 = 1;
            }
            break;
         case 143836575:
            if (var21.equals("Glass")) {
               var22 = 2;
            }
            break;
         case 147597461:
            if (var21.equals("Shatter")) {
               var22 = 0;
            }
      }

      var86 = var22 ^ 1343983759;

      SoundEvent var63 = switch (OpaqueControlFlow.transformSwitchKey(var86)) {
         case 188037128 -> ClaritySounds.raw("hit.crystal");
         case 188037130 -> ClaritySounds.raw("hit.glass2");
         case 188037134 -> ClaritySounds.raw("kill.shatter");
         case 188037136 -> SoundEvents.AMETHYST_CLUSTER_BREAK;
         case 188037140 -> ClaritySounds.raw("kill.killpop");
         case 188037142 -> SoundEvents.AMETHYST_BLOCK_RESONATE;
         default -> null;
      };
      if (var63 != null) {
         Minecraft var80 = Minecraft.getInstance();
         float var81 = this.getSetting("Volume", 1.0F);
         float var10000 = 0.94F + (float)Math.random() * 0.12F;
         ClientLevel var44 = var80.level;
         SoundSource var15 = SoundSource.BLOCKS;
         float var17 = var10000;
         var44.playLocalSound(var1, var3, var5, var63, var15, var81, var17, false);
      }
   }

   public static boolean shouldMute(SoundInstance var0) {
      CrystalView var5 = a;
      if (var5 != null && var5.isEnabled() && var5.getSetting("Mute Vanilla Boom", false)) {
         try {
            return !"entity.generic.explode".equals(var0.getIdentifier().getPath()) ? false : a(var0.getX(), var0.getY(), var0.getZ());
         } catch (Throwable var20) {
            return false;
         }
      } else {
         return false;
      }
   }

   public String b() {
      return this.getSetting("Style", "Prism Gem");
   }

   public String c() {
      return this.getSetting("Color Mode", "Theme");
   }

   public String d() {
      return this.getSetting("Color", "#7AA2F7");
   }

   public String e() {
      return this.getSetting("Second Colour", "#3D59A1");
   }

   public float f() {
      return this.getSetting("Size", 1.0F);
   }

   public float g() {
      return this.getSetting("Glow", 1.0F);
   }

   public boolean h() {
      return this.getSetting("Through Walls", false);
   }

   public boolean i() {
      return this.getSetting("Ground Ring", true);
   }

   public float j() {
      return this.getSetting("Pop Duration", 0.7F);
   }

   public float k() {
      return this.getSetting("Pop Size", 1.0F);
   }
}
