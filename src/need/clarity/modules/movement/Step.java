package need.clarity.modules.movement;

import need.clarity.modules.ModuleBase;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;

public class Step extends ModuleBase {
   public static Step instance;
   private static final Identifier STEP_HEIGHT_MODIFIER_ID = Identifier.fromNamespaceAndPath("clarity", "step_height");
   private static final float VANILLA_STEP_HEIGHT = 0.6F;

   public Step() {
      super("Step", "Movement");
      instance = this;
   }

   @Override
   public void onEnable() {
      this.applyStepHeight();
   }

   @Override
   public void onTick() {
      this.applyStepHeight();
   }

   @Override
   public void onDisable() {
      this.removeStepHeight();
   }

   private void applyStepHeight() {
      Minecraft var8 = Minecraft.getInstance();
      if (var8.player != null) {
         AttributeInstance var9 = var8.player.getAttribute(Attributes.STEP_HEIGHT);
         if (var9 != null) {
            float var10000 = this.getSetting("Step Height", 1.0F);
            float var21 = VANILLA_STEP_HEIGHT;
            float var27 = 3.0F;
            float var32 = var10000;
            float var28 = Math.min(var27, var32);
            var10000 = Math.max(var21, var28);
            var9.removeModifier(STEP_HEIGHT_MODIFIER_ID);
            Identifier var4 = STEP_HEIGHT_MODIFIER_ID;
            double var34 = var10000 - VANILLA_STEP_HEIGHT;
            Operation var7 = Operation.ADD_VALUE;
            AttributeModifier var30 = new AttributeModifier(var4, var34, var7);
            var9.addPermanentModifier(var30);
         }
      }
   }

   private void removeStepHeight() {
      Minecraft var3 = Minecraft.getInstance();
      if (var3.player != null) {
         AttributeInstance var4 = var3.player.getAttribute(Attributes.STEP_HEIGHT);
         if (var4 != null) {
            var4.removeModifier(STEP_HEIGHT_MODIFIER_ID);
         }
      }
   }
}
