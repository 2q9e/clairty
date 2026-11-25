package need.clarity.modules.visual;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;
import need.clarity.EventStartAttack;
import need.clarity.PerAttackEvents;
import need.clarity.PerPacketEvents;
import need.clarity.event.EventPacketReceive;
import need.clarity.modules.ModuleBase;
import need.clarity.util.ClaritySounds;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

public class KillSounds extends ModuleBase {
   public static KillSounds a;
   private static final long b = 6000000000L;
   private final Random c;
   private final Map<Integer, Float> d;
   private final Map<Integer, Long> e;

   public KillSounds() {
      super("Kill Sounds", "Visual");
      Random var12 = new Random();
      this.c = var12;
      HashMap var13 = new HashMap();
      this.d = var13;
      ConcurrentHashMap var14 = new ConcurrentHashMap();
      this.e = var14;
      a = this;
      PerAttackEvents.register(this::a);
      PerPacketEvents.register(this::a);
   }

   @Override
   public void onDisable() {
      this.d.clear();
      this.e.clear();
   }

   private void a(EventStartAttack var1) {
      if (this.isEnabled()) {
         Entity var6 = var1.getTarget();
         if (var6 != null) {
            this.e.put(var6.getId(), System.nanoTime());
         }
      }
   }

   private boolean a() {
      long var5 = System.nanoTime();

      for (long var3 : this.e.values()) {
         if (var5 - var3 <= 6000000000L) {
            return true;
         }
      }

      return false;
   }

   private void a(EventPacketReceive var1) {
      if (this.isEnabled() && this.getSetting("Mute Vanilla Sound", true)) {
         String var5 = ClaritySounds.soundPath(var1.getPacket());
         if (var5 != null && var5.endsWith(".death")) {
            if (!this.getSetting("Only My Kills", true) || this.a()) {
               var1.cancel();
            }
         }
      }
   }

   @Override
   public void onTick() {
      Minecraft var5 = Minecraft.getInstance();
      if (var5 != null && var5.player != null && var5.level != null) {
         long var6 = System.nanoTime();
         this.e.values().removeIf(var2 -> {
            boolean var9x;
            if (var6 - var2 > 12000000000L) {
               var9x = true;
            } else {
               var9x = false;
            }

            return var9x;
         });
         this.d.keySet().removeIf(var1 -> {
            boolean var6x;
            if (var5.level.getEntity(var1) == null) {
               var6x = true;
            } else {
               var6x = false;
            }

            return var6x;
         });
         boolean var8 = this.getSetting("Only My Kills", true);
         boolean var9 = this.getSetting("Only Players", false);
         double var10 = this.getSetting("Max Distance", 0.0F).floatValue();

         for (Entity var13 : var5.level.entitiesForRendering()) {
            if (var13 instanceof LivingEntity var14 && var13 != var5.player) {
               float var15 = var14.getHealth();
               Float var16 = this.d.put(var14.getId(), var15);
               if (var16 != null && var16 > 0.0F && var15 <= 0.0F && (!var9 || var14 instanceof Player)) {
                  if (var8) {
                     Long var17 = this.e.get(var14.getId());
                     if (var17 == null || var6 - var17 > 6000000000L) {
                        continue;
                     }
                  }

                  if (!(var10 > 0.5) || !(var5.player.distanceTo(var14) > var10)) {
                     this.a(var5);
                  }
               }
            }
         }
      }
   }

   private void a(Minecraft var1) {
      SoundEvent var59;
      if (this.getSetting("Random Sound", false)) {
         java.util.ArrayList var27 = new java.util.ArrayList();
         java.util.ArrayList var60 = var27;
         Iterator var61 = ClaritySounds.KILL.keySet().iterator();

         while (var61.hasNext()) {
            SoundEvent var49 = ClaritySounds.kill((String)var61.next());
            var60.add(var49);
         }

         var59 = (SoundEvent)var60.get(this.c.nextInt(var60.size()));
      } else {
         var59 = ClaritySounds.kill(this.getSetting("Sound", "Headshot"));
      }

      if (var59 != null) {
         float var10000 = this.getSetting("Volume", 1.0F);
         float var7 = this.getSetting("Pitch", 1.0F);
         LocalPlayer var26 = var1.player;
         float var56 = var10000;
         var26.playSound(var59, var56, var7);
      }
   }
}
