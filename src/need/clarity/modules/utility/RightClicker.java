package need.clarity.modules.utility;

import java.util.Random;
import need.clarity.mixin.KeyMappingAccessor;
import need.clarity.modules.ModuleBase;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class RightClicker extends ModuleBase {
   private final Random clickIntervalRandom;
   private long lastTickNanos;
   private long accumulatedNanos;
   private long nanosUntilNextClick;
   private boolean wasUsingItem;

   public RightClicker() {
      super("Right Clicker", "utility");
      this.clickIntervalRandom = new Random();
      this.lastTickNanos = 0L;
      this.accumulatedNanos = 0L;
      this.nanosUntilNextClick = 0L;
      this.wasUsingItem = false;
   }

   @Override
   public void onTick() {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.player != null && minecraft.level != null) {
         if (!minecraft.options.keyUse.isDown()) {
            this.wasUsingItem = false;
            this.accumulatedNanos = 0L;
            this.lastTickNanos = 0L;
         } else if (!this.isEligibleItem(minecraft)) {
            this.wasUsingItem = false;
            this.accumulatedNanos = 0L;
            this.lastTickNanos = 0L;
         } else {
            long nowNanos = System.nanoTime();
            if (!this.wasUsingItem) {
               this.wasUsingItem = true;
               this.lastTickNanos = nowNanos;
               this.accumulatedNanos = 0L;
               this.nanosUntilNextClick = this.nextClickIntervalNanos();
            } else {
               long elapsedSinceLastTick = nowNanos - this.lastTickNanos;
               this.lastTickNanos = nowNanos;
               if (elapsedSinceLastTick > 200000000L) {
                  elapsedSinceLastTick = 50000000L;
               }

               this.accumulatedNanos += elapsedSinceLastTick;

               while (this.accumulatedNanos >= this.nanosUntilNextClick) {
                  this.incrementUseClickCount(minecraft);
                  this.accumulatedNanos -= this.nanosUntilNextClick;
                  this.nanosUntilNextClick = this.nextClickIntervalNanos();
               }
            }
         }
      }
   }

   private void incrementUseClickCount(Minecraft minecraft) {
      KeyMappingAccessor useKey = (KeyMappingAccessor)minecraft.options.keyUse;
      useKey.setClickCount(useKey.getClickCount() + 1);
   }

   private boolean isEligibleItem(Minecraft minecraft) {
      boolean allowAllItems = this.getSetting("All", false);
      boolean allowBlocks = this.getSetting("Blocks", true);
      boolean allowExperienceBottles = this.getSetting("Experience Bottles", true);
      if (allowAllItems) {
         return true;
      } else {
         ItemStack heldItem = minecraft.player.getMainHandItem();
         if (heldItem.isEmpty()) {
            return false;
         } else {
            return allowBlocks && heldItem.getItem() instanceof BlockItem
               || allowExperienceBottles && heldItem.is(Items.EXPERIENCE_BOTTLE);
         }
      }
   }

   private long nextClickIntervalNanos() {
      int minimumClicksPerSecond = this.getSetting("CPS Low", 15);
      int maximumClicksPerSecond = this.getSetting("CPS High", 18);
      if (minimumClicksPerSecond <= 0) {
         minimumClicksPerSecond = 1;
      }

      if (maximumClicksPerSecond <= 0) {
         maximumClicksPerSecond = 1;
      }

      if (maximumClicksPerSecond < minimumClicksPerSecond) {
         maximumClicksPerSecond = minimumClicksPerSecond;
      }

      int clicksPerSecond = minimumClicksPerSecond + this.clickIntervalRandom.nextInt(maximumClicksPerSecond - minimumClicksPerSecond + 1);
      return 1_000_000_000L / clicksPerSecond;
   }
}
