package need.clarity.modules.combat;

import java.util.LinkedHashMap;
import java.util.Map;
import need.clarity.EventStartAttack;
import need.clarity.PerAttackEvents;
import need.clarity.PerMovementEvents;
import need.clarity.api.MovementEvent;
import need.clarity.modules.ModuleBase;
import need.clarity.modules.combat.sprintreset.SprintResetContext;
import need.clarity.modules.combat.sprintreset.SprintResetBehavior;
import need.clarity.modules.combat.sprintreset.STapBehavior;
import need.clarity.modules.combat.sprintreset.WTapBehavior;

public class SprintReset extends ModuleBase {
   private static final String W_TAP = "W-Tap";
   private static final String S_TAP = "S-Tap";
   private final Map<String, SprintResetBehavior> behaviors;

   public SprintReset() {
      super("Sprint Reset", "Combat");
      this.behaviors = new LinkedHashMap<>();
      SprintResetContext.sprintReset = this;
      this.behaviors.put(W_TAP, new WTapBehavior());
      this.behaviors.put(S_TAP, new STapBehavior());
      PerAttackEvents.register(this::handleAttackStart);
      PerMovementEvents.register(this::handleMovement);
   }

   @Override
   public void onEnable() {
      this.behaviors.values().forEach(SprintResetBehavior::onEnable);
   }

   @Override
   public void onDisable() {
      this.behaviors.values().forEach(SprintResetBehavior::onDisable);
   }

   private void handleAttackStart(EventStartAttack event) {
      if (this.isEnabled()) {
         SprintResetBehavior behavior = this.selectedBehavior();
         if (behavior != null) {
            behavior.onAttack(event);
         }
      }
   }

   private void handleMovement(MovementEvent event) {
      if (this.isEnabled()) {
         SprintResetBehavior behavior = this.selectedBehavior();
         if (behavior != null) {
            behavior.onMovement(event);
         }
      }
   }

   private SprintResetBehavior selectedBehavior() {
      String mode = this.getSetting("Mode", W_TAP);
      return this.behaviors.get(mode);
   }

   @Override
   public <T> T getSetting(String name, T defaultValue) {
      return super.getSetting(name, defaultValue);
   }
}
