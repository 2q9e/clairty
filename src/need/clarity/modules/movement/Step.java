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
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.player != null) {
         AttributeInstance stepHeightAttribute = minecraft.player.getAttribute(Attributes.STEP_HEIGHT);
         if (stepHeightAttribute != null) {
            float configuredStepHeight = this.getSetting("Step Height", 1.0F);
            float clampedStepHeight = Math.max(VANILLA_STEP_HEIGHT, Math.min(3.0F, configuredStepHeight));
            stepHeightAttribute.removeModifier(STEP_HEIGHT_MODIFIER_ID);
            double stepHeightIncrease = clampedStepHeight - VANILLA_STEP_HEIGHT;
            AttributeModifier stepHeightModifier = new AttributeModifier(
               STEP_HEIGHT_MODIFIER_ID, stepHeightIncrease, Operation.ADD_VALUE
            );
            stepHeightAttribute.addPermanentModifier(stepHeightModifier);
         }
      }
   }

   private void removeStepHeight() {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.player != null) {
         AttributeInstance stepHeightAttribute = minecraft.player.getAttribute(Attributes.STEP_HEIGHT);
         if (stepHeightAttribute != null) {
            stepHeightAttribute.removeModifier(STEP_HEIGHT_MODIFIER_ID);
         }
      }
   }
}
