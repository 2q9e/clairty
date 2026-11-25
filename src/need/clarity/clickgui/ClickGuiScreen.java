package need.clarity.clickgui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public final class ClickGuiScreen extends Screen {
   private final ClickGui gui;
   private final long openedAt = System.nanoTime();
   private boolean shiftArmed = false;

   public ClickGuiScreen() {
      super(Component.literal("Clarity"));
      GuiData guiData = GuiData.get();
      this.gui = new ClickGui(guiData, new ConfigStore(guiData));
      ClickGuiRenderer.resetScene();
   }

   public ClickGui gui() {
      return this.gui;
   }

   private float dx(double coordinate) {
      Minecraft minecraft = Minecraft.getInstance();
      return (float)(coordinate * minecraft.getWindow().getGuiScale() / ClickGuiRenderer.designScale(this.gui));
   }

   public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
      ClickGuiRenderer.render(graphics, this.gui);
      if (ClickGuiRenderer.hasFailed()) {
         Minecraft minecraft = Minecraft.getInstance();
         minecraft.execute(
            () -> {
               if (minecraft.screen == this) {
                  minecraft.setScreen(null);
               }

               try {
                  new ConfigStore(GuiData.get()).switchToWebGui();
               } catch (Throwable webGuiSwitchFailure) {
               }

               if (minecraft.player != null) {
                  minecraft.player
                     .displayClientMessage(Component.literal("§c[Clarity] The ClickGUI failed to draw, so GUI was switched to Web and opened in your browser."), false);
               }
            }
         );
      } else {
         if (this.gui.isClosed()) {
            Minecraft minecraft = Minecraft.getInstance();
            minecraft.execute(() -> {
               if (minecraft.screen == this) {
                  minecraft.setScreen(null);
               }
            });
         }
      }
   }

   public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
   }

   public void mouseMoved(double mouseX, double mouseY) {
      this.gui.mouseMove(this.dx(mouseX), this.dx(mouseY));
   }

   public boolean mouseClicked(MouseButtonEvent mouseButtonEvent, boolean doubleClick) {
      this.gui.mouseDown(this.dx(mouseButtonEvent.x()), this.dx(mouseButtonEvent.y()), mouseButtonEvent.button());
      return true;
   }

   public boolean mouseReleased(MouseButtonEvent mouseButtonEvent) {
      this.gui.mouseUp(this.dx(mouseButtonEvent.x()), this.dx(mouseButtonEvent.y()), mouseButtonEvent.button());
      return true;
   }

   public boolean mouseDragged(MouseButtonEvent mouseButtonEvent, double dragDeltaX, double dragDeltaY) {
      this.gui.mouseMove(this.dx(mouseButtonEvent.x()), this.dx(mouseButtonEvent.y()));
      return true;
   }

   public boolean mouseScrolled(double mouseX, double mouseY, double horizontalScrollAmount, double verticalScrollAmount) {
      this.gui.scroll(this.dx(mouseX), this.dx(mouseY), (float)verticalScrollAmount);
      return true;
   }

   public boolean keyPressed(KeyEvent keyEvent) {
      if (keyEvent.key() != 344 || this.shiftArmed && System.nanoTime() - this.openedAt >= 250000000L) {
         this.gui.key(keyEvent.key(), keyEvent.modifiers());
         return true;
      } else {
         return true;
      }
   }

   public boolean keyReleased(KeyEvent keyEvent) {
      if (keyEvent.key() == 344) {
         this.shiftArmed = true;
      }

      return true;
   }

   public boolean charTyped(CharacterEvent characterEvent) {
      this.gui.chars(characterEvent.codepointAsString());
      return true;
   }

   public boolean shouldCloseOnEsc() {
      return false;
   }

   public boolean isPauseScreen() {
      return false;
   }

   public void onClose() {
      this.gui.close();
   }
}
